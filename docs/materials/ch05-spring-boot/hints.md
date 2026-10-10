# Ch5 課題のヒント

いきなり全部読まずに、詰まったところだけ1段ずつ開いてください。

## ch05-01

<details><summary>ヒント1：ブレークポイントで止まらない</summary>

- アプリを ▶ Run ではなく、🐞 **Debug** で起動しているか確かめてください
- 止めたい行の左に、赤い丸が付いているか確かめてください。丸に ✓ が付いていれば有効です
- ブラウザで開いている URL が、ブレークポイントを置いたメソッドの URL と合っているか確かめてください（一覧の画面は `list`、詳細の画面は `detail`）

</details>

<details><summary>ヒント2：F7 で Spring の中に入ってしまった</summary>

`F7`（Step Into）で、自分で書いていないクラス（`$Proxy…`、`CglibAopProxy` など）に入ることがあります。`Shift + F8`（Step Out）で戻るか、次に止まりたい行にもブレークポイントを置いて `F9` で進んでください。

</details>

<details><summary>ヒント3：Repository の中に入れない</summary>

`EmployeeRepository` は interface で、実装は Spring Data JPA が自動で作っています。中に入る必要はありません。`F8` で進めて、戻り値（Variables の欄）を見れば十分です。

</details>

## ch05-02

<details><summary>ヒント1：「どこで」の行が分からない</summary>

`EmployeeService.create` の中を、上から1行ずつ見ていきます。データの形が変わる行（新しいオブジェクトを作る行、`save` する行、`from` を呼ぶ行）に注目してください。Debugger で `create` の最初の行に止めて、`F8` で進めながら Variables を見ると確実です。

</details>

<details><summary>ヒント2：質問3（部署を探す理由）</summary>

`Employee` のコンストラクタの引数の型を見てください。部署は `Long departmentId` ではなく、何で受け取っていますか？ また、存在しない部署の ID が送られてきたら、どうなるべきでしょうか（仕様 R-06）。

</details>

## ch05-03

<details><summary>ヒント1：Controller はどう変える？</summary>

`list()` の引数に、`@RequestParam` で `name` を受け取ります。「`name` がないときは全員」という仕様なので、`defaultValue = ""` を使うと、`name` が空文字になり、Service と Repository で特別扱いしなくて済みます。前後の空白は、`String` の `trim()` で取り除けます。

</details>

<details><summary>ヒント2：Repository のメソッド名</summary>

組み合わせるものは3つです。

- 氏名の部分一致：`findByNameContaining`
- 社員番号の昇順：`OrderByEmployeeCodeAsc`
- 部署を一緒に取ってくる：`@EntityGraph(attributePaths = "department")`（今の `findAllByOrderByEmployeeCodeAsc` と同じ）

`find…By` の後ろに条件、その後ろに `OrderBy…` を続けます。

</details>

<details><summary>ヒント3：古いメソッドはどうする？</summary>

`findAllByOrderByEmployeeCodeAsc` は、名前検索のメソッドで置き換えると、どこからも使われなくなります。使われなくなったメソッドは消してかまいません（IntelliJ では、使われていないメソッドの名前が灰色になります）。

</details>

<details><summary>ヒント4：テストの直し方</summary>

`when(employeeService.findAll("山"))` のように、新しい `findAll` に渡す値を書きます。テストが送るリクエストにも `?name=山` を付けないと、Controller は空文字を Service に渡すので、`when` で決めた「山」と一致せず、Mock が空のリストを返して `$[0]` の確認が失敗します。

</details>

## ch05-04

<details><summary>ヒント1：どのアノテーションを使う？</summary>

社員番号は `@Pattern`、メールアドレスは `@Email` です（05 の表）。どちらも `jakarta.validation.constraints` のパッケージにあります。`message` に、仕様のメッセージをそのまま書きます。

</details>

<details><summary>ヒント2：空のときにメッセージが2つ出る</summary>

`@Pattern(regexp = "^E\\d{3}$")` だと、空文字 `""` も「形式に合わない」と判定されて、`@NotBlank` のメッセージと2つ出ます。

正規表現のほうを、**空文字も通す** ように変えると、空のときは `@NotBlank` のメッセージだけになります。05 の正規表現の表の `( )` と `?` を使ってみてください。

</details>

<details><summary>ヒント3：テストの失敗の読み方</summary>

```
JSON path "$.fieldErrors.length()" expected:<3> but was:<4>
```

「`fieldErrors` の数は 3 のはずだったのに、4 だった」という意味です。テストが送っている JSON（`create_invalid` の中）を見て、今の仕様では、どの項目に、どんなメッセージが出るはずかを数えてください。増えた1つは、何のメッセージでしょうか？

数を直したら、増えたメッセージを確かめる `.andExpect(...)` も1行足しておくと、テストが仕様をより正確に表すようになります。

</details>

## ch05-06

<details><summary>ヒント：ロールでも絞り込むメソッド名</summary>

`findByNameContainingAndRoleOrderByEmployeeCodeAsc(String name, Role role)` のように、`And` でつなげます。`role` がないときは名前だけで探すので、Service で `role` が `null` かどうかで、呼ぶ Repository のメソッドを分けます。`@RequestParam(required = false) Role role` と書くと、`?role=MANAGER` の文字列を enum に変換して受け取れます。

</details>
