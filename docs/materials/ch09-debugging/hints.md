# Ch9 障害ごとのヒント

**30分調べても手がかりがないときに、1段だけ開いてください。** 開いた段は、報告の「かかった時間」に書きます。ヒント3は、ほぼ答えです。

---

## 01 社員の登録で「システムエラー」になる

<details><summary>ヒント1</summary>

500 です。ログに ERROR とスタックトレースが出ています。1行目の例外の種類とメッセージを読んでください。

</details>

<details><summary>ヒント2</summary>

`NullPointerException` のメッセージの `because "…" is null` に、null だった変数の名前が出ています。スタックトレースの `at com.example.shinsei…` の一番上の行を開き、その変数に、どこで何が入ったかをさかのぼってください。

</details>

<details><summary>ヒント3</summary>

`EmployeeService.create` で、部署を探した結果が見つからなかったときの扱いを、正しく動いているほかのメソッド（たとえば `findById`）と見比べてください。見つからなかったときは、例外を投げて 404 にするのが、このアプリの決まりです。`.\mvnw.cmd test` で失敗するテストも、手がかりになります。

</details>

## 02 部署名が空の部署を登録できてしまう

<details><summary>ヒント1</summary>

部署名の入力チェックは、どこに書いてあるでしょうか（Ch5 の 05）。そこは正しいですか？ 正しいのに働いていないなら、何が足りないのでしょうか。

</details>

<details><summary>ヒント2</summary>

`.\mvnw.cmd test` を実行してみてください。失敗するテストの名前が、どの Controller のどのメソッドかを教えてくれます。

</details>

<details><summary>ヒント3</summary>

Form のアノテーションは、Controller の引数に、ある1つのアノテーションが付いているときだけ働きます。`DepartmentController` の `create` と `update` の引数を見比べてください。

</details>

## 03 申請種別の画面が使えない

<details><summary>ヒント1</summary>

