<!--suppress HtmlDeprecatedAttribute, HttpUrlsUsage -->

<div align="center">
  <p>
    <picture>
      <img src="https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/app/src/main/res/mipmap/ic_launcher.png?raw=true" alt="autojs6-plugin-image-quantization-ic-launcher" border="0" width="128" />
    </picture>
  </p>

  <p>AutoJs6용 libimagequant 2.17.0 네이티브 런타임 플러그인</p>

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

### 언어 (Languages)

******

현재 README.md는 다음 언어를 지원합니다:

- [简体中文 [zh-Hans]](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/.readme/README-zh-Hans.md)
- [繁體中文 (香港) [zh-Hant-HK]](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/.readme/README-zh-Hant-HK.md)
- [繁體中文 (台灣) [zh-Hant-TW]](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/.readme/README-zh-Hant-TW.md)
- [English [en]](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/.readme/README-en.md)
- [Français [fr]](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/.readme/README-fr.md)
- [Español [es]](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/.readme/README-es.md)
- [日本語 [ja]](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/.readme/README-ja.md)
- 한국어 [ko] # 현재
- [Русский [ru]](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/.readme/README-ru.md)
- [العربية [ar]](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/.readme/README-ar.md)

******

### 소개

******

AutoJs6 Image Quantization 플러그인은 PNG 품질 양자화 요청에 사용하는 libimagequant 2.17.0 및 libpng 1.6.49 네이티브 런타임을 제공합니다.

### 실행 가능한 예제와 전체 가이드

`input.png`를 예제와 같은 디렉터리에 두면 `output.quantized.png`가 생성됩니다. 스크립트는 처리 전후 크기, 실제 품질, 양자화 오차 및 추가 작업 메모리 최고값을 출력합니다. 전체 가이드는 ABI 선택, 모든 옵션, 결과 필드 및 오류 코드를 설명합니다.

- [바로 실행할 수 있는 AutoJs6 스크립트](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/examples/png-quantization.js)
- [PNG 양자화 전체 가이드 (영어)](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/docs/PNG_QUANTIZATION_GUIDE.en.md)

### 출력 비교

이 1536x1024 샘플은 플러그인의 실제 x86_64 JNI 경로에서 256색, speed 4, 최선 노력 품질 범위와 1.0 디더링으로 처리했습니다. x86_64는 표시 파일을 바이트 단위로 고정하며 4 ABI 게이트는 인덱스 구조, 압축률 및 디코딩 RGB 오차도 검증합니다.

| 원본 truecolor PNG | 플러그인 양자화 PNG |
| --- | --- |
| <img src="https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/docs/assets/market-source.png?raw=true" alt="원본 truecolor PNG" width="480" /> | <img src="https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/docs/assets/market-quantized.png?raw=true" alt="플러그인 양자화 PNG" width="480" /> |
| 2,416,557바이트, truecolor | 724,168바이트, 256색 팔레트 |

파일은 `1,692,389`바이트, 즉 `70.03%` 감소했습니다. 플러그인이 보고한 실제 품질은 `69`, 양자화 오차는 `9.832701580618945`이며 디코딩 픽셀 SSIM은 `0.860355`, PSNR은 `33.5517 dB`입니다.

100% 보기에서는 부드러운 하늘과 흐린 식물에 약한 디더 입자가 보이고 일부 저대비 질감이 합쳐집니다. 피사체 가장자리, 오렌지 껍질, 도자기 유약, 리넨과 나뭇결은 선명하게 유지됩니다. 이는 실제 한 샘플이며 모든 이미지에 같은 비율을 보장하지 않습니다.

******

### 플러그인 계약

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

ImageQuantPluginInfoService는 IPluginInfoProvider를 통해 PluginInfo를 제공합니다. 호스트는 Java 브리지를 유지하고 호환성과 신뢰 검사를 통과한 경우에만 플러그인 페이로드를 호스트 프로세스에 로드합니다.

******

### ABI

******

```text
arm64-v8a
armeabi-v7a
x86
x86_64
```

단일 ABI APK는 하나의 ABI만 보고합니다. universal APK는 네 가지 ABI를 모두 보고하며 APK Builder에서 여러 아키텍처를 생성할 때 권장됩니다.

******

### 빌드 및 검증

******

두 변형을 빌드하고 JVM 테스트와 APK, ELF, JNI, 메타데이터 및 라이선스 검사를 실행합니다:

```powershell
.\gradlew.bat :app:testDebugUnitTest :app:verifyImageQuantApks
```

게시 가능한 Release APK 검증에는 Git에서 제외된 `sign.properties` 파일도 필요합니다:

```powershell
.\gradlew.bat :app:verifyImageQuantPublishableApks
```

******

### 런타임 동작

******

