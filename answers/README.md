# 模範解答（講師用）

学習者には見せない資料です。

## 構成

| 場所 | 中身 |
|---|---|
| [practice-java/](practice-java/) | Ch1〜Ch2 の課題の模範解答。単体で開ける Maven プロジェクト |
| [ch01/README.md](ch01/README.md) | Ch1 の課題とファイルの対応、練習問題の答え |
| [ch02/README.md](ch02/README.md) | Ch2 の課題とファイルの対応、練習問題の答え |
| [ch03/](ch03/README.md) | Ch3 の模範解答の SQL、既存 SQL 読解の答え、練習問題の答え |

`practice-java` には、自動チェック用のテストを置いていません。学習者用の雛形（`learner-template/practice/java/src/test/java`）のテストを、`pom.xml` の設定でそのまま参照しています。テストを2か所に置いて食い違うのを防ぐためです。

## 動作確認

IntelliJ や VS Code で `answers/practice-java` を開くと、普通の Maven プロジェクトとして読み込まれ、`src/test` の代わりに雛形のテストが表示されます。そこからテストを実行できます。

ターミナルで確かめる場合（Maven が入っていれば）：

```bash
cd answers/practice-java
mvn test   # Ch1・Ch2 あわせて42件すべて成功すること
```

Maven を PC に入れずに Docker で確かめる場合（リポジトリの一番上で）：

```bash
docker run --rm -v "$(pwd)":/w -w /w/answers/practice-java maven:3.9-eclipse-temurin-21 mvn -B -q test
```

> Docker で実行すると、`answers/practice-java/target/` が root の権限で作られます。消すときは `docker run --rm -v "$(pwd)":/w alpine rm -rf /w/answers/practice-java/target` を使ってください（`target/` は Git には記録されません）。
