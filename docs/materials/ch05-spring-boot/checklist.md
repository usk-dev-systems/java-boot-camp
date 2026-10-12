# Ch5 理解度チェック

人に説明するつもりで、声に出して（またはメモに書いて）答えてみてください。答えられなかったものは、カッコの中の教材に戻ります。

**チェックは、自分のリポジトリの Issue で付けます**（教材の画面のチェックボックスは押せないため）。

1. 自分のリポジトリの GitHub の画面で「Issues」→「New issue」
2. タイトルに `Ch5 セルフチェック` と入れる
3. 下の枠の右上のコピーボタンを押し、本文に貼り付けて「Create」
4. Issue の画面で、できたものにチェックを付ける（クリックで付けられる）

````markdown
## Git（01・04）

- [ ] PR が何のためにあるかを説明できる
- [ ] Issue を立て、`feature/{番号}-{概要}` のブランチを切り、PR を出せる
- [ ] レビューの指摘に、追加のコミットで対応できる
- [ ] PR の説明欄に `Closes #番号` を書くと何が起きるかを言える

## プロジェクトの構成（02）

- [ ] pom.xml の parent・dependencies が何を表しているかを言える
- [ ] `.\mvnw.cmd test` と `.\mvnw.cmd spring-boot:run` の違いを言える
- [ ] Controller・Service・Repository の役割の違いを、社員の機能で説明できる
- [ ] `@GetMapping`・`@PathVariable`・`@RequestParam`・`@RequestBody` の違いを言える
- [ ] Debugger で、Controller から Service に進むところを追える

## DI・Entity・DTO・JPA（03）

- [ ] DI とは何か、コンストラクタで受け取る書き方にする理由を言える
- [ ] Bean とは何かを言える
- [ ] Entity のフィールドとテーブルのカラムの対応（名前の変換、`@ManyToOne`）を説明できる
- [ ] `EmployeeForm`・`Employee`・`EmployeeResponse` の違いと、分ける理由を言える
- [ ] `findByNameContainingOrderByEmployeeCodeAsc` から、どんな SQL が実行されるかを言える
- [ ] application.yml と application-local.yml の役割の違いを言える

## 入力チェック・例外処理・ログ（05）

- [ ] `@NotNull`・`@NotBlank`・`@Size`・`@Pattern`・`@Email` を使い分けられる
- [ ] 入力チェックの違反が、400 と `fieldErrors` になるまでの流れを説明できる
- [ ] Service が `ResourceNotFoundException` を投げると 404 になる仕組みを説明できる
- [ ] ログのレベル（ERROR・WARN・INFO・DEBUG）の使い分けと、ログに出してはいけないものを言える

## トランザクション・設定・Lombok（06）

- [ ] `@Transactional` が付いたメソッドで例外が起きると、どうなるかを言える
- [ ] `readOnly = true` の意味を言える
- [ ] プロファイルが何のためにあるかを言える
- [ ] `@Getter`・`@RequiredArgsConstructor`・`@Slf4j` が作るコードを言える
- [ ] 古いコード（`javax`、フィールドの `@Autowired`、`@MockBean`）を見たときに、付録A で調べられる

## Ch6 への準備

- [ ] 「部署の一覧の API」を作るとしたら、どのファイルを、どの順番で作るかを言える（ch05-05）
````
