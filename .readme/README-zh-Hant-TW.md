<!--suppress HtmlDeprecatedAttribute, HttpUrlsUsage -->

<div align="center">
  <p>
    <picture>
      <img src="https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/app/src/main/res/mipmap/ic_launcher.png?raw=true" alt="autojs6-plugin-image-quantization-ic-launcher" border="0" width="128" />
    </picture>
  </p>

  <p>適用於 AutoJs6 的 libimagequant 2.17.0 原生執行階段外掛</p>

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

### 語言 (Languages)

******

目前 README.md 支援以下語言:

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

******

### 簡介

******

AutoJs6 Image Quantization 外掛提供 libimagequant 2.17.0 和 libpng 1.6.49 原生執行階段, 用於處理 PNG 品質量化要求.

### 可執行範例與完整指南

把 `input.png` 與範例腳本放在同一目錄即可產生 `output.quantized.png`; 腳本會列印壓縮前後容量, 實際品質, 量化誤差和峰值額外工作記憶體. 完整指南說明 ABI 選擇, 所有參數, 回傳欄位與錯誤碼.

- [可直接執行的 AutoJs6 腳本](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/examples/png-quantization.js)
- [PNG 量化完整指南 (簡體中文)](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/docs/PNG_QUANTIZATION_GUIDE.zh-Hans.md)

### 效果比較

以下是實際透過外掛 x86_64 JNI 路徑處理的 1536x1024 範例. 輸出使用 256 色, speed 4, 盡力而為品質區間和 1.0 抖動. x86_64 逐位元組鎖定展示檔案; 四 ABI 門禁同時驗證索引結構, 壓縮率及解碼後 RGB 誤差.

| 原始全彩 PNG | 外掛量化 PNG |
| --- | --- |
| <img src="https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/docs/assets/market-source.png?raw=true" alt="原始全彩 PNG" width="480" /> | <img src="https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/docs/assets/market-quantized.png?raw=true" alt="外掛量化 PNG" width="480" /> |
| 2,416,557 位元組, 全彩 | 724,168 位元組, 256 色調色盤 |

檔案減少 `1,692,389` 位元組, 即 `70.03%`; 外掛回報實際品質 `69`, 量化誤差 `9.832701580618945`, 解碼後像素 SSIM 為 `0.860355`, PSNR 為 `33.5517 dB`.

以 100% 檢視時, 平滑天空與失焦植物中可見輕微抖動顆粒, 少數低對比紋理有所合併; 主體輪廓, 橙皮, 杯釉, 布料和木紋仍然清晰. 這是單一範例, 並非對任何圖片的壓縮率保證.

******

### 外掛契約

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

ImageQuantPluginInfoService 透過 IPluginInfoProvider 發布 PluginInfo. 主程式保留 Java 橋接層, 並只在相容性和信任檢查通過後將外掛內容載入主程式處理程序.

******

### ABI

******

```text
arm64-v8a
armeabi-v7a
x86
x86_64
```

單 ABI APK 只回報一個 ABI. universal APK 回報全部四種 ABI, 當 APK Builder 需要產生多架構應用程式時建議安裝此版本.

******

### 建置與驗證

******

建置兩種變體, 執行 JVM 測試, 並套用 APK, ELF, JNI, 中繼資料和授權門檻:

```powershell
.\gradlew.bat :app:testDebugUnitTest :app:verifyImageQuantApks
```

可發布 Release APK 的驗證還要求設定未納入版本控制的 `sign.properties`:

```powershell
.\gradlew.bat :app:verifyImageQuantPublishableApks
```

******

### 執行階段行為

******

外掛不提供獨立介面. 一般主程式依需求探索外掛, 並在每次量化要求前重新檢查安裝, 啟用和版本狀態. 如果已載入的原生內容被取代, 請重新啟動 AutoJs6.

******

### 發行歷史

******

# v1.0.1

###### 2026/09/11

* `優化` 建置階段校驗 64 位原生函式庫的 16 KB 頁面大小對齊, 檢查 manifest 契約並輸出 JSON 報告

# v1.0.0

