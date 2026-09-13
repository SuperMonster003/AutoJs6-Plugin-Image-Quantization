<!--suppress HtmlDeprecatedAttribute, HttpUrlsUsage -->

<div align="center">
  <p>
    <picture>
      <img src="https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/app/src/main/res/mipmap/ic_launcher.png?raw=true" alt="autojs6-plugin-image-quantization-ic-launcher" border="0" width="128" />
    </picture>
  </p>

  <h1>AutoJs6 Image Quantization</h1>

  <p>libimagequant 2.17.0 (pngquant 엔진) 으로 PNG를 압축하는 AutoJs6용 네이티브 런타임 플러그인</p>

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

### 언어 (Languages)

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

### 이것은 무엇인가

Image Quantization은 AutoJs6용 네이티브 런타임 플러그인입니다. pngquant 뒤에 있는 양자화 엔진 libimagequant 2.17.0과 libpng 1.6.49를 AutoJs6에 포함하여 스크립트가 PNG 이미지를 양자화 (손실 압축) 할 수 있게 합니다: 눈으로는 거의 무손실인 상태를 유지하면서 색상 수와 파일 크기를 크게 줄입니다. 플러그인 자체에는 화면이 없습니다. 설치하고 플러그인 센터에서 활성화하면 필요할 때 AutoJs6가 자동으로 호출합니다.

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

### 주요 특징

- PNG 양자화: pngquant와 동일한 libimagequant 2.17.0 엔진으로 트루컬러 PNG를 더 작은 팔레트 PNG로 변환하여 대개 파일 크기를 크게 줄입니다.
- 네이티브 성능: 핵심이 NDK를 통해 C/C++ 네이티브 코드로 실행되어 빠르고 메모리 사용량을 억제합니다.
- 모든 아키텍처: arm64-v8a, armeabi-v7a, x86, x86_64 단일 ABI 빌드와 네 가지를 모두 포함하는 universal 빌드를 제공합니다.
- 화면 없음, 관리 불필요: 런처 아이콘을 추가하지 않습니다. 설치하고 활성화하기만 하면 AutoJs6가 필요할 때 검색하고 호출합니다.
- 오픈이며 규정 준수: GPLv3, 업스트림 라이선스, 대응 소스 제공, 재현 가능한 빌드 자료를 포함합니다.
- 견고화: JNI 브리지가 입력 크기, stride, 반환값, 네이티브 오류를 엄격히 검증하므로 잘못된 입력이 호스트 프로세스를 중단시키지 않습니다.

### 동작 원리

AutoJs6 (호스트) 는 검색 메커니즘으로 이 플러그인을 찾아 플러그인이 보고하는 PluginInfo (계약 버전, 엔진, 지원 아키텍처 등) 를 읽습니다. 양자화 요청마다 호스트는 플러그인이 설치되어 있고 활성화되어 있으며 버전이 호환되는지 다시 확인한 뒤에야 네이티브 라이브러리를 호스트 프로세스에 로드하여 압축을 수행합니다. 호스트는 항상 Java 브리지를 유지하며 호환성과 신뢰 검사를 통과한 페이로드만 로드합니다. 참고: 네이티브 라이브러리가 이미 메모리에 로드된 뒤에 업데이트한 경우, 변경을 적용하려면 AutoJs6를 다시 시작하십시오.

### 설치 및 사용

1. Releases 페이지에서 APK를 다운로드합니다. 기기 아키텍처를 모르면 universal 빌드를, 더 작은 다운로드를 원하면 기기에 맞는 단일 ABI 빌드를 선택합니다 (arm64-v8a는 대부분의 최신 휴대폰에 적합합니다).
2. 기기에 APK를 설치합니다. 시스템이 알 수 없는 출처의 앱 설치 허용을 요청할 수 있습니다.
3. AutoJs6를 열고 플러그인 센터에서 Image Quantization을 찾아 활성화합니다.
4. AutoJs6 문서가 설명하는 방식으로 스크립트에서 PNG 양자화를 호출합니다. 플러그인에는 독립 화면이 없으며 호스트가 모든 것을 제어합니다.
5. AutoJs6가 이미 실행 중일 때 플러그인을 업그레이드했다면, 새 네이티브 라이브러리를 적용하기 위해 AutoJs6를 다시 시작하십시오.

### 자주 묻는 질문

**이 플러그인은 실제로 무엇을 하나요?**

AutoJs6에 PNG 양자화 (손실 압축) 를 추가합니다: 트루컬러 PNG를 팔레트 PNG로 변환하여 눈으로는 거의 무손실인 상태로 크기를 크게 줄입니다. 명령줄 도구 pngquant와 유사합니다.

**설치했는데 화면이 없는 이유는 무엇인가요?**

의도된 설계입니다. 이 플러그인은 화면이 없는 순수 런타임 구성 요소이며, 설치하고 플러그인 센터에서 활성화하면 스크립트가 필요로 할 때 AutoJs6가 자동으로 호출합니다.

