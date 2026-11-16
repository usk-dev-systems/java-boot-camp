# Ch0 完了チェックリスト

すべてにチェックが付いたら、講師に「Ch0 完了」と連絡してください。

**チェックは、自分のリポジトリの Issue で付けます**（教材の画面のチェックボックスは押せないため）。

1. 自分のリポジトリの GitHub の画面で「Issues」→「New issue」
2. タイトルに `Ch0 セルフチェック` と入れる
3. 下の枠の右上のコピーボタンを押し、本文に貼り付けて「Create」
4. Issue の画面で、できたものにチェックを付ける（クリックで付けられる）

````markdown
## 動作

- [ ] `git --version` で Git のバージョンが表示される
- [ ] `java -version` の結果が `"21.` で始まる
- [ ] `C:\dev\java-bootcamp-learner` に、GitHub のリポジトリ（`java-bootcamp-＜自分の氏名＞`）が clone されている
- [ ] `git branch` で、`*` 印が `ch01-java-basics` に付いている
- [ ] MySQL Workbench で `SELECT VERSION(), @@character_set_server;` を実行し、`8.4.x` と `utf8mb4` が表示された
- [ ] `mysql --version` でバージョンが表示される
- [ ] IntelliJ IDEA で `EnvCheck` を実行し、「OK: Java 21 で動いています」と表示された
- [ ] 確認スクリプト（`tools\check-env.ps1`）の結果に **NG が1つもない**

## 安全

- [ ] Git のメールアドレスが `@users.noreply.github.com` で終わるアドレスになっている
- [ ] GitHub のパスワード・リカバリーコード・MySQL の root パスワードを、パスワード管理ツールなどの安全な場所に保存した
- [ ] パスワードを、リポジトリのファイルやチャットに書いていない
- [ ] IntelliJ の AI によるコード補完をオフにした

## 報告

- [ ] 確認スクリプトの結果をテキストでコピーし、講師に送った
````
