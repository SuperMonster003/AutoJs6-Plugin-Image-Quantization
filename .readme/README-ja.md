<!--suppress HtmlDeprecatedAttribute, HttpUrlsUsage -->

<div align="center">
  <p>
    <picture>
      <img src="https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/app/src/main/res/mipmap/ic_launcher.png?raw=true" alt="autojs6-plugin-image-quantization-ic-launcher" border="0" width="128" />
    </picture>
  </p>

  <h1>AutoJs6 Image Quantization</h1>

  <p>libimagequant 2.17.0 (pngquant のエンジン) で PNG を圧縮する AutoJs6 向けネイティブランタイムプラグイン</p>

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

### 言語 (Languages)

現在の README.md は次の言語に対応しています:

- [简体中文 [zh-Hans]](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/.readme/README-zh-Hans.md)
- [繁體中文 (香港) [zh-Hant-HK]](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/.readme/README-zh-Hant-HK.md)
- [繁體中文 (台灣) [zh-Hant-TW]](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/.readme/README-zh-Hant-TW.md)
- [English [en]](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/.readme/README-en.md)
- [Français [fr]](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/.readme/README-fr.md)
- [Español [es]](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/.readme/README-es.md)
- 日本語 [ja] # 現在
- [한국어 [ko]](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/.readme/README-ko.md)
- [Русский [ru]](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/.readme/README-ru.md)
- [العربية [ar]](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/.readme/README-ar.md)

### これは何か

Image Quantization は AutoJs6 向けのネイティブランタイムプラグインです. pngquant の背後にある量子化エンジン libimagequant 2.17.0 と libpng 1.6.49 を AutoJs6 に同梱し, スクリプトから PNG 画像を量子化 (非可逆圧縮) できるようにします: 見た目はほぼ無劣化のまま, 色数とファイルサイズを大幅に削減します. プラグイン自体に画面はありません. インストールしてプラグインセンターで有効化すると, 必要に応じて AutoJs6 が自動的に呼び出します.

### 実行可能な例と完全ガイド

`input.png` をサンプルと同じディレクトリに置くと `output.quantized.png` を生成できます. スクリプトは処理前後のサイズ, 実品質, 量子化誤差, 追加作業メモリのピークを表示します. 完全ガイドでは ABI 選択, 全オプション, 結果フィールド, エラーコードを説明します.

- [そのまま実行できる AutoJs6 スクリプト](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/examples/png-quantization.js)
- [PNG 量子化完全ガイド (英語)](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/docs/PNG_QUANTIZATION_GUIDE.en.md)

### 出力比較

この 1536x1024 サンプルはプラグインの実際の x86_64 JNI 経路で 256 色, speed 4, ベストエフォート品質範囲, ディザリング 1.0 を使用して処理しました. x86_64 は表示ファイルをバイト単位で固定し, 4 ABI ゲートはインデックス構造, 圧縮率, デコード後 RGB 誤差も検証します.

| 元の truecolor PNG | プラグイン量子化 PNG |
| --- | --- |
| <img src="https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/docs/assets/market-source.png?raw=true" alt="元の truecolor PNG" width="480" /> | <img src="https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/docs/assets/market-quantized.png?raw=true" alt="プラグイン量子化 PNG" width="480" /> |
| 2,416,557 バイト, truecolor | 724,168 バイト, 256 色パレット |

`1,692,389` バイト, `70.03%` 削減しました. プラグインの実品質は `69`, 量子化誤差は `9.832701580618945`, デコード後ピクセルの SSIM は `0.860355`, PSNR は `33.5517 dB` です.

100% 表示では滑らかな空とぼけた植物に軽いディザ粒子が見え, 一部の低コントラストテクスチャが統合されます. 輪郭, オレンジの皮, 陶器の釉薬, リネン, 木目は明瞭です. これは実際の 1 サンプルであり, すべての画像に同じ比率を保証するものではありません.

### 主な特長

- PNG 量子化: pngquant と同じ libimagequant 2.17.0 エンジンで, フルカラー PNG をより小さいパレット PNG に変換し, 多くの場合ファイルサイズを大きく削減します.
- ネイティブ性能: 中核は NDK 経由の C/C++ ネイティブコードとして動作するため高速で, メモリ使用量も抑えられます.
- 全アーキテクチャ対応: arm64-v8a, armeabi-v7a, x86, x86_64 の単一 ABI ビルドに加え, 4 種類すべてを含む universal ビルドを提供します.
- 画面なし, 手間なし: ランチャーアイコンを追加しません. インストールして有効化するだけで, AutoJs6 が必要時に検出して呼び出します.
- オープンで準拠: GPLv3, 上流ライセンス, 対応ソース提供, 再現可能なビルド資料を同梱します.
- 堅牢化: JNI ブリッジは入力サイズ, stride, 戻り値, ネイティブエラーを厳密に検証するため, 不正な入力でホストプロセスが落ちることはありません.

### 仕組み

