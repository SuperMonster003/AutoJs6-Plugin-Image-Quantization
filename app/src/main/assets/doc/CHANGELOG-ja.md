******

### リリース履歴

******

# v1.0.0

###### 2026/08/31

* `機能` リソース安全な `OPTIONS_API_VERSION=4` を追加: 既定の 16000000 ピクセルと 256 MiB 追加作業メモリ予算を設定可能にし, OOM 前に詳細付きの型付き例外を返します; 結果は計上済みピークメモリを報告し, 明示的なキャンセルまたはホストのスクリプト停止で実行中のネイティブ処理を中断します
* `機能` 色を正しく扱う `OPTIONS_API_VERSION=3` の入出力を追加: 一般的な Bitmap, ハードウェア Bitmap, 広色域 Bitmap を sRGB に正規化し, `preserveAlpha` が tRNS または不透明出力を制御し, 新しい FileDescriptor エントリが完全なエンコード済みバイト配列を構築せず PNG をストリーム書き込みします
* `機能` AutoJs6 向けの独立した libimagequant 2.17.0 と libpng 1.6.49 ネイティブランタイムプラグインを契約バージョン 1 の検出機能とともに公開
* `機能` arm64-v8a, armeabi-v7a, x86, x86_64 用の単一 ABI APK と, ABI ごとに c++_static でビルドした自己完結 libpngquant_bridge.so を 1 つずつ含む universal APK を追加
* `機能` ローカライズしたメタデータと完全な GPLv3, 上流ライセンス, 対応ソース提供, 再現可能ビルド資料を同梱
* `修正` stride 対応入力行, 戻り値とサイズの検査, libpng longjmp の純 C 境界, Java 例外変換によって JNI ブリッジを強化
* `改善` 契約メタデータ, ABI, ELF アーキテクチャ, NDK 由来, JNI エクスポート, 静的依存関係, ライセンス資産の JVM と APK 検査を追加
* `改善` Release APK のファイル名にバージョン, ABI バリアント, CRC32 ダイジェストを追加
