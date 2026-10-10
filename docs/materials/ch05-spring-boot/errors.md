# Ch5 よくあるエラー

アプリの起動のエラー（DB につながらない、8080 番が使われている など）は、[Ch4 の errors.md](../ch04-http/errors.md#アプリが起動しない) を見てください。

## mvnw のエラー

| 出ているメッセージ（一部） | 原因 | 対処 |
|---|---|---|
| `mvnw.cmd : 用語 'mvnw.cmd' は、コマンドレット…として認識されません` | PowerShell では、今いるフォルダのスクリプトに `.\` が必要 | `.\mvnw.cmd test` と打つ |
| `The goal you specified requires a project to execute but there is no POM in this directory` | `app` フォルダにいない | `cd C:\dev\java-bootcamp-learner\app` |
| `COMPILATION ERROR` / `cannot find symbol` | どこかのファイルがコンパイルできない | 表示されたファイル名と行番号を開く。下の「コンパイルエラー」を見る |
| `Tests run: …, Failures: 1` / `BUILD FAILURE` | テストが失敗した | 下の「テストが失敗した」を見る |
| `Web server failed to start. Port 8080 was already in use.`（テスト中ではなく起動で） | IntelliJ で起動したアプリが動いたまま | ■ Stop で止めてから `spring-boot:run` する |

## コンパイルエラー

### `method findAll in class … cannot be applied to given types`

```
[ERROR] /…/EmployeeControllerTest.java:[51,29] method findAll in class com.example.shinsei.service.EmployeeService cannot be applied to given types;
  required: java.lang.String
  found:    no arguments
```

メソッドの引数を変えたのに、そのメソッドを呼んでいる場所（この例ではテスト）が古い呼び方のままです。`required`（必要な引数）と `found`（渡している引数）を見比べて、呼んでいる側を直します。

> IntelliJ の ▶ でアプリを起動するときは、テストのコードはコンパイルされないため、このエラーに気づきません。`.\mvnw.cmd test` で見つかります。

### `Cannot resolve symbol 'persistence'` / `package javax.persistence does not exist`

インターネットで見つけた古いコードを使っています。`javax` を `jakarta` に読み替えます（[付録A の 2](../appendix/a-older-spring-code.md#2-javax-と-jakarta)）。

### `Cannot resolve symbol 'MockBean'`

古いテストの書き方です。`@MockitoBean` を使います（[付録A の 6](../appendix/a-older-spring-code.md#6-テストの書き方ch8-の後に読む)）。

## アプリの起動で止まる

### `No property 'nam' found for type 'Employee'`

```
Caused by: org.springframework.data.core.PropertyReferenceException: No property 'nam' found for type 'Employee'; Did you mean 'name'
```

Repository のメソッド名に、Entity にない項目名が入っています（この例は `findByNamContaining` のような打ち間違い）。`Did you mean` の後ろに、正しいと思われる名前が出ます。項目名は **Entity のフィールド名**（`name`・`employeeCode`）で、テーブルのカラム名（`employee_code`）ではありません。

### `Schema validation: missing column`

```
Schema validation: missing column [extension] in table [departments]
```

Entity にあるフィールドに対応するカラムが、テーブルにありません。Entity にフィールドを足したら、`schema.sql` にもカラムを足します（Ch6 で使います）。

### `Parameter 0 of constructor in … required a bean of type '…' that could not be found`

DI で渡してほしいクラスが、Bean になっていません。そのクラスに `@Service`・`@Repository` などが付いているか、`com.example.shinsei` のパッケージの下にあるかを確かめます。

## テストが失敗した

```
[ERROR] EmployeeControllerTest.create_invalid:103 JSON path "$.fieldErrors.length()" expected:<3> but was:<4>
```

| 部分 | 意味 |
|---|---|
| `EmployeeControllerTest.create_invalid:103` | 失敗したテストのクラス・メソッド・行 |
| `expected:<3>` | テストが期待した値 |
| `but was:<4>` | 実際の値 |

まず、**自分の変更で仕様が変わったのか、それとも自分のコードが間違っているのか** を考えます。

- 仕様が変わった（課題で、そうするように言われた）→ テストを新しい仕様に合わせて直す
- 仕様は変わっていない → 自分のコードを直す

> テストを消したり、`@Test` を外したり、期待する値を「なんとなく」実際の値に合わせたりしないでください。

## API の結果がおかしい

| 症状 | よくある原因 |
|---|---|
| 名前で検索しても全員が返る | Controller が `name` を受け取っていない、または Service や Repository に渡していない。Debugger で `name` の値を追う |
| `?name=` を付けないと 400 になる | `@RequestParam` に `defaultValue` も `required = false` も付いていない |
| 空の社員番号で、メッセージが2つ出る | `@Pattern` の正規表現が空文字を通さない（[hints の ch05-04](hints.md#ch05-04)） |
| `@Pattern` を足したのに、`X1` が登録できてしまう | Controller の引数の `@Valid` が消えている。または、アプリを起動し直していない |
| 登録で 500 になり、ログに `Connection is read-only. Queries leading to data modification are not allowed` | 登録・更新・削除をする Service のメソッドに `@Transactional` を付け忘れた。クラスに付けた `@Transactional(readOnly = true)`（読み取りだけ）が効いている（[06 の 1](06-transaction-config-lombok.md#1-transactional)） |
| 日本語で検索すると 0 人になる（curl） | 日本語を URL に入れるときの変換が違う。ブラウザのアドレス欄で確かめる |

## Git

| 症状 | 対処 |
|---|---|
| PR の Files changed に、関係ないファイル（Ch1〜Ch4 の変更など）が大量に出る | develop を pull せずにブランチを切った。講師に相談する |
| `git push` で `The current branch … has no upstream branch` | 新しいブランチを初めて push するときは `git push -u origin ブランチ名` |
| `git branch -d` で `not fully merged` | まだ develop にマージされていないブランチ。消さない |
| PR で `This branch has conflicts that must be resolved` | 同じファイルを別の PR でも変えていた。Ch6 で解消の仕方を学ぶので、それまでは講師に相談する |
