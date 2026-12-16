# Supernova（個人用フォーク）

これは [tanujnotes/Supernova](https://github.com/tanujnotes/Supernova) の個人用フォークです。本家は Android 向けのランチャーアプリです。

## 本家との違い

日本語化だけを行っています。機能の追加や変更はありません。

- `app/src/main/res/values-ja/strings.xml` に日本語の文字列リソースを追加しました
- `fastlane/metadata/android/ja-JP/` に日本語のストア掲載情報を追加しました
- 翻訳は `dev` ブランチにあります（本家の開発ブランチ基準です）

自分用なので、本家への PR や issue は立てていません。

## 状態

- 専用の署名鍵で署名した APK を共有フォルダと Nextcloud の APK フォルダに配置しています
- 本家の安定版リリースを毎朝確認し、新版が出たら自動でマージ・再翻訳・ビルドして配布する仕組みがあります（基準は v0.3.5 です）

## ライセンス

本家のライセンスに従います。リポジトリ内の `LICENSE` を参照してください。
