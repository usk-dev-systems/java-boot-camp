# 03 REST と curl（11/17 午前）

## このテーマの目標

- REST の考え方（URL は「もの」、メソッドは「すること」）を説明できる
- このアプリの API の一覧を読める
- curl で GET・POST を送り、ステータスコードと JSON を読める

---

## 1. REST の考え方

**REST** は、API の URL とメソッドの決め方の考え方です。現場の API の多くが、この考え方に沿って作られています。

| 考え方 | 説明 | このアプリの例 |
|---|---|---|
| URL は **もの（名詞）** を表す | 動詞を URL に入れない | `/api/employees`（社員たち）、`/api/employees/3`（3番の社員） |
| メソッドが **すること（動詞）** を表す | 同じ URL でも、メソッドで意味が変わる | `GET /api/employees`（一覧を見る）と `POST /api/employees`（登録する） |
| 一覧は複数形、1件は後ろに ID | | `/api/departments` と `/api/departments/1` |
| 結果はステータスコードで伝える | 成功か、何が悪かったか | 201・400・404・409 |

### このアプリの API（抜粋）

| メソッド | URL | すること |
|---|---|---|
| GET | `/api/employees` | 社員の一覧 |
| GET | `/api/employees/{id}` | 社員の詳細 |
| POST | `/api/employees` | 社員を登録 |
| GET | `/api/departments` | 部署の一覧（Ch6 で作る） |
| POST | `/api/departments/{id}/update` | 部署を更新（Ch6 で作る） |
| DELETE | `/api/departments/{id}` | 部署を削除（Ch6 で作る） |
| POST | `/api/approval-requests/{id}/approve` | 申請を承認（Ch10 で作る） |

> 「更新」と「承認」は、URL の最後に動詞（`update`・`approve`）が付いていて、純粋な REST からは少し外れています。このアプリでは、PUT や PATCH を使わずに分かりやすくするため、こう決めています。現場では、このように「チームで決めた形」に合わせることが大切です（付録C で、PUT・PATCH を使う一般的な形を紹介します）。

## 2. curl

**curl** は、コマンドで HTTP のリクエストを送る道具です。画面がなくても API を試せるので、現場の開発や障害の調査でよく使います。Windows 10 以降には最初から入っています。

> ⚠️ **PowerShell では、必ず `curl.exe` と打ってください。** PowerShell で `curl` とだけ打つと、curl ではなく別のコマンド（Invoke-WebRequest）が動き、使い方がまったく違うためです。

### GET を送る

```powershell
curl.exe http://localhost:8080/api/employees/3
```

```
{"id":3,"employeeCode":"E003","name":"鈴木 一郎","email":"suzuki@example.com","role":"EMPLOYEE","departmentId":2,"departmentName":"開発部","hiredOn":"2021-10-01"}
```

`-i` を付けると、ステータスコードとヘッダーも表示されます。

```powershell
curl.exe -i http://localhost:8080/api/employees/3
```

```
HTTP/1.1 200
Content-Type: application/json
Content-Length: …
Date: …

{"id":3,"employeeCode":"E003",…}
```

1行目の `HTTP/1.1 200` がステータスコードです。空行の後ろが本文（JSON）です。

### POST を送る

JSON を直接コマンドに書くと、PowerShell の引用符の扱いでつまずきやすいので、**JSON をファイルに書いてから送ります**。

1. `notes/ch04/employee.json` を作り、次の内容を書く（IntelliJ や VS Code で作ると文字コードの問題が起きにくい）

```json
{
  "employeeCode": "E028",
  "name": "新井 未来",
  "email": "arai@example.com",
  "password": "password123",
  "role": "EMPLOYEE",
  "departmentId": 2,
  "hiredOn": "2026-11-16"
}
```

2. リポジトリのフォルダで、次を実行する

```powershell
cd C:\dev\java-bootcamp-learner
curl.exe -i -X POST -H "Content-Type: application/json" --data-binary "@notes/ch04/employee.json" http://localhost:8080/api/employees
```

| 部分 | 意味 |
|---|---|
| `-X POST` | メソッドを POST にする（付けないと GET） |
| `-H "Content-Type: application/json"` | ヘッダーを付ける。「本文は JSON です」と伝える |
| `--data-binary "@ファイル名"` | ファイルの中身を、そのまま本文として送る |

✅ 結果：

```
HTTP/1.1 201
Content-Type: application/json
…

{"id":28,"employeeCode":"E028","name":"新井 未来",…}
```

### 演習 3-1（20分）：わざと失敗させる

上の POST を少しずつ変えて送り、ステータスコードとメッセージを確かめてください。

| # | 変えること | 返ってくるもの |
|---|---|---|
| 1 | 同じ内容でもう一度送る | `409`・`社員番号 E028 はすでに使われています` |
| 2 | JSON の `name` を `""` にして、社員番号とメールアドレスも変えて送る | `400`・`fieldErrors` に `氏名を入力してください` |
| 3 | `-H "Content-Type: application/json"` を外して送る | `415`・`Content-Type に application/json を指定してください` |
| 4 | `-X POST` を `-X PUT` にして、URL を `.../api/employees/3` にする | `405`・`この URL では PUT は使えません` |
| 5 | URL を `http://localhost:8080/api/employees/99` にして GET する | `404`・`社員（ID: 99）が見つかりません` |

> 3 のように、**送り方を少し間違えただけで、エラーになる** ことがよくあります。エラーになったら、まずステータスコードとメッセージを読む習慣をつけましょう。

## 3. 画面と curl は同じことをしている

02 で、画面の「登録する」ボタンが `POST /api/employees` を送っているのを見ました。curl で送ったのは、それと **まったく同じリクエスト** です。サーバー（Spring Boot）から見ると、ブラウザから来たのか curl から来たのかは区別がありません。

これが、「フロントエンドとバックエンドが HTTP で通信している」ということです。Ch5 からは、このリクエストを受け取るサーバーの側を作っていきます。

## 4. 練習問題

1. 社員番号 `E001` の社員の詳細を curl で取り出すには、どんなコマンドを打てばよいですか？（ヒント：URL に入るのは社員番号ではなく `id`）
2. `curl.exe -i http://localhost:8080/api/request-types` を実行すると、何が返ってきますか？ それはなぜですか？
3. 次の2つのリクエストは、それぞれ何をするものですか？

   - `GET /api/departments/2`
   - `DELETE /api/departments/2`

---

課題：[assignments.md](assignments.md) の **ch04-02** と **ch04-03** に取り組みましょう。

これで Ch4 は終わりです。[checklist.md](checklist.md) で振り返ったら、午後から Ch5 に進みます。
