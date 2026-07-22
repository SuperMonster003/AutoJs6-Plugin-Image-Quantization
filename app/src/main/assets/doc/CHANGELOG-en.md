******

### Release History

******

# v1.0.0

###### 2026/07/23

* `Feature` Released the standalone libimagequant 2.17.0 and libpng 1.6.49 native runtime plugin for AutoJs6 with contract version 1 discovery
* `Feature` Added single-ABI APKs for arm64-v8a, armeabi-v7a, x86, and x86_64, plus a universal APK containing four self-contained libpngquant_bridge.so payloads built with c++_static, one for each ABI
* `Feature` Packaged localized metadata and complete GPLv3, upstream license, corresponding source offer, and reproducible build materials
* `Fix` Hardened the JNI bridge with stride-aware input rows, checked native return values and sizes, a C-only libpng longjmp boundary, and Java exception conversion
* `Improvement` Added JVM and APK gates for contract metadata, ABI inventory, ELF architecture, NDK provenance, JNI exports, static dependencies, and license assets
* `Improvement` Release APK filenames now include the version, ABI variant, and CRC32 digest
