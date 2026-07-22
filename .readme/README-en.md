<div align="center">

# Image Quantization

libimagequant 2.17.0 native runtime plugin for AutoJs6

[Releases](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/releases) | [Issues](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/issues) | [GPLv3](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/LICENSE)

</div>

## Languages

This README is available in the following languages:

- [简体中文 [zh-Hans]](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/.readme/README-zh-Hans.md)
- [繁體中文 (香港) [zh-Hant-HK]](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/.readme/README-zh-Hant-HK.md)
- [繁體中文 (台灣) [zh-Hant-TW]](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/.readme/README-zh-Hant-TW.md)
- English [en] # current
- [Français [fr]](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/.readme/README-fr.md)
- [Español [es]](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/.readme/README-es.md)
- [日本語 [ja]](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/.readme/README-ja.md)
- [한국어 [ko]](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/.readme/README-ko.md)
- [Русский [ru]](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/.readme/README-ru.md)
- [العربية [ar]](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/.readme/README-ar.md)

## Introduction

The AutoJs6 Image Quantization plugin supplies the native libimagequant 2.17.0 and libpng 1.6.49 runtime used when PNG quality quantization is requested.

## Plugin contract

- Application ID: `io.github.supermonster003.autojs6.plugin.imagequant`
- Plugin ID and engine: `imagequant`
- Variant: `2.17.0`
- Contract version: `1`
- Required host version code: `5239`
- Native library: `libpngquant_bridge.so`
- Android NDK: `26.1.10909125`
- STL: `c++_static`
- Runtime probe: `libimagequant=2.17.0;libpng=1.6.49;nativeAbi=1;stl=c++_static`
- Discovery: `org.autojs.plugin.INFO` and `org.autojs.plugin.IMAGE_QUANT`
- Category: `imagequant-runtime`

ImageQuantPluginInfoService publishes PluginInfo through IPluginInfoProvider. The host retains the Java bridge and loads this plugin payload into its process only after compatibility and trust checks pass.

## ABIs

```text
arm64-v8a
armeabi-v7a
x86
x86_64
universal
```

Single-ABI APKs report one ABI. The universal APK reports all four ABIs and is recommended when APK Builder must produce multiple architectures.

## Build and verification

Build both variants, run JVM tests, and enforce the APK, ELF, JNI, metadata, and license gates:

```powershell
.\gradlew.bat :app:testDebugUnitTest :app:verifyImageQuantApks
```

Publishable release verification additionally requires ignored `sign.properties`:

```powershell
.\gradlew.bat :app:verifyImageQuantPublishableApks
```

## Runtime behavior

The plugin has no standalone interface. A normal host discovers it on demand and rechecks installation, enablement, and version state for every quantization request. Restart AutoJs6 after replacing an already loaded native payload.

## Release history

# v1.0.0

###### 2026/07/23

* `Feature` Released the standalone libimagequant 2.17.0 and libpng 1.6.49 native runtime plugin for AutoJs6 with contract version 1 discovery
* `Feature` Added arm64-v8a, armeabi-v7a, x86, x86_64, and universal APKs containing one self-contained libpngquant_bridge.so built with c++_static
* `Feature` Packaged localized metadata and complete GPLv3, upstream license, corresponding source offer, and reproducible build materials
* `Fix` Hardened the JNI bridge with stride-aware input rows, checked native return values and sizes, a C-only libpng longjmp boundary, and Java exception conversion
* `Improvement` Added JVM and APK gates for contract metadata, ABI inventory, ELF architecture, NDK provenance, JNI exports, static dependencies, and license assets

[CHANGELOG.md](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/app/src/main/assets/doc/CHANGELOG-en.md)

## License

The bridge and libimagequant distribution are provided under GPLv3 or later. libpng retains its upstream license. The statically linked LLVM C++ runtime is covered by Apache License 2.0 with LLVM Exceptions.

Every APK contains `assets/licenses/imagequant/GPL-3.0.txt`, `libimagequant-COPYRIGHT`, `libpng-LICENSE`, `android-ndk-r26b-llvm-NOTICE`, `SOURCE-OFFER.md`, and `BUILD-SOURCE.md`. The complete corresponding native source is under `app/src/main/cpp/`.

## Links

- [AutoJs6](https://docs.autojs6.com/)
- [libimagequant 2.17.0](https://github.com/ImageOptim/libimagequant/tree/2.17.0)
- [libpng 1.6.49](https://github.com/pnggroup/libpng/tree/v1.6.49)
