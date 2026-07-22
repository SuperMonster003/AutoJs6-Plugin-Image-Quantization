<div align="center">

# Image Quantization

適用於 AutoJs6 的 libimagequant 2.17.0 原生執行階段外掛

[Releases](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/releases) | [Issues](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/issues) | [GPLv3](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/LICENSE)

</div>

## 語言

此 README 提供以下語言版本:

- [简体中文 [zh-Hans]](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/.readme/README-zh-Hans.md)
- [繁體中文 (香港) [zh-Hant-HK]](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/.readme/README-zh-Hant-HK.md)
- 繁體中文 (台灣) [zh-Hant-TW] # 目前
- [English [en]](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/.readme/README-en.md)
- [Français [fr]](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/.readme/README-fr.md)
- [Español [es]](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/.readme/README-es.md)
- [日本語 [ja]](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/.readme/README-ja.md)
- [한국어 [ko]](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/.readme/README-ko.md)
- [Русский [ru]](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/.readme/README-ru.md)
- [العربية [ar]](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/.readme/README-ar.md)

## 簡介

AutoJs6 Image Quantization 外掛提供 libimagequant 2.17.0 和 libpng 1.6.49 原生執行階段, 用於處理 PNG 品質量化要求.

## 外掛契約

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

ImageQuantPluginInfoService 透過 IPluginInfoProvider 發布 PluginInfo. 主程式保留 Java 橋接層, 並只在相容性和信任檢查通過後將外掛內容載入主程式處理程序.

## ABI

```text
arm64-v8a
armeabi-v7a
x86
x86_64
universal
```

單 ABI APK 只回報一個 ABI. universal APK 回報全部四種 ABI, 當 APK Builder 需要產生多架構應用程式時建議安裝此版本.

## 建置與驗證

建置兩種變體, 執行 JVM 測試, 並套用 APK, ELF, JNI, 中繼資料和授權門檻:

```powershell
.\gradlew.bat :app:testDebugUnitTest :app:verifyImageQuantApks
```

Publishable release verification additionally requires ignored `sign.properties`:

```powershell
.\gradlew.bat :app:verifyImageQuantPublishableApks
```

## 執行階段行為

外掛不提供獨立介面. 一般主程式依需求探索外掛, 並在每次量化要求前重新檢查安裝, 啟用和版本狀態. 如果已載入的原生內容被取代, 請重新啟動 AutoJs6.

## 版本記錄

# v1.0.0

###### 2026/07/23

* `功能` 發布適用於 AutoJs6 的獨立 libimagequant 2.17.0 和 libpng 1.6.49 原生執行階段外掛, 支援契約版本 1 探索機制
* `功能` 提供 arm64-v8a, armeabi-v7a, x86, x86_64 和 universal APK, 每個 APK 只包含使用 c++_static 建置的自包含 libpngquant_bridge.so
* `功能` 封裝本地化中繼資料及完整 GPLv3, 上游授權, 對應原始碼提供說明和可重現建置資料
* `修正` 強化 JNI 橋接層, 支援含 stride 的輸入列, 檢查原生回傳值和大小, 將 libpng longjmp 限制在純 C 邊界並轉換 Java 例外
* `改進` 加入 JVM 和 APK 門檻, 驗證契約中繼資料, ABI 清單, ELF 架構, NDK 來源, JNI 匯出, 靜態相依性和授權資產

[CHANGELOG.md](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/app/src/main/assets/doc/CHANGELOG-zh-Hant-TW.md)

## 授權

橋接層和 libimagequant 發行內容依 GPLv3 或更高版本授權. libpng 保留其上游授權. 靜態連結的 LLVM C++ 執行階段使用附帶 LLVM 例外條款的 Apache License 2.0.

Every APK contains `assets/licenses/imagequant/GPL-3.0.txt`, `libimagequant-COPYRIGHT`, `libpng-LICENSE`, `android-ndk-r26b-llvm-NOTICE`, `SOURCE-OFFER.md`, and `BUILD-SOURCE.md`. The complete corresponding native source is under `app/src/main/cpp/`.

## 連結

- [AutoJs6](https://docs.autojs6.com/)
- [libimagequant 2.17.0](https://github.com/ImageOptim/libimagequant/tree/2.17.0)
- [libpng 1.6.49](https://github.com/pnggroup/libpng/tree/v1.6.49)
