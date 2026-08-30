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
source-tree-sha256=74ef068e23f18c3f76de31aa61a503085e23f8a0f72b8f848d629a1bdb245121
runtime.arm64-v8a.sha256=3feaa4bf7ed85c08efa3858f2c654483955bd52d89cdbe13b3ef7608e8abe882
runtime.armeabi-v7a.sha256=e88e6d783dcdcc5297ed292208a147a10b6a0a863088d8685da76edb29ab0b4f
runtime.x86.sha256=fb74138c5f317d6468f78f98c9dd65a73b769f4cfcb2b1217f45b44f63e14cab
runtime.x86_64.sha256=12621c1a137ccb3a5779e3ccd5be5ca409f81be058b7c3738013601de08be80f
```
