<div align="center">

# Image Quantization

AutoJs6용 libimagequant 2.17.0 네이티브 런타임 플러그인

[Releases](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/releases) | [Issues](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/issues) | [GPLv3](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/LICENSE)

</div>

## 언어

이 README는 다음 언어로 제공됩니다:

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

## 소개

AutoJs6 Image Quantization 플러그인은 PNG 품질 양자화 요청에 사용하는 libimagequant 2.17.0 및 libpng 1.6.49 네이티브 런타임을 제공합니다.

## 플러그인 계약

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

ImageQuantPluginInfoService는 IPluginInfoProvider를 통해 PluginInfo를 제공합니다. 호스트는 Java 브리지를 유지하고 호환성과 신뢰 검사를 통과한 경우에만 플러그인 페이로드를 호스트 프로세스에 로드합니다.

## ABI

```text
arm64-v8a
armeabi-v7a
x86
x86_64
universal
```

단일 ABI APK는 하나의 ABI만 보고합니다. universal APK는 네 가지 ABI를 모두 보고하며 APK Builder에서 여러 아키텍처를 생성할 때 권장됩니다.

## 빌드 및 검증

두 변형을 빌드하고 JVM 테스트와 APK, ELF, JNI, 메타데이터 및 라이선스 검사를 실행합니다:

```powershell
.\gradlew.bat :app:testDebugUnitTest :app:verifyImageQuantApks
```

Publishable release verification additionally requires ignored `sign.properties`:

```powershell
.\gradlew.bat :app:verifyImageQuantPublishableApks
```

## 런타임 동작

플러그인에는 독립 실행형 인터페이스가 없습니다. 일반 호스트는 필요할 때 플러그인을 검색하고 각 요청마다 설치, 활성화 및 버전을 다시 확인합니다. 이미 로드된 네이티브 페이로드를 교체한 후에는 AutoJs6를 다시 시작하십시오.

## 릴리스 기록

# v1.0.0

###### 2026/07/23

* `기능` 계약 버전 1 검색을 지원하는 AutoJs6용 독립 libimagequant 2.17.0 및 libpng 1.6.49 네이티브 런타임 플러그인 출시
* `기능` c++_static으로 빌드한 단일 자체 포함 libpngquant_bridge.so를 가진 arm64-v8a, armeabi-v7a, x86, x86_64 및 universal APK 추가
* `기능` 현지화된 메타데이터와 완전한 GPLv3, 업스트림 라이선스, 대응 소스 제공 및 재현 가능한 빌드 자료 포함
* `수정` stride 인식 입력 행, 반환값과 크기 검사, libpng longjmp용 순수 C 경계 및 Java 예외 변환으로 JNI 브리지 강화
* `개선` 계약 메타데이터, ABI, ELF 아키텍처, NDK 출처, JNI 내보내기, 정적 종속성 및 라이선스 자산을 위한 JVM 및 APK 검사 추가

[CHANGELOG.md](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/app/src/main/assets/doc/CHANGELOG-ko.md)

## 라이선스

브리지와 libimagequant 배포물은 GPLv3 이상으로 제공됩니다. libpng는 업스트림 라이선스를 유지합니다. 정적으로 링크된 LLVM C++ 런타임에는 LLVM 예외가 포함된 Apache License 2.0이 적용됩니다.

Every APK contains `assets/licenses/imagequant/GPL-3.0.txt`, `libimagequant-COPYRIGHT`, `libpng-LICENSE`, `android-ndk-r26b-llvm-NOTICE`, `SOURCE-OFFER.md`, and `BUILD-SOURCE.md`. The complete corresponding native source is under `app/src/main/cpp/`.

## 링크

- [AutoJs6](https://docs.autojs6.com/)
- [libimagequant 2.17.0](https://github.com/ImageOptim/libimagequant/tree/2.17.0)
- [libpng 1.6.49](https://github.com/pnggroup/libpng/tree/v1.6.49)
