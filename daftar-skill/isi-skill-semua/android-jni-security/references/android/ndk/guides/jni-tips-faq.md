# JNI FAQ: link errors, FindClass, sharing raw data

Detail for `jni-tips.md`. Open when diagnosing `UnsatisfiedLinkError`, a failing
`FindClass`/`GetMethodID`/`GetFieldID`, or choosing a raw-data buffer.

## Why do I get `UnsatisfiedLinkError`?

`java.lang.UnsatisfiedLinkError: Library foo not found` sometimes means exactly
that; other times the library exists but `dlopen(3)` could not open it, and the
exception's detail message says why. Common causes:

- The library does not exist or is not accessible to the app — check presence and
  permissions with `adb shell ls -l <path>`.
- The library was not built with the NDK, so it depends on functions or libraries
  that do not exist on the device.

The other form —

```
java.lang.UnsatisfiedLinkError: myfunc
        at Foo.myfunc(Native Method)
        at Foo.main(Foo.java:10)
```

with logcat `No implementation found for native LFoo;.myfunc ()V` (older runtimes
tag this `dalvikvm`) — means no matching method was found:

- The library is not getting loaded; check logcat for library-loading messages.
- Name or signature mismatch. For lazy (name-based) lookup, declare C++ functions
  `extern "C"` with appropriate visibility (`JNIEXPORT`); inspect symbols with
  `nm` — mangled names (`_Z15Java_Foo_myfuncP7_JNIEnvP7_jclass` instead of
  `Java_Foo_myfunc`) or a lowercase `t` symbol type instead of uppercase `T` mean
  the declaration needs fixing. (Historical note: before Ice Cream Sandwich the
  `JNIEXPORT` macro was incorrect, so a new GCC with an old `jni.h` would not work.)
- For explicit registration, minor signature errors: what you pass must match the
  signature in the log. `B` is `byte`, `Z` is `boolean`; class components start
  with `L`, end with `;`, use `/` between package/class names and `$` for inner
  classes (`Ljava/util/Map$Entry;`).

Generating JNI headers automatically helps avoid these problems (`javah` was
removed from modern JDKs; `javap` on the `.class` file shows the internal name).

## Why didn't `FindClass` find my class?

Most of this also applies to `GetMethodID`/`GetStaticMethodID` and
`GetFieldID`/`GetStaticFieldID` failures.

- **Name format:** slash-separated from the package, e.g. `java/lang/String`.
  Array classes need the brackets plus `L...;` — a one-dimensional `String` array
  is `[Ljava/lang/String;`. Inner classes use `$`, not `.`. `javap` on the
  `.class` file shows the internal name.
- **Code shrinking:** if shrinking is enabled,
  [configure keep rules](https://developer.android.com/studio/build/shrink-code#keep-code)
  — the shrinker may otherwise remove classes, methods, or fields used only from JNI.
- **Class loader:** `FindClass` starts in the class loader associated with your
  code, found from the call stack (topmost frame, e.g. `Foo.myfunc`). A thread you
  created yourself (`pthread_create` + `AttachCurrentThread`) has no app stack
  frames, so the search starts in the "system" class loader and app classes are
  not found. Workarounds, in order of preference:
  1. Do lookups once in `JNI_OnLoad` and cache global class references — lookups
     there use the class loader of the `System.loadLibrary` caller, so app classes
     resolve, and the cached `jclass` works from any attached thread.
  2. Pass an instance/`Class` into native methods that need it (declare a `Class`
     argument, pass `Foo.class`).
  3. Cache a `ClassLoader` reference and issue `loadClass` calls directly (more
     effort).

## How do I share raw data with native code?

For large buffers accessed from both sides (bitmaps, sound samples):

- **`byte[]`:** very fast from managed code; native access may require a copy —
  `GetByteArrayElements` / `GetPrimitiveArrayCritical` return a direct heap
  pointer in some implementations and allocate-and-copy in others.
- **Direct byte buffer:** `java.nio.ByteBuffer.allocateDirect` or JNI
  `NewDirectByteBuffer`. Storage is off the managed heap and always directly
  accessible from native code via `GetDirectBufferAddress`; managed-code access
  can be very slow depending on implementation.

Choose by (1) which side does most accesses, and (2) what form a system API
eventually needs (processing in a direct `ByteBuffer` is unwise if the consumer
takes a `byte[]`). With no clear winner, use a direct byte buffer: support is
built into JNI.