`GET /api/request-types` のレスポンスの本文を見てください。404 には2種類あります（[02 の 4](02-api-errors.md#4-404-のときurl-の見比べ)）。どちらですか？

</details>

<details><summary>ヒント2</summary>

`{"status":404,"error":"Not Found"}` は、その URL を受け持つ Controller のメソッドがない、という意味です。申請種別の Controller が受け持っている URL を確かめてください。

</details>

<details><summary>ヒント3</summary>

`RequestTypeController` の `@RequestMapping` の URL を、画面が送っている URL（開発者ツールの Request URL）と、1文字ずつ見比べてください。

</details>

## 04 部署の更新ができない

<details><summary>ヒント1</summary>

正しく送っているのに `〇〇を入力してください` と出るなら、Controller が受け取った Form の中身を確かめます（[02 の 3](02-api-errors.md#正しく送っているのに入力チェックに違反するとき)）。

</details>

<details><summary>ヒント2</summary>

`GlobalExceptionHandler.handleValidation` にブレークポイントを置き、`e` の中の Form の値を見てください。送ったはずの値が入っていますか？ 登録（正しく動く）と更新（動かない）で、Controller のメソッドの引数の書き方に違いはありませんか？

</details>

<details><summary>ヒント3</summary>

JSON の本文を Form に変換して受け取るには、引数に `@RequestBody` が必要です（Ch5 の 02）。`update` の引数を見てください。

</details>

## 05 アプリが起動しない（その1）

<details><summary>ヒント1</summary>

ログの `Caused by:` を一番下までたどってください（[03 の 2](03-startup-errors.md#2-起動のエラーの種類)）。

</details>

<details><summary>ヒント2</summary>

`Schema validation: missing column [...] in table [...]` は、Entity とテーブルが合っていないという意味です。どのテーブルの、どの列ですか？ その列の名前は、どこから来ていますか？

</details>

<details><summary>ヒント3</summary>

Entity のフィールド名は、自動で列の名前に変換されます（`extensionNo` → `extension_no`）。`Department` のフィールド名と、schema.sql の `departments` の列を見比べてください。

</details>

## 06 アプリが起動しない（その2）

<details><summary>ヒント1</summary>

ログの一番下の `Caused by:` を読んでください。DB に関係するエラーですか？

</details>

<details><summary>ヒント2</summary>

`Access denied for user '…'@'localhost'` の、`'…'` の部分のユーザー名を見てください。報告では、Workbench から `bootcamp` でつながるそうです。

</details>

<details><summary>ヒント3</summary>

DB のユーザー名は、application.yml の `spring.datasource.username` に書いてあります（Ch5 の 03）。

</details>

## 07 アプリが起動しない（その3）

<details><summary>ヒント1</summary>

`APPLICATION FAILED TO START` の `Description` を読んでください。

</details>

<details><summary>ヒント2</summary>

`required a bean of type '…RequestTypeService' that could not be found` は、Spring が `RequestTypeService` の Bean を作っていない、という意味です。Spring は、どんなクラスを Bean にするのでしたか（Ch5 の 03）？

</details>

<details><summary>ヒント3</summary>

`RequestTypeService` のクラスに付いているアノテーションを、`DepartmentService` と見比べてください。テストが成功するのは、Service のテストは `@InjectMocks` で自分で作り、Controller のテストは Service を `@MockitoBean` にしていて、どちらも Spring に Service の Bean を作らせていないからです。

</details>

## 08 起動し直しても、データが初期状態に戻らない

<details><summary>ヒント1</summary>

「起動のたびにデータを初期状態に戻す」のは、どの仕組みでしたか？ Ch4 の 02・Ch5 の 03 を読み直してください。

</details>

<details><summary>ヒント2</summary>

application.yml の `spring.sql.init.mode` の設定が、正しく効いているかを考えます。YAML は、インデントで階層が決まります（[04 の 3](04-silent-bugs.md#3-設定が効いていないとき動いている環境と比べる)）。

</details>

<details><summary>ヒント3</summary>

application.yml の `sql:` の下を、1行ずつ、インデントの深さを数えながら読んでください。`mode: always` は、どの項目の下にありますか？ 正しくは `init:` の下です。

</details>

## 09 アプリが起動しない（その4）

<details><summary>ヒント1</summary>

`Error creating bean with name 'authController'` は、根本の原因ではありません（[03 の「Bean を作れなかった」の連鎖](03-startup-errors.md#bean-を作れなかったの連鎖)）。

</details>

<details><summary>ヒント2</summary>

一番下の `Caused by:` の `No property '…' found for type 'Employee'` は、Repository のメソッド名の問題です。`Did you mean` の後ろも読んでください。

</details>

<details><summary>ヒント3</summary>

`EmployeeRepository` の名前検索のメソッド名のつづりを見てください。直すときは、そのメソッドを呼んでいる場所（Service）も直す必要があります。

</details>

## 10 部署名だけを変えると、更新できない

<details><summary>ヒント1</summary>

409 です。レスポンスの `message` でコードを検索し（`Ctrl + Shift + F`）、どの `throw` が投げたかを探してください（[02 の 6](02-api-errors.md#6-409-のとき業務のルールの確認)）。テストも実行してみてください。

</details>

<details><summary>ヒント2</summary>

`DepartmentService.update` の `if` の条件にブレークポイントを置き、`Alt + F8`（式の評価）で、条件を部分に分けて1つずつ評価してください。思ったとおりの値になっていない部分はどれですか？

</details>

<details><summary>ヒント3</summary>

Ch1 の「文字列の比較」を思い出してください。JSON から受け取った文字列と、DB から取り出した文字列は、中身が同じでも別のオブジェクトです。

直したら、テストを実行してください。`DepartmentServiceTest` の `update_` で始まるテストが、`update` の中で **どの Repository のメソッドが呼ばれることを期待しているか** を読むと、この処理の本来の書き方が分かります（Ch6 の 03 の「自分以外の部署と」）。

</details>

## 11 部署の更新が保存されない

<details><summary>ヒント1</summary>

[04 の 2](04-silent-bugs.md#2-処理の流れを分けてどこで食い違うかを探す) の表の5つの段階を、順に確かめてください。どこで食い違いましたか？

</details>

<details><summary>ヒント2</summary>

SQL のログに、`update departments …` が出ていますか？ 出ていないなら、Entity の値は変わったのに、UPDATE が実行されていないということです。UPDATE が自動で実行されるのは、どんな条件のときでしたか（Ch6 の 03）？

</details>

<details><summary>ヒント3</summary>

`DepartmentService.update` に付いているアノテーションを、`create`・`delete` と見比べてください。クラスに付いている `@Transactional(readOnly = true)` の意味も思い出してください（Ch5 の 06）。

</details>

## 12 社員の登録ができない

<details><summary>ヒント1</summary>

`リクエストの形式が正しくありません` で `fieldErrors` が空なら、JSON を Java に変換できていません。ログの DEBUG の行を探してください（[02 の 3](02-api-errors.md#json-を変換できないとき)）。

</details>

<details><summary>ヒント2</summary>

ログに `Cannot deserialize value of type 'java.time.LocalDate' from String "…"` と出ています。どの項目の、どんな文字列が、変換できなかったのでしょうか。その項目を持つ Form を開いてください。

</details>

<details><summary>ヒント3</summary>

`EmployeeForm` の入社日の項目に、日付の形式を指定するアノテーションが付いています。画面と仕様（03-api の「日付は `"2026-12-28"`」）が送る形と、合っていますか？

</details>

## 13 管理者が部署の画面を使えない

<details><summary>ヒント1</summary>

ADMIN・MANAGER・EMPLOYEE の3人で、部署の一覧（GET）と登録（POST）を試し、表にしてください（[02 の 5](02-api-errors.md#5-403-のとき誰が何をしたか)）。

</details>

<details><summary>ヒント2</summary>

GET でも 403 なので、CSRF ではありません。SecurityConfig の `authorizeHttpRequests` を上から順に読み、`GET /api/departments` と `POST /api/departments` が、それぞれ **最初に当てはまる行** を探してください。

</details>

<details><summary>ヒント3</summary>

`/api/departments/**` は、`/api/departments` にも当てはまります。その行に当てはまると、それより下の行は使われません（Ch7 の 03 の「順番が大事」）。その行は、どこに、どう書けば、「一般社員と上長も一覧を見られる」という意図どおりになるでしょうか。

</details>