###### 2026/08/31

* `新增` 加入資源安全的 `OPTIONS_API_VERSION=4`: 可設定的像素數與額外工作記憶體預算預設限制 16000000 像素和 256 MiB, 在 OOM 前回傳帶詳情的型別化例外; 結果報告計入預算的峰值記憶體, 明確取消或宿主停止腳本會中斷活動原生工作
* `新增` 加入色彩正確的 `OPTIONS_API_VERSION=3` 輸入輸出: 常見, 硬體與廣色域 Bitmap 統一正規化為 sRGB; `preserveAlpha` 控制 tRNS 或不透明輸出; 新增 FileDescriptor 入口串流寫入 PNG, 無需建構完整編碼位元組陣列
* `新增` 發布適用於 AutoJs6 的獨立 libimagequant 2.17.0 和 libpng 1.6.49 原生執行階段外掛, 支援契約版本 1 探索機制
* `新增` 提供 arm64-v8a, armeabi-v7a, x86, x86_64 和 universal APK. 每個單 ABI APK 包含一個對應 ABI 的 libpngquant_bridge.so, universal APK 包含四個 ABI 酬載且每個 ABI 各有一個使用 c++_static 建置的自包含 libpngquant_bridge.so
* `新增` 封裝本地化中繼資料及完整 GPLv3, 上游授權, 對應原始碼提供說明和可重現建置資料
* `修復` 強化 JNI 橋接層, 支援含 stride 的輸入列, 檢查原生回傳值和大小, 將 libpng longjmp 限制在純 C 邊界並轉換 Java 例外
* `優化` 新增四 ABI JNI 迴歸涵蓋, 穩定調色盤與像素黃金標準, 確定性的畸形配置模糊測試, 以及依照 `BUILD-SOURCE.md` 的清理重建執行階段 ELF 指紋驗證
* `優化` 新增可直接執行的 PNG 到 PNG AutoJs6 範例, 中英文參數與安裝疑難排解指南, 以及經指紋門檻和四 ABI 驗證的實際效果比較, 範例容量減少 70.03%
* `優化` 加入 JVM 和 APK 門檻, 驗證契約中繼資料, ABI 清單, ELF 架構, NDK 來源, JNI 匯出, 靜態相依性和授權資產
* `優化` 產生的 Release APK 檔名包含版本號/ABI 變體和 CRC32 摘要

##### 更多發行歷史可參閱

* [CHANGELOG.md](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/app/src/main/assets/doc/CHANGELOG-zh-Hant-TW.md)

******

### 授權

******

橋接層和 libimagequant 發行內容依 GPLv3 或更高版本授權. libpng 保留其上游授權. 靜態連結的 LLVM C++ 執行階段使用附帶 LLVM 例外條款的 Apache License 2.0.

每個 APK 均包含 `assets/licenses/imagequant/GPL-3.0.txt`, `libimagequant-COPYRIGHT`, `libpng-LICENSE`, `android-ndk-r26b-llvm-NOTICE`, `SOURCE-OFFER.md` 和 `BUILD-SOURCE.md`. 完整的對應原生原始碼位於 `app/src/main/cpp/`.

******

### 資源結構

******

```text
.readme/lang_*.json
.changelog/lang_*.json
.python/generate_markdown.py
app/src/main/res/values-*/strings.xml
app/src/main/res/raw-*/plugin_instruction.md
app/src/main/assets/doc/CHANGELOG-*.md
```

`strings.xml` 提供外掛描述本地化; `plugin_instruction.md` 提供主程式端展示的外掛說明. README 與 CHANGELOG 由 `.python/generate_markdown.py` 根據 JSON 來源檔產生, 完整 CHANGELOG 輸出至 `app/src/main/assets/doc/`.

******

### 相關連結

******

- [AutoJs6](https://docs.autojs6.com/)
- [libimagequant 2.17.0](https://github.com/ImageOptim/libimagequant/tree/2.17.0)
- [libpng 1.6.49](https://github.com/pnggroup/libpng/tree/v1.6.49)


[16 KB page alignment and build verification](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/docs/16kb.md)
