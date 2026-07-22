# Third-party notices

This project vendors the complete source used to build its native payload.

- libimagequant 2.17.0 is under GPLv3 or later, with portions under the
  original pngquant license. See
  `app/src/main/cpp/external/libimagequant/COPYRIGHT`.
- libpng 1.6.49 retains the libpng license. See
  `app/src/main/cpp/external/libpng/LICENSE`.
- LLVM libc++, libc++abi, libunwind, and related runtime components statically
  linked by Android NDK r26b are under Apache License 2.0 with LLVM Exceptions.
  See `app/src/main/assets/licenses/imagequant/android-ndk-r26b-llvm-NOTICE`.

Every APK carries the applicable texts, source offer, and reproducible build
instructions under `assets/licenses/imagequant/`. Android platform libraries
listed in the ELF dynamic dependencies are supplied by Android and are not
redistributed by this plugin.
