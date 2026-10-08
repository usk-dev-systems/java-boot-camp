# 01 クラスとインスタンス（10/26）

## このテーマの目標

- クラスとインスタンスの違いを説明できる
- フィールドとメソッドを持つクラスを作れる
- `new` でインスタンスを作り、フィールドやメソッドを使える
- 1つのファイルに書いていた処理を、複数のクラスに分けられる

---

## 1. なぜクラスが必要か

Ch1 で、社員3人の情報を扱おうとすると、次のようになります。

```java
String name1 = "山田 太郎";
String department1 = "人事部";
int baseSalary1 = 280000;

String name2 = "佐藤 花子";
String department2 = "開発部";
int baseSalary2 = 250000;
// 3人目、4人目…
```

社員が増えるたびに変数が増え、「どの変数とどの変数が同じ人の情報か」が分かりにくくなります。
そこで、**「社員」という1つのまとまり** を作ります。これが **クラス** です。

## 2. クラス ＝ 設計図、インスタンス ＝ 設計図から作った実物

人事の仕事にたとえると、次のようになります。

| Java | たとえ |
|---|---|
| **クラス** | 社員台帳の **書式**（氏名・部署・基本給の欄がある） |
| **インスタンス** | 書式に記入した **1人分の台帳**（山田さんの台帳、佐藤さんの台帳） |
| **フィールド** | 書式の **欄**（氏名、部署、基本給） |
| **メソッド** | その台帳でできる **こと**（自己紹介する、支給額を計算する） |

書式（クラス）は1つでも、記入した台帳（インスタンス）は何枚でも作れます。

### サンプル 1-A：クラスを作る

`bootcamp.ch02.exercise` パッケージに `Employee` クラスを作ります。

```java
public class Employee {

    // フィールド（台帳の欄）
    String name;
    String department;
    int baseSalary;

    // メソッド（台帳でできること）
    String introduce() {
        return name + "（" + department + "）";
    }
}
```

Ch1 のメソッドと違い、`static` が付いていません。このメソッドは **インスタンスごとに** 動きます（詳しくは後で）。

### サンプル 1-B：インスタンスを作って使う

同じパッケージに `EmployeeMain` クラスを作ります。

```java
public class EmployeeMain {

    public static void main(String[] args) {
        Employee yamada = new Employee();   // インスタンスを作る
        yamada.name = "山田 太郎";           // フィールドに値を入れる
        yamada.department = "人事部";
        yamada.baseSalary = 280000;

        Employee sato = new Employee();
        sato.name = "佐藤 花子";
        sato.department = "開発部";
        sato.baseSalary = 250000;

        System.out.println(yamada.introduce());   // 山田 太郎（人事部）
        System.out.println(sato.introduce());     // 佐藤 花子（開発部）
    }
}
```

| 書き方 | 意味 |
|---|---|
| `Employee yamada` | Employee 型の変数 `yamada` を作る（型の名前にクラス名を使える） |
| `new Employee()` | Employee の **インスタンスを新しく1つ作る** |
| `yamada.name` | `yamada` のインスタンスの `name` フィールド |
| `yamada.introduce()` | `yamada` のインスタンスで `introduce` メソッドを呼ぶ。メソッドの中の `name` は **山田さんの** `name` になる |

同じ `introduce()` を呼んでも、呼んだインスタンスによって結果が変わります。これがクラスの便利なところです。

### 演習 1-1（10分）

`EmployeeMain` に3人目（鈴木 一郎、開発部、320000円）を追加し、3人の自己紹介を表示してください。

### 演習 1-2（10分）：メソッドを追加する

`Employee` に次のメソッドを追加し、3人分を表示してください。

- `int annualSalary()`：年収（基本給 × 14）を返す
- `boolean isHighEarner()`：基本給が 300000円 以上なら true を返す

## 3. インスタンスは別々の入れ物

```java
Employee a = new Employee();
a.name = "山田 太郎";

Employee b = new Employee();
b.name = "佐藤 花子";

System.out.println(a.name);   // 山田 太郎（b を変えても a は変わらない）
```

`new` するたびに、新しい入れ物が作られます。

### 演習 1-3（10分）：同じインスタンスを指す

次のコードを実行して、結果を予想と比べてください。なぜそうなるか説明できますか？

```java
Employee a = new Employee();
a.name = "山田 太郎";

Employee b = a;          // new していない
b.name = "佐藤 花子";

System.out.println(a.name);
```

> `b = a` は、インスタンスをコピーするのではなく、**同じインスタンスを指す名札をもう1枚付ける** 操作です。名札が2枚あっても、台帳は1枚です。
> Ch1 で「文字列を `==` で比べてはいけない」と学んだのは、`==` が「同じ1枚の台帳か」を比べるためです。中身が同じでも、別々に作った台帳なら `false` になります。

### 演習 1-4（5分）：Debugger で見る

演習 1-3 のコードの最後の行にブレークポイントを置いて Debug 実行し、Variables で `a` と `b` を開いてください。
`a` と `b` の横に表示される `Employee@xxx` の番号が同じ（＝同じインスタンス）であることを確かめてください。

## 4. null

インスタンスを指していない変数には、`null`（何も指していない）が入ります。

```java
Employee nobody = null;
System.out.println(nobody.introduce());   // ここで NullPointerException
```

`null` の変数でメソッドを呼ぶと、**NullPointerException（NPE）** というエラーになります。現場で最もよく見るエラーの1つです。07 で詳しく学びます。

### 演習 1-5（5分）

上のコードを実行して、NullPointerException のメッセージを読んでください。どの変数が null だったかが書かれています。

## 5. 練習問題

1. （`Department` と `DepartmentMain`）部署を表す `Department` クラス（フィールド：部署コード `code`、部署名 `name`）を作り、2つの部署を作って `D01 人事部` の形で表示してください
2. （`Employee` の改造）`Employee` の `department` フィールドの型を、String から 1 で作った `Department` に変えてください。`introduce()` が部署名を表示するように直します（ヒント：`department.name`）
3. 2 の状態で、部署を設定し忘れた社員の `introduce()` を呼ぶと何が起きるか試し、理由を説明してください

---

課題：[assignments.md](assignments.md) の **ch02-01** に取り組みましょう。

次へ：[02 コンストラクタとカプセル化 ／ コードを探す](02-constructor-encapsulation.md)
