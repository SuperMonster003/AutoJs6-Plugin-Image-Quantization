<!--suppress HtmlDeprecatedAttribute, HttpUrlsUsage -->

<div align="center">
  <p>
    <picture>
      <img src="https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/app/src/main/res/mipmap/ic_launcher.png?raw=true" alt="autojs6-plugin-image-quantization-ic-launcher" border="0" width="128" />
    </picture>
  </p>

  <p>libimagequant 2.17.0 native runtime plugin for AutoJs6</p>

  <p>
    <a href="https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/releases"><img alt="GitHub release (latest by date)" src="https://img.shields.io/github/v/release/SuperMonster003/AutoJs6-Plugin-Image-Quantization?label=Release"/></a>
    <a href="https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/issues"><img alt="GitHub closed issues" src="https://img.shields.io/github/issues/SuperMonster003/AutoJs6-Plugin-Image-Quantization?color=A24232&label=Issues"/></a>
    <a href="https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/commit/2d76a219b8021e73e32e1d3b692a0fc152922aba"><img alt="Created" src="https://img.shields.io/date/1784742315?color=2e7d32&label=Created"/></a>
    <br>
    <a href="https://developer.android.com/studio/archive"><img alt="Android Studio" src="https://img.shields.io/badge/Android%20Studio-2023.3+-B64FC8"/></a>
    <a href="https://www.jetbrains.com/idea/download/other.html"><img alt="IntelliJ IDEA" src="https://img.shields.io/badge/IntelliJ%20IDEA-2023.3+-EE4677"/></a>
    <a href="https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/LICENSE"><img alt="GitHub License" src="https://img.shields.io/github/license/SuperMonster003/AutoJs6-Plugin-Image-Quantization?color=534BAE&label=License"/></a>
  </p>
</div>

******

### Languages

******

The current README.md supports the following languages:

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

******

### Introduction

******

The AutoJs6 Image Quantization plugin supplies the native libimagequant 2.17.0 and libpng 1.6.49 runtime used when PNG quality quantization is requested.

### Runnable example and complete guide

Put `input.png` beside the example to create `output.quantized.png`. The script prints the before and after sizes, achieved quality, quantization error, and peak additional working memory. The complete guide covers ABI selection, every option, result fields, and error codes.

- [Runnable AutoJs6 script](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/examples/png-quantization.js)
- [Complete PNG quantization guide](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/docs/PNG_QUANTIZATION_GUIDE.en.md)

### Output comparison

This 1536x1024 sample was processed through the plugin's real x86_64 JNI path with 256 colors, speed 4, best-effort quality bounds, and 1.0 dithering. x86_64 locks the displayed file byte for byte; the four-ABI gate also verifies indexed structure, compression ratio, and decoded RGB error.

| Original truecolor PNG | Plugin-quantized PNG |
| --- | --- |
| <img src="https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/docs/assets/market-source.png?raw=true" alt="Original truecolor PNG" width="480" /> | <img src="https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/docs/assets/market-quantized.png?raw=true" alt="Plugin-quantized PNG" width="480" /> |
| 2,416,557 bytes, truecolor | 724,168 bytes, 256-color palette |

The file is `1,692,389` bytes smaller, a `70.03%` reduction. The plugin reports achieved quality `69` and quantization error `9.832701580618945`; decoded-pixel SSIM is `0.860355` and PSNR is `33.5517 dB`.

At 100%, slight dither grain is visible in the smooth sky and defocused foliage, and a few low-contrast textures merge. Subject edges, citrus peel, ceramic glaze, linen, and wood grain remain clear. This is one real fixture, not a promised ratio for every image.

******

### Plugin contract

******

```text
applicationId=io.github.supermonster003.autojs6.plugin.imagequant
pluginId=imagequant
engine=imagequant
variant=2.17.0
contractVersion=1
requiredHostVersionCode=5239
nativeLibrary=libpngquant_bridge.so
androidNdk=28.2.13676358
stl=c++_static
runtimeProbe=libimagequant=2.17.0;libpng=1.6.49;nativeAbi=1;stl=c++_static
discovery=org.autojs.plugin.INFO|org.autojs.plugin.IMAGE_QUANT
category=imagequant-runtime
```

ImageQuantPluginInfoService publishes PluginInfo through IPluginInfoProvider. The host retains the Java bridge and loads this plugin payload into its process only after compatibility and trust checks pass.

******

### ABIs

******

```text
arm64-v8a
armeabi-v7a
x86
x86_64
```

Single-ABI APKs report one ABI. The universal APK reports all four ABIs and is recommended when APK Builder must produce multiple architectures.

******

### Build and verification

******

Build both variants, run JVM tests, and enforce the APK, ELF, JNI, metadata, and license gates:

```powershell
.\gradlew.bat :app:testDebugUnitTest :app:verifyImageQuantApks
```

Publishable release verification additionally requires the Git-ignored `sign.properties` file:

```powershell
.\gradlew.bat :app:verifyImageQuantPublishableApks
```

******

### Runtime behavior

******

The plugin has no standalone interface. A normal host discovers it on demand and rechecks installation, enablement, and version state for every quantization request. Restart AutoJs6 after replacing an already loaded native payload.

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

##### For more release history

* [CHANGELOG.md](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/app/src/main/assets/doc/CHANGELOG-en.md)

******

### License

******

The bridge and libimagequant distribution are provided under GPLv3 or later. libpng retains its upstream license. The statically linked LLVM C++ runtime is covered by Apache License 2.0 with LLVM Exceptions.

Every APK contains `GPL-3.0.txt`, `libimagequant-COPYRIGHT`, `libpng-LICENSE`, `android-ndk-r26b-llvm-NOTICE`, `SOURCE-OFFER.md`, and `BUILD-SOURCE.md` under `assets/licenses/imagequant/`. The complete corresponding native source is under `app/src/main/cpp/`.

******

### Resource Layout

******

```text
.readme/lang_*.json
.changelog/lang_*.json
.python/generate_markdown.py
app/src/main/res/values-*/strings.xml
app/src/main/res/raw-*/plugin_instruction.md
app/src/main/assets/doc/CHANGELOG-*.md
```

`strings.xml` contains localized plugin descriptions; `plugin_instruction.md` contains usage instructions displayed by the host. README and CHANGELOG files are generated from JSON sources by `.python/generate_markdown.py`, with complete CHANGELOG output written to `app/src/main/assets/doc/`.

******

### Links

******

- [AutoJs6](https://docs.autojs6.com/)
- [libimagequant 2.17.0](https://github.com/ImageOptim/libimagequant/tree/2.17.0)
- [libpng 1.6.49](https://github.com/pnggroup/libpng/tree/v1.6.49)


[16 KB page alignment and build verification](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/docs/16kb.md)