AutoJs6 (ホスト) は検出機構でこのプラグインを見つけ, 公開された PluginInfo (契約バージョン, エンジン, 対応アーキテクチャなど) を読み取ります. 量子化要求ごとに, ホストはプラグインがインストール済み, 有効, かつバージョン互換であることを再確認し, 検査に合格して初めてネイティブライブラリをホストプロセスに読み込み圧縮を実行します. ホストは常に Java ブリッジを保持し, 互換性と信頼性の検査に合格したペイロードだけを読み込みます. 注意: ネイティブライブラリが既にメモリへ読み込まれた後で更新した場合は, 反映のため AutoJs6 を再起動してください.

### インストールと使い方

1. Releases ページから APK をダウンロードします. デバイスのアーキテクチャが分からない場合は universal ビルドを, ダウンロードを小さくしたい場合はデバイス向けの単一 ABI ビルドを選びます (arm64-v8a は現代のスマートフォンの大多数に適合します).
2. APK をデバイスにインストールします. 提供元不明のアプリのインストール許可を求められる場合があります.
3. AutoJs6 を開き, プラグインセンターで Image Quantization を見つけて有効化します.
4. AutoJs6 のドキュメントに記載された方法で, スクリプトから PNG 量子化を呼び出します. プラグインに独立した画面はなく, ホストがすべてを制御します.
5. AutoJs6 の実行中にプラグインを更新した場合は, 新しいネイティブライブラリを反映するため AutoJs6 を再起動してください.

### よくある質問

**このプラグインは実際に何をしますか?**

AutoJs6 に PNG 量子化 (非可逆圧縮) を追加します: フルカラー PNG をパレット PNG に変換し, 見た目はほぼ無劣化のままサイズを大きく削減します. コマンドラインツール pngquant に相当します.

**インストールしても画面が出ないのはなぜですか?**

仕様です. これは画面を持たない純粋なランタイム部品で, インストールしてプラグインセンターで有効化すると, スクリプトが必要とするときに AutoJs6 が自動的に呼び出します.

**どの APK をダウンロードすべきですか?**

迷ったら universal を選びます (4 種類すべてを含みます). ダウンロードを小さくしたい場合はデバイス向けの単一 ABI ビルドを選びます. 現代のスマートフォンの多くは arm64-v8a です.

**更新が反映されない場合はどうしますか?**

更新前に AutoJs6 が既にネイティブライブラリをメモリへ読み込んでいた場合は, AutoJs6 を再起動してから試してください.

**どのバージョンの AutoJs6 が必要ですか?**

ホストのバージョンコードが 5239 以上の AutoJs6 が必要です. それより古い場合, ホストはこのプラグインを読み込みません.

**どの権限を要求しますか, 安全ですか?**

プラグインは独立した画面を持たず, ネイティブ量子化機能のみを提供します. ホストは互換性と信頼性の検査に合格した後にだけ読み込みます. 信頼できる提供元 (公式 Releases) からのみインストールしてください.

### 技術仕様

以下は上級ユーザーおよび組み込み開発者向けで, 通常の利用では不要です. プラグインは ImageQuantPluginInfoService から IPluginInfoProvider を通じて PluginInfo を公開し, ホストはこの契約に従って検出し読み込みます:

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

ホストは Java ブリッジを保持し, 互換性と信頼性の検査に合格した場合だけネイティブペイロードをホストプロセスへ読み込みます.

**対応 ABI (デバイスアーキテクチャ)**

```text
arm64-v8a
armeabi-v7a
x86
x86_64
```

単一 ABI APK は 1 つの ABI を報告し, universal APK は 4 つすべてを報告します. APK Builder で複数アーキテクチャを生成する必要がある場合は universal ビルドをインストールします.

**実行時動作**

プラグインに単独のインターフェースはありません. 通常のホストは必要時に検出し, 各要求でインストール, 有効化, バージョンを再確認します. 読み込み済みのネイティブペイロードを交換した後は AutoJs6 を再起動してください.

### ビルドと検証

両方のバリアントをビルドし, JVM テストと APK, ELF, JNI, メタデータ, ライセンスの検査を実行します:

```powershell
.\gradlew.bat :app:testDebugUnitTest :app:verifyImageQuantApks
```

公開可能な Release APK の検証には Git 管理外の `sign.properties` ファイルも必要です:

```powershell
.\gradlew.bat :app:verifyImageQuantPublishableApks
```

### ロードマップ

v1.0.1 は既に安定した PNG 量子化ネイティブランタイムを提供します. 以下のリンクは今後の任意の方向性 (スクリプト API, 調整可能なパラメータ, 性能, テストなど) を示します. チェック状態は実際の進捗を表し, 未チェック項目が現在のリリースに含まれることを意味しません. 全一覧を参照:

- [ROADMAP.md](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/ROADMAP.md)

### リリース履歴

#### v1.0.2

###### 2026/09/13

* `修正` バージョン日付は英語の統一形式で表示されます
* `改善` ダウンロード用ファイルの作成前に, リリース APK のバージョン, 署名, バリアントの完全性を検証

