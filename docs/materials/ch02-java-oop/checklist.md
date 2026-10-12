# Ch2 セルフチェック

チェックポイント1（11/6 の週次レビュー）の前に確かめてください。

**チェックは、自分のリポジトリの Issue で付けます**（教材の画面のチェックボックスは押せないため）。

1. 自分のリポジトリの GitHub の画面で「Issues」→「New issue」
2. タイトルに `Ch2 セルフチェック` と入れる
3. 下の枠の右上のコピーボタンを押し、本文に貼り付けて「Create」
4. Issue の画面で、できたものにチェックを付ける（クリックで付けられる）

````markdown
## 課題

- [ ] 必須課題 ch02-02〜ch02-09 の自動チェックが **すべて** 緑になっている（`ch02` フォルダごと実行して確かめる）
- [ ] Ch1 の自動チェックも緑のまま（Ch2 で Ch1 のクラスを壊していない）
- [ ] 課題ごとにコミットし、`ch02-java-oop` ブランチに push してある

## 書けること

- [ ] private フィールド・コンストラクタ・getter を持つクラスを、何も見ずに書ける
- [ ] `extends` と `super(...)` を使って子クラスを作れる
- [ ] interface を作り、2つのクラスで implements できる
- [ ] `List<Employee>` を作り、拡張 for 文で絞り込んだ List を作れる
- [ ] Map で「キーごとの件数」を数えられる
- [ ] 不正な値のときに `IllegalArgumentException` を投げられる

## 読めること・説明できること

- [ ] クラスとインスタンスの違い（台帳の書式と、記入した台帳）
- [ ] フィールドを private にする理由
- [ ] static が付いたメソッドと付いていないメソッドの違い
- [ ] 親クラスの型の変数で `calculateMonthlyPay()` を呼ぶと、正社員と契約社員で計算が変わる理由
- [ ] interface を使うと「種類が増えても使う側を変えなくてよい」理由
- [ ] 次のコードが何をしているか

  ```java
  List<String> names = employees.stream()
          .filter(e -> e.calculateMonthlyPay() >= 300000)
          .map(Employee::getName)
          .toList();
  ```

- [ ] `Optional<Employee>` を返すメソッドの戻り値の扱い方（`orElse`・`isPresent`）
- [ ] 例外を catch して何もしない（握りつぶす）のがなぜダメか

## 調べられること

- [ ] 長いスタックトレースから、自分のコードの行を見つけられる
- [ ] NullPointerException のメッセージから、どの変数が null かを読み取れる
- [ ] エラーが起きた行と原因の行が違うとき、Debugger で原因の行までさかのぼれる
- [ ] IntelliJ で `Ctrl + B`（定義へ）・`Alt + F7`（使用箇所）・`Ctrl + Shift + F`（文字の検索）を使える
````
