******

### Release History

******

# v1.0.1

###### 2026/09/11

* `Improvement` Build verification of 16 KB page alignment for 64-bit native libraries, including manifest contract checks and JSON reports

# v1.0.0

###### 2026/08/31

* `Feature` Adds resource-safe `OPTIONS_API_VERSION=4`: configurable 16000000-pixel and 256 MiB default additional-working-memory budgets fail with typed details before OOM, results report accounted peak memory, and explicit or host script-stop cancellation interrupts active native work
* `Feature` Adds color-correct `OPTIONS_API_VERSION=3` input and output: common, hardware, and wide-gamut Bitmaps are normalized to sRGB; `preserveAlpha` controls tRNS or opaque output; and the new FileDescriptor entry streams PNG bytes without building a complete encoded byte array
* `Feature` Released the standalone libimagequant 2.17.0 and libpng 1.6.49 native runtime plugin for AutoJs6 with contract version 1 discovery
* `Feature` Added single-ABI APKs for arm64-v8a, armeabi-v7a, x86, and x86_64, plus a universal APK containing four self-contained libpngquant_bridge.so payloads built with c++_static, one for each ABI
* `Feature` Packaged localized metadata and complete GPLv3, upstream license, corresponding source offer, and reproducible build materials
* `Fix` Hardened the JNI bridge with stride-aware input rows, checked native return values and sizes, a C-only libpng longjmp boundary, and Java exception conversion
* `Improvement` Adds four-ABI JNI regression coverage, stable palette and pixel goldens, deterministic malformed-layout fuzzing, and clean-rebuild runtime ELF fingerprint verification against `BUILD-SOURCE.md`
* `Improvement` Adds a runnable PNG-to-PNG AutoJs6 example, bilingual parameter and install/troubleshooting guides, and a fingerprint-gated real output comparison with a 70.03% sample reduction verified across four ABIs
* `Improvement` Added JVM and APK gates for contract metadata, ABI inventory, ELF architecture, NDK provenance, JNI exports, static dependencies, and license assets
* `Improvement` Release APK filenames now include the version, ABI variant, and CRC32 digest
