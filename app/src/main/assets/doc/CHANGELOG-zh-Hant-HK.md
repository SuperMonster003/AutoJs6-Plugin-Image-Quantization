## 版本記錄

# v1.0.0

###### 2026/07/23

* `功能` 發佈適用於 AutoJs6 的獨立 libimagequant 2.17.0 和 libpng 1.6.49 原生執行階段外掛, 支援契約版本 1 探索機制
* `功能` 提供 arm64-v8a, armeabi-v7a, x86, x86_64 和 universal APK, 每個 APK 只包含使用 c++_static 建置的自包含 libpngquant_bridge.so
* `功能` 封裝本地化中繼資料及完整 GPLv3, 上游授權, 對應原始碼提供說明和可重現建置材料
* `修復` 強化 JNI 橋接層, 支援含 stride 的輸入列, 檢查原生回傳值和大小, 將 libpng longjmp 限制在純 C 邊界並轉換 Java 例外
* `改進` 加入 JVM 和 APK 門禁, 驗證契約中繼資料, ABI 清單, ELF 架構, NDK 來源, JNI 匯出, 靜態相依性和授權資產
