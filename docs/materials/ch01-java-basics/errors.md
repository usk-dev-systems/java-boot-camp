# Ch1 よくあるエラーと調べ方

エラーが出たら、まず **メッセージを最後まで読む** ことから始めます（[困ったときの調べ方](../rules/self-investigation.md)）。
Ch1 で出会うエラーは、ほとんどがこのページにあります。メッセージの英語で、このページを検索（`Ctrl + F`）してください。

## エラーには2種類ある

| 種類 | いつ起きるか | 見た目 | 例 |
|---|---|---|---|
| **コンパイルエラー** | 実行する前（書き方の間違い） | IntelliJ の赤い波線。実行しようとすると `java: ...` というメッセージ | `;` を忘れた |
| **実行時エラー（例外）** | 実行している途中 | 実行結果の画面に `Exception in thread "main" ...` と赤い文字 | 配列の範囲外を使った |

もう1つ、**エラーは出ないのに結果が違う** という場合もあります。これは Debugger で値を確かめて探します。

---

## コンパイルエラー

| メッセージ | 意味 | よくある原因 | 直し方 |
|---|---|---|---|
| `';' expected` | `;` が必要です | 行の終わりの `;` を忘れた | メッセージの行（または1つ前の行）の終わりに `;` を付ける |
| `cannot find symbol` | その名前のものが見つかりません | つづりの間違い（`printn`、`lenght`）、大文字・小文字の違い、変数を作る前に使った | メッセージの `symbol:` の後ろに、見つからない名前が書いてある。つづりと、変数を作った場所を確かめる |
| `variable xxx might not have been initialized` | 変数に値が入っていない可能性があります | if 文のどれにも当てはまらないとき、値が入らない | `else` を付けてすべての場合に値を入れるか、作るときに `int x = 0;` のように初期値を入れる |
| `variable xxx is already defined` | 同じ名前の変数がすでにあります | 同じ変数にもう一度 `int` を付けた | 2回目からは型を書かずに `x = 5;` とする |
| `incompatible types: String cannot be converted to int` | 型が合いません | int の変数に文字列を入れた（`int a = "5";`） | 入れる値か変数の型を見直す |
| `incompatible types: possible lossy conversion from double to int` | double を int に入れると、小数点以下が失われます | `int avg = total / 5.0;` のように double の計算結果を int に入れた | 変数を double にする。切り捨ててよいなら `(int)` を付ける |
| `unclosed string literal` | 文字列が閉じられていません | `"` の閉じ忘れ | `"` を対にする |
| `reached end of file while parsing` | ファイルの終わりまで来たのに `}` が足りません | `}` の閉じ忘れ | `{` と `}` の数を数える。IntelliJ で `{` の横にカーソルを置くと、対になる `}` が強調される |
| `missing return statement` | return がない場合があります | if 文の中だけで return していて、どれにも当てはまらないときに返す値がない | メソッドの最後にも `return` を書く |
| `class Xxx is public, should be declared in a file named Xxx.java` | クラス名とファイル名が違います | クラス名を書き換えた | クラス名を右クリック → Refactor → Rename で変える（ファイル名も一緒に変わる） |
| `non-static method xxx() cannot be referenced from a static context` | static でないメソッドを main から呼べません | メソッドに `static` を付け忘れた | この Chapter では、メソッドに `public static` を付ける |
| `'else' without 'if'` | if のない else があります | if の `}` の位置がずれている、または if の行の終わりに `;` を付けた | `if (条件);` のように `;` を付けていないか確かめる |

## 実行時エラー（例外）

実行時エラーが起きると、次のような **スタックトレース** が表示されます。

```
Exception in thread "main" java.lang.ArrayIndexOutOfBoundsException: Index 5 out of bounds for length 5
	at bootcamp.ch01.WeeklyHours.main(WeeklyHours.java:9)
```

| 部分 | 読み方 |
|---|---|
| `java.lang.ArrayIndexOutOfBoundsException` | エラーの **種類** |
| `Index 5 out of bounds for length 5` | エラーの **詳しい内容**（長さ5の配列で、5番目を使おうとした） |
| `at bootcamp.ch01.WeeklyHours.main(WeeklyHours.java:9)` | エラーが起きた **場所**（`WeeklyHours.java` の **9行目**）。青い文字をクリックすると、その行に移動できる |

**「種類」「内容」「場所」の3つを読む** のが基本です。Ch2 以降、スタックトレースはもっと長くなりますが、読み方は同じです。

| エラーの種類 | 意味 | よくある原因 | 直し方 |
|---|---|---|---|
| `ArrayIndexOutOfBoundsException` | 配列の範囲外を使った | for 文の条件を `i <= hours.length` にした（`<` が正しい）。`hours[hours.length]` を使った | インデックスは 0 〜 `length - 1`。for 文の条件を確かめる |
| `ArithmeticException: / by zero` | 0 で割った | 要素が0個の配列の平均を求めた | 割る数が 0 にならないか確かめる |
| `StringIndexOutOfBoundsException` | 文字列の範囲外を使った | `substring` の位置が文字数を超えている | `length()` で文字数を確かめる |
| `InputMismatchException` | 入力の形が違う（ch01-12） | 数字を入れるところに文字を入れた | 入力する値を確かめる |

## エラーは出ないのに結果が違う

| 症状 | よくある原因 | 直し方 |
|---|---|---|
| 平均が `8.0` になる（`8.4` のはず） | int 同士の割り算で切り捨てられた | `(double) total / hours.length` |
| 合計が `1000030000` のように、数字がつながって表示される | 文字列と数字を `+` でつないだあとに、さらに数字を `+` した | 数字の計算部分を `( )` で囲む：`"合計: " + (a + b)` |
| 文字列の比較で、同じはずなのに「違う」と判定される | `==` で比べている | `equals` を使う |
| switch で、関係ない case の処理まで実行される | `break` を忘れた | 各 case の最後に `break;` を書く |
| くり返しが止まらない（無限ループ） | while の条件がずっと true のまま | 実行を止め（■）、くり返しの中で条件の変数が変わっているか Debugger で確かめる |
| 最大値が 0 になる | 最大値の変数を 0 から始めたが、値がすべてマイナス（など） | 最大値の変数は配列の最初の要素から始める |
| 合計が毎回リセットされる、または前の結果が残る | 合計の変数を作る場所が違う | くり返しの **前** で 0 にするのか、**中** で 0 にするのかを考える |

## 自動チェック（テスト）のメッセージ

| メッセージ | 意味 | 直し方 |
|---|---|---|
| `クラス bootcamp.ch01.Xxx が見つかりません` | その名前のクラスがない | まだ作っていなければ正常。作った場合は、パッケージ `bootcamp.ch01` とクラス名のつづりを確かめる |
| `表示が課題文の「完了条件」と違います` | 表示がわずかに違う | 「Click to see difference」で1文字ずつ見比べる |
| `public static メソッド xxx(int) がありません` | メソッド名か引数の型が違う | 課題文の表と見比べる |
| `xxx の実行中にエラーが起きました` | 自分のコードで実行時エラーが起きた | 続けて表示される例外の種類と場所を読む |