**어떤 APK를 다운로드해야 하나요?**

잘 모르겠으면 universal을 선택합니다 (네 가지 아키텍처를 모두 포함). 더 작은 다운로드를 원하면 기기에 맞는 단일 ABI 빌드를 선택합니다. 대부분의 최신 휴대폰은 arm64-v8a입니다.

**업데이트가 적용되지 않으면 어떻게 하나요?**

업데이트 전에 AutoJs6가 이미 네이티브 라이브러리를 메모리에 로드했다면 AutoJs6를 다시 시작한 뒤 다시 시도하십시오.

**어떤 버전의 AutoJs6가 필요한가요?**

호스트 버전 코드가 5239 이상인 AutoJs6가 필요합니다. 더 낮은 버전에서는 호스트가 이 플러그인을 로드하지 않습니다.

**어떤 권한을 요청하며 안전한가요?**

플러그인에는 독립 화면이 없고 네이티브 양자화 기능만 제공합니다. 호스트는 호환성과 신뢰 검사를 통과한 뒤에만 로드합니다. 신뢰할 수 있는 출처 (공식 Releases) 에서만 설치하십시오.

### 기술 사양

아래 내용은 고급 사용자와 통합 개발자를 위한 것으로 일반 사용에는 필요하지 않습니다. 플러그인은 ImageQuantPluginInfoService를 통해 IPluginInfoProvider로 PluginInfo를 게시하며, 호스트는 이 계약에 따라 검색하고 로드합니다:

```text
applicationId=io.github.supermonster003.autojs6.plugin.imagequant
pluginId=imagequant
engine=imagequant
variant=2.17.0
contractVersion=1
optionsApiVersion=1
requiredHostVersionCode=5239
nativeLibrary=libpngquant_bridge.so
androidNdk=28.2.13676358
stl=c++_static
runtimeProbe=libimagequant=2.17.0;libpng=1.6.49;nativeAbi=1;stl=c++_static
discovery=org.autojs.plugin.INFO|org.autojs.plugin.IMAGE_QUANT
category=imagequant-runtime
```

호스트는 Java 브리지를 유지하고 호환성과 신뢰 검사를 통과한 경우에만 네이티브 페이로드를 호스트 프로세스에 로드합니다.

**지원 ABI (기기 아키텍처)**

```text
arm64-v8a
armeabi-v7a
x86
x86_64
```

단일 ABI APK는 하나의 ABI만 보고하고 universal APK는 네 가지를 모두 보고합니다. APK Builder에서 여러 아키텍처를 생성해야 할 때는 universal 빌드를 설치하십시오.

**런타임 동작**

플러그인에는 독립 실행형 인터페이스가 없습니다. 일반 호스트는 필요할 때 플러그인을 검색하고 각 요청마다 설치, 활성화 및 버전을 다시 확인합니다. 이미 로드된 네이티브 페이로드를 교체한 후에는 AutoJs6를 다시 시작하십시오.

### 빌드 및 검증

두 변형을 빌드하고 JVM 테스트와 APK, ELF, JNI, 메타데이터 및 라이선스 검사를 실행합니다:

```powershell
.\gradlew.bat :app:testDebugUnitTest :app:verifyImageQuantApks
```

게시 가능한 Release APK 검증에는 Git에서 제외된 `sign.properties` 파일도 필요합니다:

```powershell
.\gradlew.bat :app:verifyImageQuantPublishableApks
```

### 로드맵

v1.0.1은 이미 안정적인 PNG 양자화 네이티브 런타임을 제공합니다. 아래 링크는 향후 선택적 방향 (스크립트 API, 조정 가능한 매개변수, 성능, 테스트 등) 을 나열합니다. 체크 상태는 실제 진행 상황을 나타내며, 체크되지 않은 항목이 현재 릴리스에 포함됨을 의미하지는 않습니다. 전체 목록 보기:

- [ROADMAP.md](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/ROADMAP.md)

### 릴리스 기록

#### v1.0.2

###### 2026/09/13

* `수정` 버전 날짜를 일관된 영어 형식으로 표시
* `개선` 다운로드 파일 생성 전에 릴리스 APK의 버전, 서명 및 전체 변형 구성을 검증

#### v1.0.1

###### 2026/09/13

* `개선` 주요 기능, 설치 단계, 자주 묻는 질문을 정리하고 앱 내 다국어 사용 안내를 통일
* `개선` 64비트 네이티브 라이브러리의 16 KB 페이지 정렬을 빌드 시 검증, manifest 계약 검사 및 JSON 보고서 지원

#### v1.0.0

###### 2026/08/31

