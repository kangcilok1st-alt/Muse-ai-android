# JNI tips

JNI (Java Native Interface) is how bytecode compiled from managed code (Java or
Kotlin — the guidance here applies to both) interacts with native C/C++ code. It is
vendor-neutral, loads code from dynamic shared libraries, and is reasonably
efficient though cumbersome. Background:
[Java Native Interface Specification](http://docs.oracle.com/javase/7/docs/technotes/guides/jni/spec/jniTOC.html)
and [Kotlin and Android](https://developer.android.com/kotlin).
To browse global references and where they are created/deleted, use the **JNI heap**
view in the [Memory Profiler](https://developer.android.com/studio/profile/memory-profiler#jni-references)
(Android Studio 3.2+).

## Design: minimize the JNI footprint

In order of importance:

1. **Minimize marshalling** across the JNI layer — both amount of data and frequency; it has non-trivial costs.
2. **Avoid asynchronous managed↔C++ communication** where possible. Keep async UI updates in the UI's language: e.g. a Java thread makes a blocking C++ call and notifies the UI thread, rather than the UI thread calling into C++ via JNI.
3. **Minimize threads touching JNI.** With thread pools on both sides, communicate between pool owners, not individual workers.
4. **Keep interface code in few, easily identified C++ and Java locations** for refactors; consider a JNI auto-generation library.

## JavaVM and JNIEnv

Both are essentially pointers to pointers to function tables (in C++, classes with a
table pointer plus a member function per JNI function). `JavaVM` provides the
invocation interface (create/destroy); Android allows only one per process.
`JNIEnv` provides most JNI functions and is the first argument to native functions,
except `@CriticalNative` methods (below).

`JNIEnv` is thread-local storage: **never share a `JNIEnv` between threads**. Share
the `JavaVM` instead and use `GetEnv` to discover the thread's `JNIEnv` (if it has
one — see attaching, below).

C and C++ declarations of `JNIEnv`/`JavaVM` differ (`jni.h` typedefs depend on the
including language), so avoid `JNIEnv` in headers included by both; a header needing
`#ifdef __cplusplus` around `JNIEnv` references needs extra care.

## Threads

All threads are Linux threads. A thread created natively (`pthread_create`,
`std::thread`) must be attached with `AttachCurrentThread()` or
`AttachCurrentThreadAsDaemon()` before it can make JNI calls — until attached it has
no `JNIEnv`. Prefer `Thread.start()` for threads that call into Java: sufficient
stack, correct `ThreadGroup`, same `ClassLoader`, and easier naming (native naming:
`pthread_setname_np()` on a `pthread_t`/`thread_t`, with
`std::thread::native_handle()` to get a `pthread_t` from a `std::thread`).

Attaching constructs a `java.lang.Thread` in the "main" `ThreadGroup`, visible to
the debugger; attaching an already-attached thread is a no-op. Android does not
suspend threads running native code — during GC or a debugger suspend, the thread
pauses at its next JNI call.

JNI-attached threads **must call `DetachCurrentThread()` before exiting**. If that
is awkward, register a `pthread_key_create()` destructor that detaches, storing the
`JNIEnv` via `pthread_setspecific()` so it reaches the destructor (Android 2.0+).

## jclass, jmethodID, jfieldID: look up once, cache

Field access: `FindClass` → `GetFieldID` → e.g. `GetIntField`; methods similarly
via `GetMethodID`. IDs are opaque pointers to runtime structures; lookup costs
several string comparisons, the actual access/call is quick. Cache IDs once in a
static structure (safe: one `JavaVM` per process). They stay valid until the class
is unloaded — rare, since that needs every class of a `ClassLoader` to be
collectable — but the `jclass` itself is a reference and **must be protected with
`NewGlobalRef`**.

Cache from a static/companion-object initializer calling a `nativeInit()` that does
the lookups and throws on failure; it re-runs automatically if the class is
unloaded and reloaded. Code: see Detail Files.

## Local and global references

Arguments to native methods and almost everything JNI returns are **local
references**: valid only for the current native method on the current thread, even
if the object lives on. This covers all `jobject` subclasses (`jclass`, `jstring`,
`jarray`). The only non-local references come from `NewGlobalRef` /
`NewWeakGlobalRef`; a global reference is valid until `DeleteGlobalRef`. Typical
use: promoting a cached `FindClass` result (code in Detail Files). All JNI methods
accept both kinds.

- **Compare with `IsSameObject`, never `==`.** References to the same object can
  have different values (even consecutive `NewGlobalRef` calls); values are neither
  constant nor unique across invocations — never use `jobject` values as keys.
- **Don't excessively allocate locals.** In loops over objects, free with
  `DeleteLocalRef` as you go; the implementation need only reserve 16 slots, so use
  `EnsureLocalCapacity`/`PushLocalFrame` beyond that. A thread attached via
  `AttachCurrentThread` never auto-frees locals until it detaches — manual deletion
  is mandatory there.
- `jfieldID`/`jmethodID` are opaque types, not references — never pass them to
  `NewGlobalRef`. Raw pointers from `GetStringUTFChars`/`GetByteArrayElements` are
  not objects either; they may cross threads and stay valid until the matching
  `Release`.
- Keep global references few: unavoidable sometimes, but hard to debug and a source
  of difficult memory misbehaviour (leaks).

## Strings: UTF-16 and Modified UTF-8

Java strings are UTF-16; JNI also offers Modified UTF-8 (MUTF-8), which encodes
U+0000 as `0xc0 0x80` so C-style zero-terminated strings work with libc. Arbitrary
UTF-8 is **not** valid MUTF-8: data read from a file or network must be filtered or
converted before `NewStringUTF` (7-bit ASCII is a compatible subset), or conversion
results are unpredictable — CheckJNI (default on emulators) scans and aborts the VM
on invalid input.

`GetStringChars` returns UTF-16 that is **not zero-terminated** and may contain
U+0000 — keep the length with the pointer. **Release every string you Get**: the
returned `jchar*`/`jbyte*` are raw pointers valid until `Release`, not freed when
the native method returns.

Before Android 8, UTF-16 was usually faster (no copy in `GetStringChars`, while
`GetStringUTFChars` allocated and converted). Android 8's 8-bit ASCII strings and
moving GC mean ART often must copy anyway, even for `GetStringCritical`. For mostly
short strings, copy into a stack buffer with `GetStringRegion`/`GetStringUTFRegion`
to avoid allocation (code in Detail Files).

## Primitive arrays and region calls

Object arrays are accessed element by element; primitive arrays can be read/written
directly. `Get<PrimitiveType>ArrayElements` either returns a pointer to the actual
elements (pinning the array against GC relocation) or a copy; either way it is
valid until the matching `Release`, and **you must Release every array you Get** —
including when `*isCopy` is false (skipping Release then leaves memory pinned; a
common bug). Never `Release` a NULL pointer after a failed `Get`. `isCopy` is
rarely useful (mainly to skip a no-op `JNI_COMMIT` or avoid a redundant editable
copy; determine it by passing a non-NULL `isCopy` pointer).

Release `mode`: `0` un-pins / copies back and frees; `JNI_COMMIT` copies back
without freeing (actual data: no-op) and does **not** release — a final `Release`
is still required; `JNI_ABORT` un-pins (earlier writes to actual data are **not**
aborted) / frees the copy discarding changes.

When you only need to copy data in or out, prefer region calls —
`Get/Set<Type>ArrayRegion`, `GetStringRegion`, `GetStringUTFRegion`: one JNI call
instead of two, no pinning or extra copies, no `Release` to forget (code in Detail
Files).

## Exceptions

**Do not call most JNI functions while an exception is pending.** Notice it via the
return value, `ExceptionCheck`, or `ExceptionOccurred`, then return, or clear and
handle it. Only a short list is allowed with a pending exception (deletes,
exception inspection/clearing, `MonitorExit`, local-frame push/pop, and the
`Release*` functions — full list in Detail Files).

Many calls have a simpler failure check (non-NULL from `NewString` means no
exception to check), but after `CallObjectMethod`-style calls always check: the
return value is invalid if an exception was thrown. Managed exceptions do not
unwind native frames; C++ exceptions must not be thrown across the boundary into
managed code. `Throw`/`ThrowNew` just set the thread's exception pointer, handled
on return to managed code. To "catch", use `ExceptionCheck`/`ExceptionOccurred`
plus `ExceptionClear` — don't discard exceptions unhandled. There are no built-in
`Throwable` helpers: to get a message, find `Throwable`, look up
`getMessage "()Ljava/lang/String;"`, invoke it, and read the result with
`GetStringUTFChars`.

## Extended checking (CheckJNI)

JNI does little error checking; errors usually crash. CheckJNI swaps in
function tables that check arguments first (bad pointers, class-name format,
critical-call discipline, pending exceptions, wrong-thread `JNIEnv`, field/method
ID misuse, reference kind, release modes, return-type safety, MUTF-8 validity,
negative array sizes, direct-buffer arguments). Method/field **access restrictions
are not checked** — they don't apply to native code. Enable it: on by default on
emulators; `adb shell setprop debug.checkjni 1` for apps launched afterwards on a
regular device (reboot or another value disables); or `android:debuggable` in the
manifest for just your app. Full check list and legacy rooted-device sequence: see
Detail Files.

## Native libraries and RegisterNatives

Load with [`System.loadLibrary`](https://developer.android.com/reference/java/lang/System#loadLibrary(java.lang.String))
using the undecorated name (`"fubar"` → `libfubar.so`), from a static/companion
initializer — the class with the native methods if there's one, otherwise
`Application` so it loads early and always. ([ReLinker](https://github.com/KeepSafe/ReLinker)
works around PackageManager bugs in older Android versions that made native-library
installation and update unreliable, and other loading problems.)

Prefer explicit `RegisterNatives()` from `JNI_OnLoad()` over letting the runtime
discover methods by name via `dlsym()`: name/signature mistakes fail at load time
instead of first call, only `JNI_OnLoad` (plus e.g. `ANativeActivity_OnCreate` if
needed) must be exported, and Android Studio can warn/auto-fix class names and
signatures. Name-based discovery (methods named per the
[JNI spec](http://java.sun.com/javase/6/docs/technotes/guides/jni/spec/design.html#wp615))
is slightly less code and cheaper if the functions are usually never called. Build
with a [version script](https://developer.android.com/ndk/guides/symbol-visibility)
(preferred) or `-fvisibility=hidden` so only `JNI_OnLoad` is exported — faster,
smaller, no collisions, but poorer crash stack traces. `JNI_OnLoad` example: see
Detail Files.

**Class-loader rule:** `FindClass` in `JNI_OnLoad` resolves in the class loader
that loaded the library, so app classes are found. Elsewhere it uses the loader of
the method atop the Java stack; from a just-attached native thread there is none,
so the "system" loader is used and app classes are **not** found. Cache global
`jclass` references in `JNI_OnLoad` and use them from any attached thread.

## Faster calls: @FastNative and @CriticalNative

[`@FastNative`](https://developer.android.com/reference/dalvik/annotation/optimization/FastNative)
and [`@CriticalNative`](https://developer.android.com/reference/dalvik/annotation/optimization/CriticalNative)
(never both on one method) speed up managed↔native transitions; see their reference
docs for the full behaviour changes before use.
`@CriticalNative` is only for methods using no managed objects (parameters, return,
or implicit `this`) and changes the ABI: the native implementation must omit the
`JNIEnv` and `jclass` parameters. During either, GC cannot suspend the thread and
may block — never use them for long-running or unbounded work, significant I/O, or
long-held native locks.

Version limits: system use since Android 8, CTS-tested public API in Android 14;
likely works on 8–13 without the CTS guarantee, but dynamic lookup is supported
only on Android 12+, so `RegisterNatives` is strictly required on 8–11. On
Android 7 and below the annotations are ignored and the `@CriticalNative` ABI
mismatch causes wrong marshalling and likely crashes. Register explicitly rather
than relying on name discovery, and put callers in the
[baseline profile](https://developer.android.com/topic/performance/baselineprofiles/overview)
for startup performance. Since Android 12, a `@CriticalNative` call from compiled managed code
is almost as cheap as a non-inline C/C++ call when arguments fit in registers (e.g.
up to 8 integral + 8 floating-point on arm64). A useful pattern is a fast
`@CriticalNative` attempt that can fail, plus a slow fallback method (code in
Detail Files).

## Other rules

- **64-bit:** store a native-structure pointer in a Java `long` field, never `int`.
- **Unsupported:** all JNI 1.6 features except `DefineClass` (not implemented;
  Android has no Java bytecodes/class files). `FindClass` failure throws
  `ClassNotFoundException`, not `NoClassDefFoundError`, for backwards compatibility
  (consistent with `Class.forName(name)`).
- **Raw data sharing:** `byte[]` is fast from managed code but native access may
  copy; a direct `ByteBuffer` (`allocateDirect` / `NewDirectByteBuffer`, address
  via `GetDirectBufferAddress`) is off-heap and always directly accessible natively,
  but managed access can be slow. Choose by which side accesses most and what form
  a system API needs; if no clear winner, use a direct byte buffer.

## Detail Files

- `~/workspace/custom-skills/android-jni-security/references/android/ndk/guides/jni-tips-code-examples.md`
  — Kotlin/Java `nativeInit` and `loadLibrary` initializers, global-ref promotion,
  stack-buffer string region, region-vs-elements copy, full C++ `JNI_OnLoad` with
  `RegisterNatives`, `@CriticalNative` fast-path/slow-fallback split. Open with
  `muse.read` when implementing these patterns.
- `~/workspace/custom-skills/android-jni-security/references/android/ndk/guides/jni-tips-checkjni-and-compat.md`
  — full CheckJNI check list and enabling routes (incl. legacy rooted sequence),
  the exact functions allowed with a pending exception, and pre-Android-8
  backwards-compatibility history. Open with `muse.read` when enabling CheckJNI or
  auditing old-version behaviour.
- `~/workspace/custom-skills/android-jni-security/references/android/ndk/guides/jni-tips-faq.md`
  — diagnosing `UnsatisfiedLinkError` (library missing vs no implementation found,
  symbol/signature checks), `FindClass` failures (name format, shrinker keep rules,
  class-loader workarounds), and `byte[]` vs direct-buffer trade-offs. Open with
  `muse.read` when debugging link/lookup failures or choosing a raw-data buffer.
