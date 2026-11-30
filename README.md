# STB向けAndroid開発 1か月練習セット

4つのアプリ（それぞれ1週間分）が、入っています。

| ディレクトリ | 内容 |
|---|---|
| `01-focus-pad` | フォーカスとキーイベント、ConstraintLayout、view binding |
| `02-program-cards` | カスタムビュー、RecyclerView、Intent |
| `03-async-practice` | RxJava、RxRelay、coroutines |
| `04-mvp-mvi` | MVP、MVI |

各ディレクトリの中身:

- `1_completed-app/` 完成したアプリ（Android Studioのプロジェクト。ソースは、最後の答え合わせまで見ない）
- `2_knowledge.md` 必要な知識とコードスニペット
- `3_questions.md` 理解度確認質問集（答えは、末尾にある）
- `4_rulebook.md` ルールブック

## 完成アプリの動かし方

1. Android Studio で、`1_completed-app` フォルダを開く（`app` フォルダではなく、その1つ上）。
2. 初回は、ライブラリのダウンロードのため、同期（Sync）に時間がかかる。インターネットへの接続が必要。
3. エミュレータ（スマホ型でもAndroid TV型でもよい）を用意して、実行する。リモコン操作は、パソコンの矢印キーとEnterキーで代用できる。
4. 動かすだけで、ファイルは開かない（ソースを見ないため）。

## 注意（動作確認について）

- 作成した環境には、Android SDKとGradleがなく、ビルドと実行ができていません。コードは、文法とXMLの書式を確認しただけです。ビルドエラーが出たら、エラーメッセージを知らせてください。
- 使っているバージョン: Android Gradle Plugin 8.5.2、Kotlin 1.9.24、Gradle 8.7、JDK 17、compileSdk 34。Android Studioが古すぎる、または新しすぎるときは、同期時の更新の案内に従う。
- Gradleのラッパー（`gradlew`）は含まれていません。Android Studioが `gradle-wrapper.properties` から、Gradle 8.7を取得して使う想定です。うまく同期できないときは、Android Studio の設定で、Gradleの配布を選び直す。
