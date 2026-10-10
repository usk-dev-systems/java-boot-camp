# Ch4 模範解答（講師用）

学習者には見せない資料です。ステータスコードと本文は、学習者版のアプリ（S5）を実際に起動して確かめた値です（2026-10-10）。

## 本文の練習問題

### 01 HTTP の基本

1. スキーム `http`、ホスト `localhost`、ポート `8080`、パス `/api/employees/3`（クエリなし）
2. 400：送った内容（入力・JSON の書き方）。404：URL（つづり・ID）、またはその API がまだないこと。500：アプリのログ（IntelliJ の実行結果の画面）
3. `name` が `"` で囲まれていない。`E001` は文字列なのに `"` で囲まれていない

演習 1-1：

| # | 結果 |
|---|---|
| 1 | 山田 太郎（E001）、人事部、ADMIN |
| 2 | 27人 |
| 3 | `404`・`{"status":404,"message":"社員（ID: 99）が見つかりません","fieldErrors":[]}` |
| 4 | `404`・`{"status":404,"error":"Not Found"}`。3 は「API はあるがデータがない」、4 は「API そのものがない」。本文の形が違う（`message`・`fieldErrors` の有無） |

### 02 開発者ツール

演習 2-1：

1. `GET /api/employees/3`（画面の URL は `employee-detail.html?id=3`）
2. `/api/employees?name=田&page=0&size=20`。全員が返る
3. `GET /api/departments` が `404`、画面に「この機能はまだ実装されていません（404）。」

演習 3-1：

1. `400`。`fieldErrors` に `{"field":"name","message":"氏名を入力してください"}`。氏名の入力欄の下に出る
2. `409`・`社員番号 E030 はすでに使われています`。画面の上のメッセージ欄に出る
3. 1 は `fieldErrors[].message`、2 は `message`

演習 4-1：`password_hash` には `$2a$10$…` で始まる文字列（BCrypt でハッシュにした値）が入っている。起動し直すと、登録した社員は消えている（`schema.sql`・`data.sql` で作り直されるため）。

練習問題：

1. 申請種別 `GET /api/request-types`（404）、自分の申請 `GET /api/approval-requests/mine?page=0&size=20`（404）
2. 2つ。`/api/me`（ログイン中の自分を確かめる。今は 404 で、画面は「ログインの機能がまだない」と判断して先に進む）と `/api/employees/3`（社員の詳細）

### 03 REST と curl

1. `curl.exe http://localhost:8080/api/employees/1`（E001 の `id` は 1。一覧の JSON で確かめる）
2. `404`・`{"status":404,"error":"Not Found"}`。申請種別の API がまだ作られていないため（Ch6）
3. `GET` は部署 2 番の詳細を見る、`DELETE` は部署 2 番を削除する（同じ URL でもメソッドで意味が変わる）

## 課題

### ch04-01

| # | メソッド | URL | ステータスコード | レスポンスの要点 |
|---|---|---|---|---|
| 1 | GET | `/api/employees?page=0&size=20` | 200 | 社員の配列。27人（起動し直していなければ、登録した分だけ多い） |
| 2 | GET | `/api/employees/5` | 200 | 田中 健太（E005） |
| 3 | GET | `/api/employees?name=佐藤&page=0&size=20` | 200 | 全員が返る（絞り込まれない） |
| 4 | POST | `/api/employees` | 201 | 登録した社員。`id` が振られている |
| 5 | POST | `/api/employees` | 400 | `fieldErrors` に name |
| 6 | GET | `/api/departments` | 404 | `{"status":404,"error":"Not Found"}` |

「気づいたこと」は自由。次のどれかに触れていれば十分：検索が効かない、`page`・`size` が勝手に付いている、画面の表示（ロールの「管理者」など）と JSON の値（`ADMIN`）が違う、`password` を送ったのにレスポンスには含まれていない。

### ch04-02

演習 3-1 の表と同じ結果になっていればよい。見るところ：

- コマンドと結果を **そのまま貼っている**（手で書き写して間違えていない）
- 2 の取り出しで、返ってきた `id` を使っている（社員番号を URL に入れていない）
- DB のパスワードが書かれていない

### ch04-03

| 画面 | 操作 | メソッド | URL | 今 | 動くようになる Ch |
|---|---|---|---|---|---|
| （全画面共通） | 開く | GET | `/api/me` | 404 | Ch7 |
| 社員一覧 | 開く・検索 | GET | `/api/employees?name=…&page=0&size=20` | 200 | 動いている（検索 Ch5、ページング Ch6） |
| 社員の詳細 | 開く | GET | `/api/employees/{id}` | 200 | 動いている |
| 社員の登録 | 開く | GET | `/api/departments` | 404 | Ch6（部署を選べるようになる） |
| 社員の登録 | 登録する | POST | `/api/employees` | 201 | 動いている |
| 部署 | 開く | GET | `/api/departments` | 404 | Ch6 |
| 申請種別 | 開く | GET | `/api/request-types` | 404 | Ch6 |
| 自分の申請 | 開く | GET | `/api/approval-requests/mine?page=0&size=20` | 404 | Ch10 |
| 承認待ち | 開く | GET | `/api/request-types` と `/api/approval-requests/pending?page=0&size=20` | 404 | Ch6・Ch10 |
| 新規申請 | 開く | GET | `/api/request-types` | 404 | Ch6（種別が出る）・Ch10（申請できる） |
| 経費集計 | 開く | GET | `/api/reports/monthly-expenses?month=…` | 404 | Ch10 |
| ログイン | 開く | GET | `/api/me` | 404 | Ch7 |

- 部署・申請種別の登録・更新・削除（`POST /api/departments`、`POST /api/departments/{id}/update`、`DELETE /api/departments/{id}` など）は、一覧が 404 のため画面からは観察できない。書けていなくてよい（書けていれば、画面の JavaScript か 03 の表から推測したもの）
- 申請の詳細（`approval-request-detail.html`）は一覧からたどれないため、なくてよい
- 最後の列は予想なので、大きく外れていなければよい

### ch04-04

1. 例：Request の `Accept`（受け取りたい形式）・`Host`・`User-Agent`（ブラウザの種類）、Response の `Content-Type`・`Content-Length`（本文の長さ）・`Date`
2. サーバーが `name`・`page`・`size` を受け取っていないため。Ch5 の F02（名前検索）で `name`、Ch6 の F06（ページング）で `page`・`size` を受け取るようにすると絞り込まれる
3. 例：

| メソッド | URL | すること |
|---|---|---|
| GET | `/api/notices` | 一覧 |
| GET | `/api/notices/{id}` | 詳細 |
| POST | `/api/notices` | 登録 |
| POST | `/api/notices/{id}/update` | 更新 |
| DELETE | `/api/notices/{id}` | 削除 |
