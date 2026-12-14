# CheckJNI and JNI backwards compatibility

Detail for `jni-tips.md`. Open when enabling extended JNI checking or when
supporting / auditing very old Android versions.

## Extended checking (CheckJNI)

JNI does very little error checking; errors usually result in a crash. CheckJNI
switches the `JavaVM` and `JNIEnv` function-table pointers to tables that run an
extended series of checks before calling the standard implementation:

- Arrays: attempting to allocate a negative-sized array.
- Bad pointers: passing a bad `jarray`/`jclass`/`jobject`/`jstring` to a JNI call, or a NULL pointer to a non-nullable argument.
- Class names: passing anything but the `"java/lang/String"` style of class name.
- Critical calls: making a JNI call between a "critical" get and its release.
- Direct ByteBuffers: passing bad arguments to `NewDirectByteBuffer`.
- Exceptions: making a JNI call while an exception is pending.
- `JNIEnv*`s: using a `JNIEnv*` from the wrong thread.
- `jfieldID`s: NULL ID; setting a field to a wrong-typed value (e.g. a `StringBuilder` into a `String` field); static/instance mismatch; ID from one class used on instances of another.
- `jmethodID`s: wrong kind for a `Call*Method` call — incorrect return type, static/non-static mismatch, wrong type for `this`, or wrong class for static calls.
- References: `DeleteGlobalRef`/`DeleteLocalRef` on the wrong kind of reference.
- Release modes: anything other than `0`, `JNI_ABORT`, or `JNI_COMMIT`.
- Type safety: returning an incompatible type from a native method (e.g. `StringBuilder` where `String` is declared).
- UTF-8: passing an invalid Modified UTF-8 byte sequence.

Accessibility of methods and fields is still not checked: access restrictions do
not apply to native code.

### Enabling CheckJNI

- Emulator: on by default; logcat shows `D AndroidRuntime: CheckJNI is ON` at
  runtime start (as it does for the rooted sequence below).
- Regular device: `adb shell setprop debug.checkjni 1`. Already-running apps are
  unaffected; apps launched afterwards have CheckJNI. Setting the property to any
  other value, or rebooting, disables it again. Logcat shows
  `D Late-enabling CheckJNI` at app start.
- Per app: set `android:debuggable` in the manifest (build tools do this
  automatically for certain build types).
- Rooted device (legacy sequence): restart the runtime with CheckJNI on —

  ```bash
  adb shell stop
  adb shell setprop dalvik.vm.checkjni true
  adb shell start
  ```

## JNI functions allowed while an exception is pending

The only functions allowed with a pending exception are: `DeleteGlobalRef`,
`DeleteLocalRef`, `DeleteWeakGlobalRef`, `ExceptionCheck`, `ExceptionClear`,
`ExceptionDescribe`, `ExceptionOccurred`, `MonitorExit`, `PopLocalFrame`,
`PushLocalFrame`, `Release<PrimitiveType>ArrayElements`,
`ReleasePrimitiveArrayCritical`, `ReleaseStringChars`, `ReleaseStringCritical`,
`ReleaseStringUTFChars`.

## Backwards compatibility (historical, pre-Android 8 mostly)

Kept for auditing old code; none of this constrains modern targets.

- **Dynamic lookup of native functions:** until Android 2.0 (Eclair), `$` was not
  properly converted to `_00024` during method-name searches; work around with
  explicit registration or by moving native methods out of inner classes.
- **Detaching threads:** until Android 2.0, a `pthread_key_create` destructor could
  not be used to avoid the "thread must be detached before exit" check (the runtime
  also uses a pthread key destructor, so it would race).
- **Weak global references:** not implemented until Android 2.2 (Froyo); older
  versions vigorously reject them (test with platform version constants). Until
  Android 4.0 (Ice Cream Sandwich) they could only be passed to `NewLocalRef`,
  `NewGlobalRef`, and `DeleteWeakGlobalRef` — not limiting, since the spec strongly
  encourages creating hard references to weak globals before use. From 4.0 on they
  work like any other JNI reference.
- **Local references:** until Android 4.0 they were direct pointers; ICS added the
  indirection better GCs need, so many JNI bugs are undetectable on older releases
  (see "JNI Local Reference Changes in ICS", Android Developers blog, 2011-11).
  Before Android 8.0 the number of local references was capped at a
  version-specific limit; from 8.0 they are unlimited.
- **`GetObjectRefType`:** until Android 4.0, direct pointers made a correct
  implementation impossible; a heuristic searched the weak-globals table, arguments,
  locals table, then globals table, reporting the first match — e.g. a global
  `jclass` equal to the implicit static-method argument reported `JNILocalRefType`
  instead of `JNIGlobalRefType`.
- **`@FastNative` / `@CriticalNative`:** dynamic lookup for them was
  unimplemented in Android 8–10 and contains known bugs in 11 (the operative
  version limits are in `jni-tips.md`).
