# JNI code examples

Detail for `jni-tips.md`. Open when implementing the patterns the main guide describes.

## Cache IDs in a class initializer

Cache `jclass`/`jfieldID`/`jmethodID` values when the class loads; if the class is ever
unloaded and reloaded, the initializer runs again and re-caches them. The native
`nativeInit` implementation (named e.g. `nativeClassInit` in C/C++) performs the lookups
and throws on failure.

Kotlin:

```kotlin
companion object {
    /*
     * We use a static class initializer to allow the native code to cache some
     * field offsets. This native function looks up and caches interesting
     * class/field/method IDs. Throws on failure.
     */
    private external fun nativeInit()

    init {
        nativeInit()
    }
}
```

Java:

```java
    /*
     * We use a class initializer to allow the native code to cache some
     * field offsets. This native function looks up and caches interesting
     * class/field/method IDs. Throws on failure.
     */
    private static native void nativeInit();

    static {
        nativeInit();
    }
```

Caching a `jclass` from `FindClass` requires promoting the local reference:

```
jclass localClass = env->FindClass("MyClass");
jclass globalClass = reinterpret_cast<jclass>(env->NewGlobalRef(localClass));
```

## Short strings without allocation: region copy to a stack buffer

Since Android 8 (8-bit ASCII strings, moving GC), `GetStringChars` /
`GetStringCritical` often copy anyway. For mostly short strings, copy into a
stack buffer with `GetStringRegion` / `GetStringUTFRegion` and only heap-allocate
for long ones:

```c++
    constexpr size_t kStackBufferSize = 64u;
    jchar stack_buffer[kStackBufferSize];
    std::unique_ptr<jchar[]> heap_buffer;
    jchar* buffer = stack_buffer;
    jsize length = env->GetStringLength(str);
    if (length > kStackBufferSize) {
      heap_buffer.reset(new jchar[length]);
      buffer = heap_buffer.get();
    }
    env->GetStringRegion(str, 0, length, buffer);
    process_data(buffer, length);
```

## Region calls instead of Get/Release for copies

Copying out via elements — pin-or-copy, copy again, then release (`JNI_ABORT`
avoids a possible third copy back):

```c++
    jbyte* data = env->GetByteArrayElements(array, NULL);
    if (data != NULL) {
        memcpy(buffer, data, len);
        env->ReleaseByteArrayElements(array, data, JNI_ABORT);
    }
```

The same copy as one region call — no pinning, no extra copies, no `Release` to forget:

```c++
    env->GetByteArrayRegion(array, 0, len, buffer);
```

Likewise `Set<Type>ArrayRegion` copies into an array, and `GetStringRegion` /
`GetStringUTFRegion` copy characters out of a `String`.

## Loading the library

Call `System.loadLibrary` (or `ReLinker.loadLibrary`) from a static class
initializer with the undecorated name (`"fubar"` loads `libfubar.so`).

Kotlin:

```kotlin
companion object {
    init {
        System.loadLibrary("fubar")
    }
}
```

Java:

```java
static {
    System.loadLibrary("fubar");
}
```

## Registering natives in `JNI_OnLoad` (C++)

```c++
JNIEXPORT jint JNI_OnLoad(JavaVM* vm, void* reserved) {
    JNIEnv* env;
    if (vm->GetEnv(reinterpret_cast<void**>(&env), JNI_VERSION_1_6) != JNI_OK) {
        return JNI_ERR;
    }

    // Find your class. JNI_OnLoad is called from the correct class loader context for this to work.
    jclass c = env->FindClass("com/example/app/package/MyClass");
    if (c == nullptr) return JNI_ERR;

    // Register your class' native methods.
    static const JNINativeMethod methods[] = {
        {"nativeFoo", "()V", reinterpret_cast<void*>(nativeFoo)},
        {"nativeBar", "(Ljava/lang/String;I)Z", reinterpret_cast<void*>(nativeBar)},
    };
    int rc = env->RegisterNatives(c, methods, sizeof(methods)/sizeof(JNINativeMethod));
    if (rc != JNI_OK) return rc;

    return JNI_VERSION_1_6;
}
```

## `@CriticalNative` fast path with a slow fallback

Split a native method into a very fast method that can fail and one that handles
the slow cases:

Kotlin:

```kotlin
fun writeInt(nativeHandle: Long, value: Int) {
    // A fast buffered write with a `@CriticalNative` method should succeed most of the time.
    if (!nativeTryBufferedWriteInt(nativeHandle, value)) {
        // If the buffered write failed, we need to use the slow path that can perform
        // significant I/O and can even throw an `IOException`.
        nativeWriteInt(nativeHandle, value)
    }
}

@CriticalNative
external fun nativeTryBufferedWriteInt(nativeHandle: Long, value: Int): Boolean

external fun nativeWriteInt(nativeHandle: Long, value: Int)
```

Java:

```java
void writeInt(long nativeHandle, int value) {
    // A fast buffered write with a `@CriticalNative` method should succeed most of the time.
    if (!nativeTryBufferedWriteInt(nativeHandle, value)) {
        // If the buffered write failed, we need to use the slow path that can perform
        // significant I/O and can even throw an `IOException`.
        nativeWriteInt(nativeHandle, value);
    }
}

@CriticalNative
static native boolean nativeTryBufferedWriteInt(long nativeHandle, int value);

static native void nativeWriteInt(long nativeHandle, int value);
```
