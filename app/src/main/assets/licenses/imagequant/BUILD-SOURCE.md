# Reproducible native build

Required tools:

- JDK 21 or another version accepted by the checked-in Gradle build logic.
- Android SDK 36 with Build Tools installed.
- Android NDK 26.1.10909125 (r26b).
- CMake 3.22.1.

From the repository root, run:

```text
./gradlew clean :app:testDebugUnitTest :app:verifyImageQuantApks
```

On Windows, use `gradlew.bat` instead of `./gradlew`.

The build compiles libpng and libimagequant as position-independent static
libraries, then links exactly one APK native payload named
`libpngquant_bridge.so` for each supported ABI. The bridge uses
`ANDROID_STL=c++_static`; it must not package or depend on `libc++_shared.so`.
The statically linked LLVM C++ runtime is covered by the Android NDK r26b
toolchain notices reproduced in `android-ndk-r26b-llvm-NOTICE`.