* `기능` 리소스 안전 `OPTIONS_API_VERSION=4` 추가: 기본 16000000 픽셀 및 256 MiB 추가 작업 메모리 예산을 설정할 수 있고 OOM 전에 세부 정보가 있는 형식화 예외로 실패합니다; 결과는 계산된 최대 메모리를 보고하며 명시적 취소 또는 호스트 스크립트 중지가 활성 네이티브 작업을 중단합니다
* `기능` 색상을 정확히 처리하는 `OPTIONS_API_VERSION=3` 입출력을 추가했습니다: 일반, 하드웨어 및 광색역 Bitmap을 sRGB로 정규화하고, `preserveAlpha`가 tRNS 또는 불투명 출력을 제어하며, 새로운 FileDescriptor 진입점이 전체 인코딩 바이트 배열을 만들지 않고 PNG를 스트리밍합니다
* `기능` 첫 릴리스: AutoJs6에 PNG 양자화 (손실 압축) 를 제공합니다. pngquant와 동일한 엔진 libimagequant 2.17.0을 libpng 1.6.49와 함께 포함하며, 계약 버전 1을 통해 호스트가 자동으로 검색합니다
* `기능` arm64-v8a, armeabi-v7a, x86, x86_64 단일 ABI 빌드와 네 가지 아키텍처를 모두 포함하는 universal 빌드를 제공합니다. 기기를 잘 모르면 universal 빌드를 설치하면 됩니다 (각 단일 ABI 빌드에는 해당 libpngquant_bridge.so가 들어 있고, universal 빌드에는 ABI마다 c++_static으로 빌드한 자체 포함 라이브러리가 하나씩 들어 있습니다)
* `기능` 지원하는 모든 언어의 현지화 문서와 함께 GPLv3 및 업스트림 라이선스, 대응 소스 제공, 재현 가능한 빌드 자료를 포함합니다
* `수정` JNI 브리지 견고화: stride를 고려한 이미지 행을 올바르게 처리하고, 네이티브 반환값과 크기를 엄격히 검사하며, libpng longjmp를 순수 C 경계로 제한하고, 저수준 오류를 Java 예외로 변환하여 잘못된 입력이 충돌을 일으키지 않도록 했습니다
* `개선` 4개 ABI JNI 회귀 범위, 안정적인 팔레트 및 픽셀 골든, 잘못된 레이아웃의 결정적 퍼즈 테스트, `BUILD-SOURCE.md`와 대조하는 클린 재빌드 런타임 ELF 지문 검증을 추가했습니다
* `개선` 바로 실행 가능한 PNG 대 PNG AutoJs6 예제, 한영 매개변수와 설치 및 문제 해결 가이드, 4개 ABI에서 검증된 샘플 70.03% 감소의 실제 출력 비교와 지문 게이트를 추가했습니다
* `개선` 패키징 시점에 계약 메타데이터, ABI 목록, ELF 아키텍처, NDK 출처, JNI 내보내기, 정적 종속성, 라이선스 자산을 검증하는 JVM 및 APK 게이트 일체를 추가하여 모든 릴리스를 규정 준수하고 신뢰할 수 있게 유지합니다
* `개선` Release APK 파일 이름에 버전, ABI 변형, CRC32 다이제스트를 포함하여 배포 시 빠르게 대조할 수 있도록 했습니다

##### 더 많은 릴리스 기록

* [CHANGELOG.md](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/app/src/main/assets/doc/CHANGELOG-ko.md)

### 라이선스

브리지와 libimagequant 배포물은 GPLv3 이상으로 제공됩니다. libpng는 업스트림 라이선스를 유지합니다. 정적으로 링크된 LLVM C++ 런타임에는 LLVM 예외가 포함된 Apache License 2.0이 적용됩니다.

각 APK의 `assets/licenses/imagequant/`에는 `GPL-3.0.txt`, `libimagequant-COPYRIGHT`, `libpng-LICENSE`, `android-ndk-r26b-llvm-NOTICE`, `SOURCE-OFFER.md`, `BUILD-SOURCE.md`가 포함됩니다. 완전한 대응 네이티브 소스는 `app/src/main/cpp/`에 있습니다.

### 리소스 구조

```text
.readme/lang_*.json
.changelog/lang_*.json
.python/generate_markdown.py
app/src/main/res/values-*/strings.xml
app/src/main/res/raw-*/plugin_instruction.md
app/src/main/assets/doc/CHANGELOG-*.md
```

`strings.xml`에는 현지화된 플러그인 설명이 포함됩니다; `plugin_instruction.md`에는 호스트에서 표시하는 사용 설명이 포함됩니다. README와 CHANGELOG는 `.python/generate_markdown.py`가 JSON 소스에서 생성하며 완전한 CHANGELOG는 `app/src/main/assets/doc/`에 출력됩니다.

### 링크

- [AutoJs6](https://docs.autojs6.com/)
- [libimagequant 2.17.0](https://github.com/ImageOptim/libimagequant/tree/2.17.0)
- [libpng 1.6.49](https://github.com/pnggroup/libpng/tree/v1.6.49)


[16 KB page alignment and build verification](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/docs/16kb.md)
