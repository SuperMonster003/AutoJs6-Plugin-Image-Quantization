Image Quantization 插件為 AutoJs6 提供 PNG 量化 (有損壓縮): 在肉眼幾乎看不出差別的前提下, 把真彩色 PNG 轉換為顏色更少, 體積更小的調色板 PNG. 它使用 pngquant 所用的引擎 libimagequant, 沒有獨立介面, 由 AutoJs6 在需要時自動調用.

### 開始使用

1. 確認 AutoJs6 插件中心裏本插件已啟用.
2. 在腳本中調用 `images.quantizeToFile` 或 `images.quantize` 壓縮 PNG, 範例見下文.

### 在腳本中使用

把圖片量化後直接寫入檔案, 並查看實際質量與輸出體積:

```js
let result = images.quantizeToFile("./source.png", "./quantized.png", {
    maxColors: 64,
    maxQuality: 90,
});
console.log(result.quality, result.size);
```

需要先查看質量再決定是否儲存時, 使用 `images.quantize`, 它返回編碼後的位元組:

```js
let result = images.quantize("./source.png", { maxColors: 128 });
if (result.quality >= 70) {
    files.writeBytes("./quantized.png", result.bytes);
}
```

- `maxColors` 設定調色板顏色數 (2 - 256), `maxQuality` 與 `minQuality` 設定質量區間 (0 - 100); 設定了 `minQuality` 而無法達到時會拋出異常.
- `speed` 取 1 - 10, 數值越小質量越高但耗時越長; `ditheringLevel` 取 0 - 1, 設定抖動強度.
- 以 PNG 格式且質量不為 100 調用 `images.save`, `images.compress` 等方法時, AutoJs6 也會使用本插件; `images.compress` 默認即為 PNG 與質量 60.
- MCP Server, Agent 與 `plugins.tools` 可以調用本插件提供的工具 `imagequant_quantize`, 選項與 `images.quantize` 相同.

### 運行要求

- Android 7.0 或更高版本, AutoJs6 6.8.0 或更高版本.
- 插件沒有介面與啟動器圖示, 不需要額外權限; 讀寫的圖片檔案由 AutoJs6 開啟.

### 常見問題

**更新插件後仍在使用舊版本的原因**

量化引擎一旦載入就會隨 AutoJs6 進程保留, 更新插件不會替換正在使用的舊版本. 完全退出並重新啟動 AutoJs6 後, 新版本即可生效.

**量化時拋出異常的原因**

常見原因有: 本插件在插件中心被關閉或與 AutoJs6 不兼容; 圖片超過 1600 萬像素或所需記憶體超過 256 MiB; 設定了 `minQuality` 而顏色數不足以達到. 後兩種情況可以調整 `maxPixels`, `maxMemoryBytes`, `maxColors` 或 `minQuality`.

全部選項與返回值見 [AutoJs6 文檔 > 圖像](https://supermonster003.github.io/AutoJs6-Documentation/#/image) 的 "儲存與壓縮" 一節, 其他資訊見 [項目主頁](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization).
