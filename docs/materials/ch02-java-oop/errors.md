# Ch2 よくあるエラーと調べ方

Ch1 の [errors.md](../ch01-java-basics/errors.md) に加えて、Ch2 で出会いやすいエラーをまとめます。
メッセージの英語で、このページを検索（`Ctrl + F`）してください。

## コンパイルエラー

| メッセージ | 意味 | よくある原因 | 直し方 |
|---|---|---|---|
| `constructor Employee in class Employee cannot be applied to given types` | コンストラクタの引数が合いません | 引数の数・型・順番が、コンストラクタの定義と違う | `Ctrl + B` でコンストラクタの定義を開き、引数を見比べる |
| `xxx has private access in Employee` | private なので、クラスの外から使えません | private フィールドを外から直接使った | getter を使う |
| `cannot assign a value to final variable xxx` | final の変数に、もう一度値を入れようとしました | final フィールドに setter やメソッドで値を入れた | 値を変えたいなら final を外す。変えないなら、入れている行を消す |
| `variable xxx not initialized in the default constructor` / `might not have been initialized` | final フィールドに値が入っていません | コンストラクタで final フィールドに値を入れ忘れた | コンストラクタで `this.xxx = xxx;` を書く |
| `call to super must be first statement in constructor` | `super(...)` は最初の行に書く必要があります | super の前に別の処理を書いた | super を1行目に移す |
| `constructor Employee in class Employee cannot be applied to given types`（子クラスで） | 親クラスのコンストラクタを呼べていません | 子クラスのコンストラクタで `super(...)` を書き忘れた | 1行目に `super(親のコンストラクタの引数);` を書く |
| `method does not override or implement a method from a supertype` | `@Override` を付けたが、親や interface に同じメソッドがありません | メソッド名や引数の型のつづりが違う | 親クラス・interface のメソッドと1文字ずつ見比べる |
| `Xxx is not abstract and does not override abstract method yyy() in Request` | interface のメソッドを全部書いていません | implements したのに、一部のメソッドを書いていない | `Alt + Enter` → Implement methods |
| `Request is abstract; cannot be instantiated` | interface や抽象クラスは new できません | `new Request()` と書いた | 実装したクラス（`new ExpenseRequest(...)`）を new する |
| `cannot find symbol ... class ArrayList` | ArrayList が見つかりません | import を書き忘れた | `Alt + Enter` → Import class |
| `incompatible types: Employee cannot be converted to FullTimeEmployee` | 親の型を子の型の変数に入れられません | `FullTimeEmployee f = 親の型の変数;` と書いた | 変数の型を親（Employee）にする |
| `non-static variable xxx cannot be referenced from a static context` | static でない変数を static なメソッドから使えません | main から、インスタンスを作らずにフィールドを使った | インスタンスを作って `変数.フィールド` で使う |
| `unreported exception IOException; must be caught or declared to be thrown` | 検査例外を扱っていません | 検査例外を投げるメソッドを、try-catch なしで呼んだ | try-catch で囲むか、メソッドに `throws` を付ける |
| `incompatible types: int cannot be converted to String`（Map で） | Map の型と、入れようとした値の型が違う | `Map<String, Integer>` に String の値を put した | 宣言した型と、put する値の型を見比べる |

## 実行時エラー（例外）

| 例外の種類 | 意味 | よくある原因 | 調べ方 |
|---|---|---|---|
| `NullPointerException` | null の変数でメソッドを呼んだ | 「探す」メソッドが null を返した、Map の get でキーがなかった、フィールドに値を入れ忘れた | メッセージの `because "xxx" is null` で、どの変数が null かを見る。Debugger でその変数に値が入るはずの行を探す（**エラーの行と原因の行は違うことが多い**） |
| `IndexOutOfBoundsException` | List の範囲外を使った | 空の List で `get(0)` を呼んだ | `size()` を確かめてから get する |
| `NumberFormatException` | 文字列を数字に変換できない | `Integer.parseInt("25万")` | 変換する前の文字列を表示して確かめる |
| `IllegalArgumentException` | 引数がおかしい | 自分で投げた例外（ch02-07） | メッセージを読む。投げている場所は `at` の一番上の行 |
| `NoSuchElementException: No value present` | 空の Optional で `get()` を呼んだ | `isPresent()` を確かめずに `get()` した | `orElse` や `isPresent()` を使う |
| `ClassCastException` | 型の変換ができない | `(FullTimeEmployee) 契約社員のインスタンス` と変換した | `instanceof` で確かめてから変換する |
| `UnsupportedOperationException` | その操作はできない | `List.of(...)` や `toList()` で作った List に add した | 変更したいなら `new ArrayList<>(...)` で作り直す |
| `ConcurrentModificationException` | 拡張 for 文で回している最中に、その List を変更した | for 文の中で `remove` した | 削除するものを別の List に集めてから、for 文の外で削除する |

## スタックトレースが長いとき

`at` の行がたくさんあるときは、**上から見て、最初に出てくる自分のパッケージ（`bootcamp.`）の行** から読みます。
`java.base/...` や `jdk.internal...` で始まる行は Java の内部の行なので、最初は読み飛ばしてかまいません（[07 の「スタックトレースを読む」](07-exception-and-null.md#5-スタックトレースを読む重要)）。

## 自動チェック（テスト）のメッセージ

| メッセージ | 意味 | 直し方 |
|---|---|---|
| `クラス bootcamp.ch02.Xxx が見つかりません` | クラスがない | まだ作っていなければ正常。作った場合はパッケージとクラス名を確かめる |
| `Xxx に public なコンストラクタ Xxx(String, int) がありません` | コンストラクタの引数の型・順番が違う | 課題文の表と見比べる。クラスとコンストラクタに `public` が付いているかも確かめる |
| `Xxx に public なメソッド yyy() がありません` | メソッド名・引数の型が違う、または public でない | 課題文の表と見比べる |
| `Xxx のフィールド yyy が private になっていません` | カプセル化ができていない | フィールドに `private` を付ける |
| `Xxx が Employee を継承していません` / `Request を implements していません` | extends・implements が抜けている | クラスの宣言の行を確かめる |
| `Xxx のコンストラクタでエラーが起きました` | 自分のコードで例外が起きた | 続けて表示される例外の種類と場所を読む |
| `expected: <290000> but was: <280000>` | 期待した値と違う | 計算の式を確かめる。Debugger でテストを実行することもできる（テストを右クリック → Debug） |
