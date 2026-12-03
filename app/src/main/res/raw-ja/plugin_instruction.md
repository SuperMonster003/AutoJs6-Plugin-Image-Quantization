Image Quantization プラグインは AutoJs6 に PNG 量子化 (非可逆圧縮) を追加します. 見た目をほぼ変えずに, フルカラーの PNG を色数が少なくファイルサイズの小さいパレット PNG に変換します. pngquant と同じエンジン libimagequant を使用し, 独立した画面はなく, AutoJs6 が必要に応じて自動で呼び出します.

### はじめに

1. AutoJs6 のプラグインセンターで本プラグインが有効になっていることを確認します.
2. スクリプトで `images.quantizeToFile` または `images.quantize` を呼び出して PNG を圧縮します. 例は以下を参照してください.

### スクリプトでの使い方

画像を量子化してそのままファイルに書き込み, 実際の品質と出力サイズを確認します:

```js
let result = images.quantizeToFile("./source.png", "./quantized.png", {
    maxColors: 64,
    maxQuality: 90,
});
console.log(result.quality, result.size);
```

品質を確認してから保存するかどうかを決めるには, エンコード済みのバイト列を返す `images.quantize` を使います:

```js
let result = images.quantize("./source.png", { maxColors: 128 });
if (result.quality >= 70) {
    files.writeBytes("./quantized.png", result.bytes);
}
```

- `maxColors` はパレットの色数 (2 - 256), `maxQuality` と `minQuality` は品質の範囲 (0 - 100) を設定します. 達成できない `minQuality` を設定すると例外が発生します.
- `speed` は 1 - 10 で, 小さいほど品質が高くなりますが時間がかかります. `ditheringLevel` は 0 - 1 でディザリングの強さを設定します.
- PNG 形式で品質が 100 以外の `images.save`, `images.compress` などを呼び出したときも, AutoJs6 は本プラグインを使用します. `images.compress` の既定値は PNG, 品質 60 です.
- MCP Server, Agent, `plugins.tools` から本プラグインのツール `imagequant_quantize` を呼び出せます. オプションは `images.quantize` と同じです.

### 動作要件

- Android 7.0 以降, AutoJs6 6.8.0 以降.
- プラグインには画面もランチャーアイコンもなく, 追加の権限は不要です. 読み書きする画像ファイルは AutoJs6 が開きます.

### よくある質問

**プラグインを更新しても古いバージョンが使われる理由**

量子化エンジンは一度読み込まれると AutoJs6 のプロセスに残るため, プラグインを更新しても使用中のバージョンは置き換わりません. AutoJs6 を完全に終了して再起動すると, 新しいバージョンが有効になります.

**量子化で例外が発生する理由**

主な原因は次のとおりです: 本プラグインがプラグインセンターでオフになっているか AutoJs6 と互換性がない. 画像が 1600 万ピクセルを超えるか, 必要なメモリーが 256 MiB を超える. 色数では達成できない `minQuality` を設定している. 後の 2 つは `maxPixels`, `maxMemoryBytes`, `maxColors`, `minQuality` を調整してください.

すべてのオプションと戻り値は [AutoJs6 ドキュメント > 画像](https://supermonster003.github.io/AutoJs6-Documentation/#/image) の "保存と圧縮" の節を, その他の情報は [プロジェクトホームページ](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization) を参照してください.
