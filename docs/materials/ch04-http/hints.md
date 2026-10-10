# Ch4 課題のヒント

いきなり全部読まずに、詰まったところだけ1段ずつ開いてください。

## ch04-01

<details><summary>ヒント1：Network タブに何も出ない</summary>

開発者ツールを開いてから、`F5` で読み込み直してください。開発者ツールは、**開いた後の通信** だけを記録します。

</details>

<details><summary>ヒント2：URL の後ろが長い</summary>

検索すると、`/api/employees?name=佐藤&page=0&size=20` のように、`?` の後ろに条件が付きます。表には、そのまま書いてかまいません。Headers タブの Request URL では、日本語が `%E4%BD%90…` のような記号になっていることがあります。これは日本語を URL に入れるための変換（URL エンコード）で、Payload タブの「Query String Parameters」を見ると元の文字で読めます。

</details>

<details><summary>ヒント3：検索しても全員出てくる</summary>

それで正しい観察です。今のアプリは、`name` を受け取る作りになっていないので、無視して全員を返しています（Ch5 で作ります）。「気づいたこと」に書いておきましょう。

</details>

## ch04-02

<details><summary>ヒント1：curl で何も起きない、または長い表が出る</summary>

`curl` ではなく `curl.exe` と打っているか確かめてください（[errors.md](errors.md#powershell-の-curl-でエラーになる)）。

</details>

<details><summary>ヒント2：「@notes/ch04/ch04-02.json」が見つからない</summary>

`--data-binary "@…"` のファイルの場所は、**今いるフォルダからの道のり** です。`cd C:\dev\java-bootcamp-learner` で、リポジトリの一番上に移動してから実行してください。`dir notes\ch04` でファイルが見えれば、場所は合っています。

</details>

<details><summary>ヒント3：2回目以降の登録が 409 になる</summary>

社員番号とメールアドレスは、ほかの社員と同じものを使えません。失敗させたい項目以外は、毎回違う値にしてください。アプリを起動し直すと、データは初期状態に戻ります。

</details>

## ch04-03

<details><summary>ヒント1：画面の一覧はどこにある？</summary>

トップ（http://localhost:8080/）のメニューと、画面の上のナビゲーションから全画面をたどれます。ログインの画面だけはメニューにないので、アドレス欄に http://localhost:8080/login.html と入れて開きます（ログインは Ch7 で作るので、今は使えません）。

</details>

<details><summary>ヒント2：画面を開いてもエラーが出るだけで、ボタンがない</summary>

一覧を取り出す API が 404 だと、その先の操作ができません。その場合は「開く」の行だけ書けば十分です。

</details>

<details><summary>ヒント3：最後の列の予想の手がかり</summary>

カリキュラムでは、Ch5 で社員の検索、Ch6 で部署・申請種別・ページング、Ch7 でログイン、Ch10 で申請と承認を作ります。

</details>
