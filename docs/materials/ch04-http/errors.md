# Ch4 よくあるエラー

## アプリが起動しない

IntelliJ の実行結果の画面で、**下から上へ** 読んで、最初に出てくる英語のメッセージを探します。

| 出ているメッセージ（一部） | 原因 | 対処 |
|---|---|---|
| `Access denied for user 'bootcamp'@'localhost'` | パスワードが違う、または `application-local.yml` が読まれていない | `app\application-local.yml` の場所（`pom.xml` と同じフォルダ）、ファイル名（`.txt` が付いていないか）、パスワードを確かめる |
| `Communications link failure` / `Connection refused` | MySQL が起動していない | Windows の「サービス」で `MySQL84` が「実行中」か確かめる。止まっていたら右クリック →「開始」 |
| `Unknown database 'shinsei'` | Ch3 の DB がない | [Ch3 の 01](../ch03-sql/01-select.md) の手順で `shinsei` を作る |
| `Web server failed to start. Port 8080 was already in use.` | 8080 番をほかのものが使っている。多くは **アプリを2つ起動している** | IntelliJ の実行結果のタブが2つないか見て、古いほうを ■ Stop で止める。それでもだめなら PC を再起動する |
| `Mapping values are not allowed here` / `while scanning` | `application-local.yml` の書き方の誤り | `password:` の前の空白が **半角スペース4つ** か、`:` の後ろに半角スペースがあるか確かめる。タブ文字は使えない |
| ▶ の Run が出ない／`Cannot resolve symbol` だらけ | プロジェクトの読み込みが終わっていない | 右下の進行状況のバーが消えるまで待つ。それでもだめなら、右の Maven のパネルで 🔄（Reload All Maven Projects） |

## ブラウザに「このサイトにアクセスできません」と出る

- アプリが起動していません。IntelliJ で起動し、`Started ShinseiApplication` と出ているか確かめてください
- URL が `http://localhost:8080/` になっているか確かめてください（`https` ではなく `http`）

## 画面に「この機能はまだ実装されていません（404）」と出る

エラーではありません。その画面が使う API を、まだ作っていないだけです。Ch5 以降で、自分で作っていきます。

## PowerShell の curl でエラーになる

```
Invoke-WebRequest : パラメーター名 'X' に一致するパラメーターが見つかりません。
```

PowerShell の `curl` は、curl ではなく Invoke-WebRequest という別のコマンドの別名です。**`curl.exe`** と打ってください。

## curl の結果に出るステータスコード

| ステータスコード | よくある原因 | 確かめること |
|---|---|---|
| `400`・`リクエストの形式が正しくありません` | JSON の書き方が壊れている | `,` の付け忘れ・付けすぎ（最後の項目の後ろには付けない）、`"` の閉じ忘れ、`{ }` の対応 |
| `400`・`fieldErrors` あり | 入力のチェックで止められた | `fieldErrors` の `field` と `message` を読み、その項目を直す |
| `404`・`{"status":404,"error":"Not Found"}` | URL が違う、またはまだ作っていない API | URL のつづり（`employee` と `employees` など）、先頭の `/api` |
| `404`・`社員（ID: …）が見つかりません` | URL は正しいが、その ID のデータがない | ID の数字。社員番号（`E001`）ではなく `id`（`1`）を入れる |
| `405`・`この URL では … は使えません` | メソッドが違う | `-X` の指定。その URL で使えるメソッドを [03 の API の一覧](03-rest-and-curl.md#このアプリの-api抜粋) で確かめる |
| `409`・`… はすでに使われています` | 社員番号・メールアドレスが重複している | ほかの値に変える |
| `415`・`Content-Type に application/json を指定してください` | `-H "Content-Type: application/json"` を付け忘れた | `-H` の指定。`Content-Type:` の `:` の後ろの半角スペース |
| `curl: (7) Failed to connect to localhost port 8080` | アプリが起動していない | IntelliJ で起動する |
| `curl: (26) Failed to open/read local data from file` | `@` の後ろのファイルが見つからない | 今いるフォルダ（`pwd`）と、ファイルの道のり |

## 日本語が文字化けする

- **送った名前が `?` や変な記号で登録される**：JSON ファイルの文字コードが UTF-8 になっていません。メモ帳ではなく IntelliJ か VS Code で作り直してください（右下の表示が `UTF-8` になっているか確かめる）
- **curl の結果の日本語が化ける**：PowerShell の表示の問題で、データは正しく入っています。ブラウザで同じ URL を開いて確かめてください。気になる場合は、`[Console]::OutputEncoding = [Text.Encoding]::UTF8` を1回実行すると直ります
