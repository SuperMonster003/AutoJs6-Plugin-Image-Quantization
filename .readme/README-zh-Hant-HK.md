<!--suppress HtmlDeprecatedAttribute, HttpUrlsUsage -->

<div align="center">
  <p>
    <picture>
      <img src="https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/app/src/main/res/mipmap/ic_launcher.png?raw=true" alt="autojs6-plugin-image-quantization-ic-launcher" border="0" width="128" />
    </picture>
  </p>

  <h1>AutoJs6 Image Quantization</h1>

  <p>為 AutoJs6 腳本提供 PNG 量化 (有損壓縮) 能力的原生執行階段插件, 內建 pngquant 同款引擎 libimagequant 2.17.0</p>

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

### 語言 (Languages)

目前 README.md 支援以下語言:

- [简体中文 [zh-Hans]](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/.readme/README-zh-Hans.md)
- 繁體中文 (香港) [zh-Hant-HK] # 目前
- [繁體中文 (台灣) [zh-Hant-TW]](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/.readme/README-zh-Hant-TW.md)
- [English [en]](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/.readme/README-en.md)
- [Français [fr]](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/.readme/README-fr.md)
- [Español [es]](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/.readme/README-es.md)
- [日本語 [ja]](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/.readme/README-ja.md)
- [한국어 [ko]](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/.readme/README-ko.md)
- [Русский [ru]](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/.readme/README-ru.md)
- [العربية [ar]](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/.readme/README-ar.md)

### 這是甚麼

Image Quantization 是一個給 AutoJs6 使用的原生執行階段插件. 它把 pngquant 背後的量化引擎 libimagequant 2.17.0 和 libpng 1.6.49 封裝進 AutoJs6, 讓腳本可以對 PNG 圖片做量化 (有損壓縮): 在肉眼幾乎無損的前提下, 大幅減少顏色數量和檔案體積. 插件本身沒有介面, 安裝並在插件中心啟用後, 由 AutoJs6 在需要時自動呼叫.

### 可執行範例與完整指南

把 `input.png` 與範例腳本放在同一目錄即可產生 `output.quantized.png`; 腳本會列印壓縮前後體積, 實際品質, 量化誤差和峰值額外工作記憶體. 完整指南說明 ABI 選擇, 所有參數, 傳回欄位與錯誤碼.

- [可直接執行的 AutoJs6 腳本](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/examples/png-quantization.js)
- [PNG 量化完整指南 (簡體中文)](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/docs/PNG_QUANTIZATION_GUIDE.zh-Hans.md)

### 效果比較

以下是實際透過插件 x86_64 JNI 路徑處理的 1536x1024 範例. 輸出使用 256 色, speed 4, 盡力而為品質區間和 1.0 抖動. x86_64 逐位元組鎖定展示檔案; 四 ABI 門禁同時驗證索引結構, 壓縮率及解碼後 RGB 誤差.

| 原始真彩色 PNG | 插件量化 PNG |
| --- | --- |
| <img src="https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/docs/assets/market-source.png?raw=true" alt="原始真彩色 PNG" width="480" /> | <img src="https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/docs/assets/market-quantized.png?raw=true" alt="插件量化 PNG" width="480" /> |
| 2,416,557 位元組, 真彩色 | 724,168 位元組, 256 色調色盤 |

檔案減少 `1,692,389` 位元組, 即 `70.03%`; 插件報告實際品質 `69`, 量化誤差 `9.832701580618945`, 解碼後像素 SSIM 為 `0.860355`, PSNR 為 `33.5517 dB`.

以 100% 檢視時, 平滑天空與失焦植物中可見輕微抖動顆粒, 少數低對比紋理有所合併; 主體輪廓, 橙皮, 杯釉, 布料和木紋仍然清晰. 這是單一範例, 並非對任何圖片的壓縮率保證.

### 功能亮點

- PNG 量化壓縮: 使用與 pngquant 相同的 libimagequant 2.17.0 引擎, 把全彩 PNG 轉換為體積更小的調色盤 PNG, 通常能顯著減小檔案大小.
- 原生高效能: 核心透過 NDK 以 C/C++ 原生程式碼執行, 處理速度快, 記憶體佔用可控.
- 全架構覆蓋: 提供 arm64-v8a, armeabi-v7a, x86, x86_64 單架構套件, 以及一個包含全部四種架構的 universal 套件.
- 零介面免打理: 插件不佔用桌面入口, 安裝並啟用即可, 由 AutoJs6 按需探索和呼叫.
- 開源合規: 完整附帶 GPLv3, 上游授權, 對應原始碼取得方式和可重現建置材料.
- 安全加固: JNI 橋接層對輸入尺寸, stride, 回傳值和原生錯誤都做了嚴格驗證, 異常輸入不會拖垮宿主程序.

