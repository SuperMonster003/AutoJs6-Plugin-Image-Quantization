# Reproducible native build

Required tools:

- JDK 21 or another version accepted by the checked-in Gradle build logic.
- Android SDK 36 with Build Tools installed.
- Android NDK 28.2.13676358 (r28c).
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
The statically linked LLVM C++ runtime is covered by the Android NDK r28c
toolchain notices reproduced in `android-ndk-r28c-llvm-NOTICE`.

## Verifiable fingerprints

`verifyImageQuantReproducibleBuild` rebuilds the release payload and checks the
following manifest. The source fingerprint covers every file below
`app/src/main/cpp` after line-ending normalization. Runtime fingerprints cover
all allocated ELF sections except the linker build-id; APK signatures,
timestamps, debug paths, and other non-runtime metadata are intentionally not
part of the comparison. This makes the contract stable across supported build
hosts while still detecting any change to loaded code or data.

```properties
format=imagequant-reproducible-build-v1
source-tree-sha256=6ad21da8076949ee72005e1e728e87e07e0f7b8b7e956caecbe4de6cdbea7543
runtime.arm64-v8a.sha256=4aa733e30906f17018298e33bfc643985bb6a7b68b1f3846e4683501d5b255d3
runtime.armeabi-v7a.sha256=3bd58c9a137c9446b16d858ea30513d6adb1c077bda78e738dca7b3b2411a984
runtime.x86.sha256=47d2021d3de9e5eb6f12634fc386c3407705704a09eaec226723f68792eee62c
runtime.x86_64.sha256=8dab8bac3e8f159c001a638ea74bc654d586def2ce095cae13487fbb4a45ede0
```