플러그인에는 독립 실행형 인터페이스가 없습니다. 일반 호스트는 필요할 때 플러그인을 검색하고 각 요청마다 설치, 활성화 및 버전을 다시 확인합니다. 이미 로드된 네이티브 페이로드를 교체한 후에는 AutoJs6를 다시 시작하십시오.

******

### 릴리스 기록

******

# v1.0.1

###### 2026/09/11

* `개선` 64비트 네이티브 라이브러리의 16 KB 페이지 정렬을 빌드 시 검증, manifest 계약 검사 및 JSON 보고서 지원

# v1.0.0

###### 2026/08/31

* `기능` 리소스 안전 `OPTIONS_API_VERSION=4` 추가: 기본 16000000 픽셀 및 256 MiB 추가 작업 메모리 예산을 설정할 수 있고 OOM 전에 세부 정보가 있는 형식화 예외로 실패합니다; 결과는 계산된 최대 메모리를 보고하며 명시적 취소 또는 호스트 스크립트 중지가 활성 네이티브 작업을 중단합니다
* `기능` 색상을 정확히 처리하는 `OPTIONS_API_VERSION=3` 입출력을 추가했습니다: 일반, 하드웨어 및 광색역 Bitmap을 sRGB로 정규화하고, `preserveAlpha`가 tRNS 또는 불투명 출력을 제어하며, 새로운 FileDescriptor 진입점이 전체 인코딩 바이트 배열을 만들지 않고 PNG를 스트리밍합니다
* `기능` 계약 버전 1 검색을 지원하는 AutoJs6용 독립 libimagequant 2.17.0 및 libpng 1.6.49 네이티브 런타임 플러그인 출시
* `기능` arm64-v8a, armeabi-v7a, x86 및 x86_64용 단일 ABI APK와 ABI마다 c++_static으로 빌드한 자체 포함 libpngquant_bridge.so 하나씩을 포함하는 universal APK 추가
* `기능` 현지화된 메타데이터와 완전한 GPLv3, 업스트림 라이선스, 대응 소스 제공 및 재현 가능한 빌드 자료 포함
* `수정` stride 인식 입력 행, 반환값과 크기 검사, libpng longjmp용 순수 C 경계 및 Java 예외 변환으로 JNI 브리지 강화
* `개선` 4개 ABI JNI 회귀 범위, 안정적인 팔레트 및 픽셀 골든, 잘못된 레이아웃의 결정적 퍼즈 테스트, `BUILD-SOURCE.md`와 대조하는 클린 재빌드 런타임 ELF 지문 검증을 추가했습니다
* `개선` 바로 실행 가능한 PNG 대 PNG AutoJs6 예제, 한영 매개변수와 설치 및 문제 해결 가이드, 4개 ABI에서 검증된 샘플 70.03% 감소의 실제 출력 비교와 지문 게이트를 추가했습니다
* `개선` 계약 메타데이터, ABI, ELF 아키텍처, NDK 출처, JNI 내보내기, 정적 종속성 및 라이선스 자산을 위한 JVM 및 APK 검사 추가
* `개선` Release APK 파일 이름에 버전, ABI 변형 및 CRC32 다이제스트 추가

##### 더 많은 릴리스 기록

* [CHANGELOG.md](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/app/src/main/assets/doc/CHANGELOG-ko.md)

******

### 라이선스

******

브리지와 libimagequant 배포물은 GPLv3 이상으로 제공됩니다. libpng는 업스트림 라이선스를 유지합니다. 정적으로 링크된 LLVM C++ 런타임에는 LLVM 예외가 포함된 Apache License 2.0이 적용됩니다.

각 APK의 `assets/licenses/imagequant/`에는 `GPL-3.0.txt`, `libimagequant-COPYRIGHT`, `libpng-LICENSE`, `android-ndk-r26b-llvm-NOTICE`, `SOURCE-OFFER.md`, `BUILD-SOURCE.md`가 포함됩니다. 완전한 대응 네이티브 소스는 `app/src/main/cpp/`에 있습니다.

******

### 리소스 구조

******

```text
.readme/lang_*.json
.changelog/lang_*.json
.python/generate_markdown.py
app/src/main/res/values-*/strings.xml
app/src/main/res/raw-*/plugin_instruction.md
app/src/main/assets/doc/CHANGELOG-*.md
```

`strings.xml`에는 현지화된 플러그인 설명이 포함됩니다; `plugin_instruction.md`에는 호스트에서 표시하는 사용 설명이 포함됩니다. README와 CHANGELOG는 `.python/generate_markdown.py`가 JSON 소스에서 생성하며 완전한 CHANGELOG는 `app/src/main/assets/doc/`에 출력됩니다.

******

### 링크

******

- [AutoJs6](https://docs.autojs6.com/)
- [libimagequant 2.17.0](https://github.com/ImageOptim/libimagequant/tree/2.17.0)
- [libpng 1.6.49](https://github.com/pnggroup/libpng/tree/v1.6.49)


[16 KB page alignment and build verification](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/docs/16kb.md)
