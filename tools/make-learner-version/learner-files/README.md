# app：申請管理システム

Ch4 で起動して外から観察し、Ch5〜Ch10 で育てていくアプリです。社員の機能は完成しています。部署・申請種別・ログイン・申請の機能は、これから自分で作ります。

## 起動するまで（初回だけ）

1. Ch3 で作った MySQL のデータベース `shinsei` とユーザー `bootcamp` を使います
2. このフォルダ（`app`）に `application-local.yml` というファイルを作り、次の内容を書きます。`（…）` の部分は、Ch3 で決めた bootcamp ユーザーのパスワードに書き換えます

   ```yaml
   spring:
     datasource:
       password: （bootcamp ユーザーのパスワード）
   ```

   > このファイルは `.gitignore` で記録の対象から外れています。**パスワードを `application.yml` に書いたり、コミットしたりしないでください。**

3. IntelliJ IDEA で、この `app` フォルダを開きます（`practice\java` とは別のウィンドウで開きます）

## 起動する

- IntelliJ：`src/main/java/com/example/shinsei/ShinseiApplication.java` を開き、`main` の左の ▶ → Run
- ターミナル：`mvnw.cmd spring-boot:run`（このフォルダで実行）

起動したら、ブラウザで http://localhost:8080/ を開きます。

- 起動のたびに `schema.sql` と `data.sql` が実行され、データは初期状態に戻ります
- まだ作っていない機能の画面には「この機能はまだ実装されていません（404）」と表示されます。自分で API を作ると、画面が動き出します

## テストを実行する

- IntelliJ：`src/test/java` を右クリック → Run 'All Tests'
- ターミナル：`mvnw.cmd test`

## フォルダの構成

| フォルダ | 役割 |
|---|---|
| `controller` | HTTP の受け口。入力を受け取り、Service を呼び、結果を返す |
| `service` | 業務のルール |
| `repository` | データベースとのやり取り |
| `entity` | テーブルと対応するクラス |
| `dto` | 画面（API）とやり取りする形 |
| `exception` | エラーの種類と、エラーをまとめて処理するクラス |
| `config` | 設定 |
| `src/main/resources/static` | 画面（完成済み。読まなくてよい） |
