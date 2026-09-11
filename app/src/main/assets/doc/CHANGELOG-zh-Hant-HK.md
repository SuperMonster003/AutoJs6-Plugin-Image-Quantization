******

### 發行歷史

******

# v1.0.1

###### 2026/09/11

* `優化` 建置階段校驗 64 位原生程式庫的 16 KB 頁面大小對齊, 檢查 manifest 契約並輸出 JSON 報告

# v1.0.0

###### 2026/08/31

* `新增` 加入資源安全的 `OPTIONS_API_VERSION=4`: 可配置的像素數與額外工作記憶體預算預設限制 16000000 像素和 256 MiB, 在 OOM 前傳回帶詳情的類型化異常; 結果報告計入預算的峰值記憶體, 明確取消或宿主停止腳本會中斷活動原生任務
* `新增` 加入色彩正確的 `OPTIONS_API_VERSION=3` 輸入輸出: 常見, 硬件與廣色域 Bitmap 統一正規化為 sRGB; `preserveAlpha` 控制 tRNS 或不透明輸出; 新增 FileDescriptor 入口串流寫入 PNG, 無需建構完整編碼位元組陣列
* `新增` 發佈適用於 AutoJs6 的獨立 libimagequant 2.17.0 和 libpng 1.6.49 原生執行階段插件, 支援契約版本 1 探索機制
* `新增` 提供 arm64-v8a, armeabi-v7a, x86, x86_64 和 universal APK. 每個單 ABI APK 包含一個對應 ABI 的 libpngquant_bridge.so, universal APK 包含四個 ABI 載荷且每個 ABI 各有一個使用 c++_static 建置的自包含 libpngquant_bridge.so
* `新增` 封裝本地化中繼資料及完整 GPLv3, 上游授權, 對應原始碼提供說明和可重現建置材料
* `修復` 強化 JNI 橋接層, 支援含 stride 的輸入列, 檢查原生回傳值和大小, 將 libpng longjmp 限制在純 C 邊界並轉換 Java 例外
* `優化` 新增四 ABI JNI 迴歸覆蓋, 穩定調色盤與像素黃金標準, 確定性的畸形佈局模糊測試, 以及對照 `BUILD-SOURCE.md` 的清理重建執行時 ELF 指紋驗證
* `優化` 新增可直接執行的 PNG 到 PNG AutoJs6 範例, 中英文參數與安裝疑難排解指南, 以及經指紋門禁和四 ABI 驗證的實際效果比較, 範例體積減少 70.03%
* `優化` 加入 JVM 和 APK 門禁, 驗證契約中繼資料, ABI 清單, ELF 架構, NDK 來源, JNI 匯出, 靜態相依性和授權資產
* `優化` 產生的 Release APK 檔案名稱包含版本號/ABI 變體和 CRC32 摘要
