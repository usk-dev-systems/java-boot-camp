# Ch8 理解度チェック

人に説明するつもりで、声に出して（またはメモに書いて）答えてみてください。答えられなかったものは、カッコの中の教材に戻ります。

## テストの基本（[01](01-read-tests.md)）

- [ ] テストを書く理由を2つ言える
- [ ] IntelliJ と mvnw で、テストを実行して結果を読める
- [ ] 「準備 → 実行 → 確認」の形を、例を挙げて説明できる
- [ ] 正常系と異常系の違いを言える
- [ ] `assertThat(…).isEqualTo(…)` と `assertThatThrownBy(…)` を使える

## Service のテスト（[02](02-service-test.md)・[03](03-mockito.md)）

- [ ] Service のテストで Repository を Mock にする理由を言える
- [ ] `@Mock` と `@InjectMocks` の役割の違いを言える
- [ ] `when`（戻り値を決める）と `verify`（呼ばれたかを確かめる）を使い分けられる
- [ ] `when` を書かなかったときに Mock が返す値を言える
- [ ] `any()`・`eq()`・`never()` を使える
- [ ] 仕様書のルールから、テストにすることの一覧を作れる
- [ ] 「わざと壊して、テストが失敗することを確かめる」理由を言える
- [ ] `UnnecessaryStubbingException` が出たら、何を疑うかを言える

## Controller のテスト（[04](04-controller-test.md)・推奨）

- [ ] Service のテストと Controller のテストで、確かめることの違いを言える
- [ ] `@WebMvcTest`・`@MockitoBean`・`addFilters = false` の意味を言える
- [ ] `perform`・`status()`・`jsonPath` を使って、リクエストと結果を書ける
- [ ] 入力チェック（400）を、Service ではなく Controller のテストで確かめる理由を言える
- [ ] `@ParameterizedTest` を使う場面を言える

## Git（[02](02-service-test.md#3-コードの履歴を調べるgit-log--p-と-git-blame40分)）

- [ ] `git log -p` と `git blame` で、コードの変更の理由を調べられる

## Ch9 への準備

- [ ] テストが失敗したとき、「テストが間違っている」のか「コードが間違っている」のかを、どうやって見分けるかを言える
