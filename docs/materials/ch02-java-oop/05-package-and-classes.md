# 05 パッケージと、複数のクラスを組み合わせる（10/30）

## このテーマの目標

- パッケージと import の役割が分かる
- 複数のクラスを組み合わせて、1つのプログラムを作れる
- クラスごとに「何を担当しているか」を説明できる

---

## 1. パッケージ

クラスが増えると、整理が必要になります。**パッケージ** は、クラスを入れておくフォルダのようなものです。

```
bootcamp
├── ch01        ← Ch1 の課題
│   └── exercise
└── ch02        ← Ch2 の課題
    └── exercise
```

- ファイルの1行目の `package bootcamp.ch02;` が、そのクラスが入っているパッケージです
- **パッケージが違えば、同じ名前のクラスがあってもかまいません**。`bootcamp.ch02.Employee` と `bootcamp.ch02.exercise.Employee` は別のクラスです

> Spring Boot のアプリでは、`controller`・`service`・`repository` のように、**役割ごとにパッケージを分けます**（Ch5）。パッケージ名を見れば、そのクラスの役割が分かるようになっています。

## 2. import

**別のパッケージ** のクラスを使うときは、ファイルの上の方に `import` を書きます。

```java
package bootcamp.ch02.exercise;

import bootcamp.ch02.Department;   // ch02 パッケージの Department を使う
import java.util.ArrayList;        // Java に最初から入っているクラスも import して使う

public class ImportSample {
    ...
}
```

- 同じパッケージのクラスは、import しなくても使えます
- `String` や `System` は特別で（`java.lang` パッケージ）、import しなくても使えます
- IntelliJ では、赤くなったクラス名の上で `Alt + Enter` → **Import class** を選ぶと、import 文を自動で追加できます

### 演習 5-1（10分）

`bootcamp.ch02.exercise` パッケージのクラスから、課題で作った `bootcamp.ch02.Department` を使ってください。
import を書かないとどんなエラーになるか、メッセージを確かめてから import を追加します。

## 3. 複数のクラスを組み合わせる

これまでに作ったクラスを組み合わせて、1つのプログラムを作ります。
クラスを組み合わせるときは、**それぞれのクラスが何を担当しているか** を意識します。

| クラス | 担当（知っていること・できること） |
|---|---|
| `Department` | 部署コードと部署名を知っている |
| `Employee` | 自分の社員番号・氏名・部署・基本給を知っていて、自己紹介と支給額の計算ができる |
| `FullTimeEmployee` / `ContractEmployee` | それぞれの支給額の計算方法を知っている |
| `CompanyReport`（main を持つ） | 社員を集めて、一覧を **表示する** |

「計算」は社員クラスの仕事、「表示」は main を持つクラスの仕事、と分けています。
Ch1 の ch01-09 で、メソッドの中では `println` せずに `return` で返したのと同じ考え方です。

> この「担当を分ける」考え方は、Spring Boot の Controller・Service・Repository の分担（Ch5）の土台になります。

### 演習 5-2（20分）

`exercise` パッケージに、部署2つと社員3人（正社員・契約社員を混ぜる）を作り、部署ごとに次の形で表示するプログラムを作ってください。

```
【人事部】
  山田 太郎 290000円
【開発部】
  佐藤 花子 268000円
  鈴木 一郎 350000円
```

ヒント：部署の配列と社員の配列を用意し、for 文を2重にします。社員の部署が今の部署と同じかを比べるには、部署コードを `equals` で比べます。

## 4. 振り返り：今週作ったもの

今週は、次のクラスを作りました。図にすると、関係が見えてきます。

```
Department ◀──── Employee（部署を持つ）
                    ▲
         ┌──────────┴──────────┐
FullTimeEmployee        ContractEmployee   （Employee を継承）

Request（interface）
   ▲
   ├── ExpenseRequest   （Request を実装）
   └── LeaveRequest
```

週次レビューでは、この図を見ながら「どのクラスが何を担当しているか」を説明してもらいます。

## 5. 練習問題

1. 上の図を、ノートに自分で書いてください。矢印の意味（「持っている」「継承している」「実装している」）も書き添えます
2. （`exercise` パッケージ）申請の配列から、**申請者ごと** の申請件数を表示してください（同じ人が2回申請している場合は 2件）。まだ Map を学んでいないので、配列と for 文で工夫してください（06 で、もっと簡単な方法を学びます）

---

課題：[assignments.md](assignments.md) の **ch02-05** に取り組みましょう。

次へ：[06 List・Map・enum](06-collection-and-enum.md)
