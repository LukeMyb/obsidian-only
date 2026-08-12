# Example Mod

## Setup

For setup instructions, please see the [Fabric Documentation page](https://docs.fabricmc.net/develop/getting-started/creating-a-project#setting-up) related to the IDE that you are using.

## License

This template is available under the CC0 license. Feel free to learn from it and incorporate it in your own projects.


## Minecraft 1.16.1 Fabric MOD開発環境 構築手順

【前提条件】
・JDK 21がインストールされていること
・IntelliJ IDEAがインストールされていること

【手順】

テンプレートの取得
GitHubの公式リポジトリから 1.16.1 ブランチのZIPを直接ダウンロードし、解凍します。

gradle.properties の修正
解凍したフォルダ内の gradle.properties を開き、以下の3行を1.16.1向けに書き換えます（他の行はそのまま残します）。

yarn_mappings=1.16.1+build.21
fabric_api_version=0.18.0+build.387-1.16.1

IDEでのJava設定（重要）
IntelliJ IDEAでプロジェクトを開き、以下の2箇所のJava設定を意図的に分けます。

・Gradle JVM（ビルドツール用）
ファイル → 設定 → ビルド、実行、デプロイ → ビルドツール → Gradle
Java 21を指定

・プロジェクト SDK（マイクラ用）
ファイル → プロジェクト構造 → プロジェクト
Java 8 (1.8) を指定

同期と起動
(1) Gradleの再同期（Reload All Gradle Projects）を実行します。
(2) 同期完了後、Gradleタブから Tasks → fabric → runClient を実行して起動確認を行います。

## テンプレートから独自のMODへ書き換える手順

【前提】
独自の「MOD名（例：Obsidian Only）」と「MOD ID（例：obsidian_only、英小文字とアンダーバーのみ）」を決めておく。

【手順】

基本設定（fabric.mod.json）の修正
場所：src/main/resources/fabric.mod.json
以下の箇所を書き換える。
・"id": "独自のMOD_ID"
・"name": "独自のMOD名"
・"entrypoints" 内の "main": [ "新しいパッケージ名.新しいクラス名" ]
・"mixins": [ "独自のMOD_ID.mixins.json" ]

Mixin設定ファイルのリネームと修正
場所：src/main/resources/
(1) 「modid.mixins.json」のファイル名を「独自のMOD_ID.mixins.json」に変更する。
(2) ファイルを開き、"package": "新しいパッケージ名.mixin" に書き換える。

Javaのパッケージとファイルのリネーム
場所：src/main/java/
(1) 既存のパッケージ（com.example等）をリファクタリング機能で新しい名前（com.example.独自のMOD_ID 等）に変更する。
(2) その中にあるメインクラスのJavaファイルを、新しいクラス名（例：ObsidianOnly.java）に変更する。
(3) Mixin用のクラス（ExampleMixin.java等）がある場合、新しいパッケージの中に「mixin」という名前のパッケージを作り、そこへ移動させる。

メインクラスのコード修正
場所：リネームしたメインクラスのJavaファイル
(1) クラス名の定義をファイル名と完全に一致させる（例：public class 新しいクラス名 implements ModInitializer）。
(2) MOD_ID の文字列を "独自のMOD_ID" に書き換える。

再ビルドによるキャッシュの消去と起動確認
(1) 古いファイル名のキャッシュによるエラーを防ぐため、IDEのメニューから「ビルド」→「プロジェクトの再ビルド」を実行する。
(2) 完了後、runClient を実行してエラーなく起動することを確認する。