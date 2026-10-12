# Ch7 理解度チェック

人に説明するつもりで、声に出して（またはメモに書いて）答えてみてください。答えられなかったものは、カッコの中の教材に戻ります。

**チェックは、自分のリポジトリの Issue で付けます**（教材の画面のチェックボックスは押せないため）。

1. 自分のリポジトリの GitHub の画面で「Issues」→「New issue」
2. タイトルに `Ch7 セルフチェック` と入れる
3. 下の枠の右上のコピーボタンを押し、本文に貼り付けて「Create」
4. Issue の画面で、できたものにチェックを付ける（クリックで付けられる）

````markdown
## 仕組み（01）

- [ ] 認証と認可の違いと、それぞれ失敗したときのステータスコードを言える
- [ ] セッション・Cookie・セッション ID の役割を言える
- [ ] `JSESSIONID` に `HttpOnly` が付いている理由を言える
- [ ] パスワードをハッシュにして保存する理由と、BCrypt の特徴（ソルト）を言える
- [ ] Spring Security が、Controller の前でリクエストを確かめていることを説明できる
- [ ] `LoginUserDetailsService`・`LoginUser`・`JsonAuthenticationHandlers` の役割を言える

## ログイン（02）

- [ ] SecurityFilterChain の Bean を作ると、何が変わるかを言える
- [ ] `permitAll()`・`authenticated()`・`denyAll()` の違いを言える
- [ ] `/api/login` の Controller がないのにログインできる理由を言える
- [ ] `@AuthenticationPrincipal` で、ログイン中の社員を受け取れる
- [ ] 開発者ツールで、`JSESSIONID` と `XSRF-TOKEN` の Cookie を確かめられる

## 権限と CSRF（03）

- [ ] `hasRole("ADMIN")` が、`LoginUser` のどのメソッドの結果を見ているかを言える
- [ ] 決まりの順番が大事な理由を、例を挙げて言える
- [ ] 画面でボタンを隠すだけでは守れない理由を言える
- [ ] SecurityConfig で決める権限と、Service で判断する権限の違いを言える
- [ ] CSRF とは何か、`XSRF-TOKEN` と `X-XSRF-TOKEN` でどう防いでいるかを言える
- [ ] ロールは正しいのに 403 になるとき、何を疑うかを言える

## Ch8 への準備

- [ ] `EmployeeControllerTest` に `addFilters = false` が付いている理由を、今なら推測できる
````