#### v1.0.1

###### 2026/09/13

* `改善` 主な機能, インストール手順, よくある質問を整理し, アプリ内の多言語の使用ガイドを統一
* `改善` 64 ビットのネイティブライブラリの 16 KB ページアラインメントをビルド時に検証, manifest 契約の検査と JSON レポートに対応

#### v1.0.0

###### 2026/08/31

* `機能` リソース安全な `OPTIONS_API_VERSION=4` を追加: 既定の 16000000 ピクセルと 256 MiB 追加作業メモリ予算を設定可能にし, OOM 前に詳細付きの型付き例外を返します; 結果は計上済みピークメモリを報告し, 明示的なキャンセルまたはホストのスクリプト停止で実行中のネイティブ処理を中断します
* `機能` 色を正しく扱う `OPTIONS_API_VERSION=3` の入出力を追加: 一般的な Bitmap, ハードウェア Bitmap, 広色域 Bitmap を sRGB に正規化し, `preserveAlpha` が tRNS または不透明出力を制御し, 新しい FileDescriptor エントリが完全なエンコード済みバイト配列を構築せず PNG をストリーム書き込みします
* `機能` 初回リリース: AutoJs6 に PNG 量子化 (非可逆圧縮) をもたらします. pngquant と同じエンジン libimagequant 2.17.0 を libpng 1.6.49 とともに同梱し, 契約バージョン 1 によりホストが自動検出します
* `機能` arm64-v8a, armeabi-v7a, x86, x86_64 の単一 ABI ビルドと, 4 種類すべてを含む universal ビルドを提供します. デバイスが分からない場合は universal ビルドを入れれば大丈夫です (各単一 ABI ビルドには対応する libpngquant_bridge.so を同梱し, universal ビルドは ABI ごとに c++_static でビルドした自己完結ライブラリを 1 つずつ含みます)
* `機能` 対応するすべての言語のローカライズ済みドキュメントに加え, GPLv3 と上流ライセンス, 対応ソース提供, 再現可能なビルド資料を同梱します
* `修正` JNI ブリッジを堅牢化: stride 対応の画像行を正しく処理し, ネイティブの戻り値とサイズを厳密に検査し, libpng の longjmp を純 C 境界に限定し, 低レベルエラーを Java 例外に変換して, 不正な入力でクラッシュしないようにしました
* `改善` 4 ABI の JNI 回帰カバレッジ, 安定したパレットとピクセルのゴールデン, 不正レイアウトの決定的ファズテスト, `BUILD-SOURCE.md` と照合するクリーン再ビルド時のランタイム ELF フィンガープリント検証を追加しました
* `改善` そのまま実行できる PNG から PNG への AutoJs6 サンプル, 日英のパラメータとインストール及びトラブルシューティングガイド, 4 ABI で検証した 70.03% 削減の実出力比較とフィンガープリントゲートを追加しました
* `改善` パッケージ時に契約メタデータ, ABI 一覧, ELF アーキテクチャ, NDK 由来, JNI エクスポート, 静的依存関係, ライセンス資産を検証する JVM と APK の一連のゲートを追加し, すべてのリリースを準拠かつ信頼できる状態に保ちます
* `改善` Release APK のファイル名にバージョン, ABI バリアント, CRC32 ダイジェストを付与し, 配布時に素早く照合できるようにしました

##### その他のリリース履歴

* [CHANGELOG.md](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/app/src/main/assets/doc/CHANGELOG-ja.md)

### ライセンス

ブリッジと libimagequant 配布物は GPLv3 以降で提供されます. libpng は上流ライセンスを維持します. 静的リンクされた LLVM C++ ランタイムには LLVM 例外付き Apache License 2.0 が適用されます.

各 APK の `assets/licenses/imagequant/` には `GPL-3.0.txt`, `libimagequant-COPYRIGHT`, `libpng-LICENSE`, `android-ndk-r26b-llvm-NOTICE`, `SOURCE-OFFER.md`, `BUILD-SOURCE.md` が含まれます. 完全な対応ネイティブソースは `app/src/main/cpp/` にあります.

### リソース構成

```text
.readme/lang_*.json
.changelog/lang_*.json
.python/generate_markdown.py
app/src/main/res/values-*/strings.xml
app/src/main/res/raw-*/plugin_instruction.md
app/src/main/assets/doc/CHANGELOG-*.md
```

`strings.xml` にはローカライズされたプラグイン説明が含まれます; `plugin_instruction.md` にはホスト側で表示される使用説明が含まれます. README と CHANGELOG は `.python/generate_markdown.py` により JSON ソースから生成され, 完全な CHANGELOG は `app/src/main/assets/doc/` に出力されます.

### リンク

- [AutoJs6](https://docs.autojs6.com/)
- [libimagequant 2.17.0](https://github.com/ImageOptim/libimagequant/tree/2.17.0)
- [libpng 1.6.49](https://github.com/pnggroup/libpng/tree/v1.6.49)


[16 KB page alignment and build verification](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/docs/16kb.md)
