Image Quantization 外掛為 AutoJs6 提供 PNG 量化 (破壞性壓縮): 在肉眼幾乎看不出差別的前提下, 把全彩 PNG 轉換為顏色更少, 檔案更小的調色盤 PNG. 它使用 pngquant 所用的引擎 libimagequant, 沒有獨立介面, 由 AutoJs6 在需要時自動呼叫.

### 開始使用

1. 確認 AutoJs6 外掛中心裡本外掛已啟用.
2. 在指令碼中呼叫 `images.quantizeToFile` 或 `images.quantize` 壓縮 PNG, 範例見下文.

### 在指令碼中使用

把圖片量化後直接寫入檔案, 並查看實際品質與輸出大小:

```js
let result = images.quantizeToFile("./source.png", "./quantized.png", {
    maxColors: 64,
    maxQuality: 90,
});
console.log(result.quality, result.size);
```

需要先查看品質再決定是否儲存時, 使用 `images.quantize`, 它回傳編碼後的位元組:

```js
let result = images.quantize("./source.png", { maxColors: 128 });
if (result.quality >= 70) {
    files.writeBytes("./quantized.png", result.bytes);
}
```

- `maxColors` 設定調色盤顏色數 (2 - 256), `maxQuality` 與 `minQuality` 設定品質區間 (0 - 100); 設定了 `minQuality` 而無法達到時會拋出例外.
- `speed` 取 1 - 10, 數值越小品質越高但耗時越長; `ditheringLevel` 取 0 - 1, 設定混色強度.
- 以 PNG 格式且品質不為 100 呼叫 `images.save`, `images.compress` 等方法時, AutoJs6 也會使用本外掛; `images.compress` 預設即為 PNG 與品質 60.
- MCP Server, Agent 與 `plugins.tools` 可以呼叫本外掛提供的工具 `imagequant_quantize`, 選項與 `images.quantize` 相同.

### 執行需求

- Android 7.0 或更高版本, AutoJs6 6.8.0 或更高版本.
- 外掛沒有介面與啟動器圖示, 不需要額外權限; 讀寫的圖片檔案由 AutoJs6 開啟.

### 常見問題

**更新外掛後仍在使用舊版本的原因**

量化引擎一旦載入就會隨 AutoJs6 程序保留, 更新外掛不會替換正在使用的舊版本. 完全結束並重新啟動 AutoJs6 後, 新版本即可生效.

**量化時拋出例外的原因**

常見原因有: 本外掛在外掛中心被關閉或與 AutoJs6 不相容; 圖片超過 1600 萬像素或所需記憶體超過 256 MiB; 設定了 `minQuality` 而顏色數不足以達到. 後兩種情況可以調整 `maxPixels`, `maxMemoryBytes`, `maxColors` 或 `minQuality`.

全部選項與回傳值見 [AutoJs6 文件 > 影像](https://supermonster003.github.io/AutoJs6-Documentation/#/image) 的 "儲存與壓縮" 一節, 其他資訊見 [專案主頁](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization).