### 運作原理

AutoJs6 (宿主) 透過插件探索機制找到本插件, 讀取它上報的 PluginInfo (契約版本, 引擎, 支援的架構等). 在每次量化請求前, 宿主都會重新確認插件已安裝, 已啟用且版本相容, 驗證通過後才把原生庫載入宿主程序完成壓縮. 宿主端始終保留 Java 橋接層, 只有通過相容性與信任驗證的載荷才會被載入. 提示: 如果插件已經被載入記憶體後又更新了原生庫, 需要重新啟動 AutoJs6 才能生效.

### 安裝與使用

1. 從 Releases 頁面下載安裝套件. 不確定裝置架構就選 universal 版本; 想要更小體積, 可按裝置架構選擇對應的單架構套件 (arm64-v8a 適用於絕大多數現代手機).
2. 在裝置上安裝該 APK. 系統可能會提示允許安裝未知來源應用程式.
3. 開啟 AutoJs6, 進入插件中心, 找到 Image Quantization 並啟用它.
4. 在腳本中按 AutoJs6 文件提供的方式呼叫 PNG 量化能力即可. 插件沒有獨立介面, 全程由宿主自動排程.
5. 若安裝後升級了插件而 AutoJs6 已在執行, 請重新啟動 AutoJs6 讓新的原生庫生效.

### 常見問題

**這個插件到底能做甚麼?**

它給 AutoJs6 增加 PNG 量化 (有損壓縮) 能力: 把全彩 PNG 轉換為調色盤 PNG, 在肉眼幾乎無損的情況下明顯減小體積, 效果類似命令列工具 pngquant.

**為甚麼裝了卻看不到任何介面?**

這是設計如此. 本插件是純執行階段元件, 不提供獨立介面; 安裝並在插件中心啟用後, 由 AutoJs6 在腳本需要時自動呼叫.

**我應該下載哪個安裝套件?**

拿不準就選 universal (包含全部四種架構). 想讓安裝套件更小, 可以按裝置選單架構套件; 大多數現代手機是 arm64-v8a.

**更新插件後沒有生效怎麼辦?**

如果原生庫在更新前已經被 AutoJs6 載入記憶體, 請重新啟動 AutoJs6 後再試.

**需要甚麼版本的 AutoJs6?**

需要宿主版本代碼不低於 5239 的 AutoJs6. 版本過低時宿主不會載入本插件.

**會申請甚麼權限, 安全嗎?**

插件不含獨立介面, 只提供原生量化能力; 宿主僅在通過相容性和信任驗證後才載入它. 建議只從可信來源 (官方 Releases) 安裝.

### 技術規格

以下資訊面向進階使用者和二次開發者, 一般使用無需理會. 插件透過 ImageQuantPluginInfoService 經 IPluginInfoProvider 上報 PluginInfo, 宿主據此探索並按契約載入:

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

宿主保留 Java 橋接層, 只在相容性與信任驗證通過後, 才把原生載荷載入宿主程序.

**支援的 ABI (裝置架構)**

```text
arm64-v8a
armeabi-v7a
x86
x86_64
```

單架構 APK 只回報一種 ABI; universal APK 回報全部四種 ABI. 當 APK Builder 需要產生多架構應用程式時, 建議安裝 universal 版本.

**執行階段行為**

插件不提供獨立介面. 宿主按需探索插件, 並在每次量化請求前重新檢查安裝, 啟用和版本狀態. 如果已載入的原生載荷被取代, 請重新啟動 AutoJs6.

### 建置與驗證

建置兩種變體, 執行 JVM 測試, 並套用 APK, ELF, JNI, 中繼資料和授權門禁:

```powershell
.\gradlew.bat :app:testDebugUnitTest :app:verifyImageQuantApks
```

可發佈 Release APK 的驗證還要求設定未納入版本控制的 `sign.properties`:

```powershell
.\gradlew.bat :app:verifyImageQuantPublishableApks
```

### Roadmap (發展規劃)

目前 v1.0.1 已經交付穩定的 PNG 量化原生執行階段. 下面連結列出後續可選的增強方向 (腳本 API, 參數控制, 效能與測試等); 勾選狀態代表真實進度, 未勾選項不代表目前版本已支援. 完整清單見:

- [ROADMAP.md](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/ROADMAP.md)

### 發行歷史

#### v1.0.2

###### 2026/09/13

* `修復` 版本日期保持統一的英文格式
* `優化` 發佈下載檔案產生前校驗 APK 版本, 簽署與完整變體集合

#### v1.0.1

###### 2026/09/13

* `優化` 整理功能說明, 安裝步驟及常見問題, 並統一應用程式內的多語言使用指引
* `優化` 建置階段校驗 64 位原生程式庫的 16 KB 頁面大小對齊, 檢查 manifest 契約並輸出 JSON 報告

#### v1.0.0

###### 2026/08/31

* `新增` 加入資源安全的 `OPTIONS_API_VERSION=4`: 可配置的像素數與額外工作記憶體預算預設限制 16000000 像素和 256 MiB, 在 OOM 前傳回帶詳情的類型化異常; 結果報告計入預算的峰值記憶體, 明確取消或宿主停止腳本會中斷活動原生任務
* `新增` 加入色彩正確的 `OPTIONS_API_VERSION=3` 輸入輸出: 常見, 硬件與廣色域 Bitmap 統一正規化為 sRGB; `preserveAlpha` 控制 tRNS 或不透明輸出; FileDescriptor 入口串流寫入 PNG, 無需建構完整編碼位元組陣列
* `新增` 首個版本發佈: 為 AutoJs6 帶來 PNG 量化 (有損壓縮) 能力, 內建 pngquant 同款引擎 libimagequant 2.17.0 與 libpng 1.6.49, 透過契約版本 1 被宿主自動探索
* `新增` 提供 arm64-v8a, armeabi-v7a, x86, x86_64 四種單架構安裝套件, 以及一個包含全部四種架構的 universal 安裝套件; 拿不準裝置架構時, 安裝 universal 版本即可 (每個單架構套件內含對應 ABI 的 libpngquant_bridge.so, universal 套件為每種 ABI 各內建一個以 c++_static 建置的自包含庫)
* `新增` 隨套件附帶完整的多語言說明, GPLv3 與上游授權, 對應原始碼取得方式以及可重現建置材料
* `修復` 加固 JNI 橋接層: 正確處理含 stride 的影像資料, 嚴格驗證原生回傳值與大小, 將 libpng 的 longjmp 限制在純 C 邊界內, 並把底層錯誤轉換為 Java 例外, 避免異常輸入導致當機
* `優化` 新增四 ABI JNI 迴歸覆蓋, 穩定調色盤與像素黃金標準, 確定性的畸形佈局模糊測試, 以及對照 `BUILD-SOURCE.md` 的清理重建執行時 ELF 指紋驗證
* `優化` 新增可直接執行的 PNG 到 PNG AutoJs6 範例, 中英文參數與安裝疑難排解指南, 以及經指紋門禁和四 ABI 驗證的實際效果比較, 範例體積減少 70.03%
* `優化` 新增一整套 JVM 與 APK 自動化門禁, 在打包階段驗證契約中繼資料, ABI 清單, ELF 架構, NDK 來源, JNI 匯出, 靜態相依性與授權資產, 確保每個發行套件都合規可信
* `優化` Release 安裝套件檔案名稱帶上版本號, ABI 變體和 CRC32 校驗碼, 便於分發時快速核對

##### 更多發行歷史可參閱

* [CHANGELOG.md](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/app/src/main/assets/doc/CHANGELOG-zh-Hant-HK.md)

### 授權

橋接層和 libimagequant 發行內容依 GPLv3 或更高版本授權. libpng 保留其上游授權. 靜態連結的 LLVM C++ 執行階段使用附帶 LLVM 例外條款的 Apache License 2.0.

每個 APK 均包含 `assets/licenses/imagequant/GPL-3.0.txt`, `libimagequant-COPYRIGHT`, `libpng-LICENSE`, `android-ndk-r26b-llvm-NOTICE`, `SOURCE-OFFER.md` 和 `BUILD-SOURCE.md`. 完整的對應原生原始碼位於 `app/src/main/cpp/`.

### 資源結構

```text
.readme/lang_*.json
.changelog/lang_*.json
.python/generate_markdown.py
app/src/main/res/values-*/strings.xml
app/src/main/res/raw-*/plugin_instruction.md
app/src/main/assets/doc/CHANGELOG-*.md
```

`strings.xml` 提供插件描述本地化; `plugin_instruction.md` 提供宿主端展示的插件說明. README 與 CHANGELOG 由 `.python/generate_markdown.py` 根據 JSON 來源檔產生, 完整 CHANGELOG 輸出至 `app/src/main/assets/doc/`.

### 相關連結

- [AutoJs6](https://docs.autojs6.com/)
- [libimagequant 2.17.0](https://github.com/ImageOptim/libimagequant/tree/2.17.0)
- [libpng 1.6.49](https://github.com/pnggroup/libpng/tree/v1.6.49)


[16 KB page alignment and build verification](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/docs/16kb.md)
