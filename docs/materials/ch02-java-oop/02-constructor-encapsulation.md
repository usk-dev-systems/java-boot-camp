# 02 コンストラクタとカプセル化 ／ コードを探す（10/27）

## このテーマの目標

- コンストラクタで、インスタンスを作るときに値を入れられる
- `this` の意味が分かる
- アクセス修飾子（`public`・`private`）を使い分けられる
- フィールドを private にして getter で公開する理由（カプセル化）を説明できる
- `static` が付いたものと付いていないものの違いを読める
- IntelliJ で、定義元や使われている場所にジャンプできる

---

## 1. コンストラクタ

01 では、インスタンスを作ってから1つずつフィールドに値を入れました。

```java
Employee yamada = new Employee();
yamada.name = "山田 太郎";
yamada.department = "人事部";
// baseSalary を入れ忘れても、エラーにならない！
```

入れ忘れても気づけません。そこで、**インスタンスを作るときに、必要な値を必ず渡す** ようにします。これが **コンストラクタ** です。

### サンプル 2-A

```java
public class Employee {

    String name;
    String department;
    int baseSalary;

    // コンストラクタ：クラスと同じ名前で、戻り値の型を書かない
    public Employee(String name, String department, int baseSalary) {
        this.name = name;
        this.department = department;
        this.baseSalary = baseSalary;
    }

    String introduce() {
        return name + "（" + department + "）";
    }
}
```

```java
Employee yamada = new Employee("山田 太郎", "人事部", 280000);
```

- `new Employee(...)` と書くと、コンストラクタが呼ばれます
- コンストラクタを作ると、引数なしの `new Employee()` は **コンパイルエラー** になります。値の入れ忘れを防げます

### this

```java
this.name = name;
```

引数の `name` と、フィールドの `name` が同じ名前です。`this.name` は「**このインスタンスの** name フィールド」という意味で、右の `name` は引数を指します。
現場のコードでは、この書き方がとてもよく使われます。

### 演習 2-1（10分）

01 の `Department`（部署コード・部署名）にもコンストラクタを付け、`new Department("D01", "人事部")` で作れるようにしてください。

## 2. アクセス修飾子とカプセル化

コンストラクタを作っても、まだ外から自由に書き換えられます。

```java
yamada.baseSalary = -500000;   // マイナスの基本給！
```

これを防ぐため、フィールドを **private**（クラスの外から触れない）にします。

| 修飾子 | どこから使えるか |
|---|---|
| `public` | どこからでも |
| （何も書かない） | 同じパッケージの中から |
| `private` | **そのクラスの中からだけ** |

> `protected`（同じパッケージと子クラスから）もありますが、現場の初期の作業ではあまり使いません。読めれば十分です。

### サンプル 2-B：private と getter

```java
public class Employee {

    private final String name;
    private final String department;
    private final int baseSalary;

    public Employee(String name, String department, int baseSalary) {
        this.name = name;
        this.department = department;
        this.baseSalary = baseSalary;
    }

    // getter：フィールドの値を外に渡すためのメソッド
    public String getName() {
        return name;
    }

    public String getDepartment() {
        return department;
    }

    public int getBaseSalary() {
        return baseSalary;
    }
}
```

```java
Employee yamada = new Employee("山田 太郎", "人事部", 280000);
System.out.println(yamada.getName());   // OK
yamada.baseSalary = 0;                  // コンパイルエラー（private なので触れない）
```

| 用語 | 意味 |
|---|---|
| **カプセル化** | フィールドを private にして、外からは決めたメソッドだけで扱えるようにすること。中身を守る |
| **getter** | `getXxx()` という名前で、フィールドの値を返すメソッド |
| **setter** | `setXxx(値)` という名前で、フィールドの値を変えるメソッド |
| `final` | 一度入れた値を変えられないフィールド。コンストラクタで1回だけ入れる |

> 現場のコードは、ほとんどのクラスが「private フィールド ＋ getter（＋必要なら setter）」の形です。Spring Boot の Entity や DTO（Ch5）も同じ形をしています。

### 演習 2-2（15分）

サンプル 2-B の `Employee` を作り、次を確かめてください。

1. `yamada.baseSalary = 0;` と書くと、どんなコンパイルエラーになるか（メッセージを読む）
2. `getBaseSalary()` で値を取り出して表示できる

### 演習 2-3（10分）：setter

`Employee` の `baseSalary` から `final` を外し、`public void setBaseSalary(int baseSalary)` を作ってください。
ただし、**0 より小さい値が渡されたら、値を変えずに「基本給は0以上にしてください」と表示する** ようにします。
setter を使えば、こうした「ルール」をクラスの中に閉じ込められます。これがカプセル化の本当の価値です。

### IntelliJ で getter を作る

`Alt + Insert`（またはメニューの Code → Generate）→ **Getter** を選ぶと、getter を自動で作れます。
ただし、最初の数回は **手で書いて** ください。形を覚えたら自動で作ってかまいません。

## 3. static

Ch1 では、メソッドにいつも `static` を付けていました。

| | static なし | static あり |
|---|---|---|
| 属するもの | **インスタンス** ごと | **クラス** に1つ |
| 呼び方 | `yamada.introduce()`（インスタンスを作ってから） | `PayrollMethods.total(hours)`（クラス名で直接） |
| 使う場面 | インスタンスのフィールドを使う処理 | フィールドを使わない計算、共通の定数 |

```java
public class Employee {
    public static final int STANDARD_HOURS = 40;   // 全社員で共通の値 → static
    private final String name;                     // 社員ごとに違う値 → static なし
    ...
}
```

`static` のメソッドからは、static でないフィールドやメソッドを直接使えません（どのインスタンスの値か分からないため）。
Ch1 で `main` から呼ぶメソッドに `static` が必要だったのは、`main` が static だからです。

### 演習 2-4（5分）

`Employee` に `public static final int STANDARD_HOURS = 40;` を追加し、`main` から `Employee.STANDARD_HOURS` で表示してください。

## 4. IntelliJ でコードを探す

現場では、**自分が書いていないコード** を読む時間がとても長くなります。その第一歩として、IntelliJ でコードを行き来する操作を覚えましょう。

| 操作 | キー | 使う場面 |
|---|---|---|
| **宣言へジャンプ** | `Ctrl + B`（または `Ctrl + クリック`） | このメソッドやクラスは、どこで定義されている？ |
| **使用箇所を探す** | `Alt + F7` | このメソッドは、どこから呼ばれている？ |
| **ファイルをまたいで文字を探す** | `Ctrl + Shift + F` | この文字（例：「人事部」）は、どこに書いてある？ |
| **クラスを名前で探す** | `Ctrl + N` | `Employee` というクラスはどこ？ |
| **元の場所に戻る** | `Ctrl + Alt + ←` | ジャンプする前の場所に戻る |

### 演習 2-5（15分）：コードを行き来する

1. `EmployeeMain` の `yamada.getName()` の `getName` の上で `Ctrl + B` → `Employee` の `getName` に移動することを確かめる
2. `Employee` の `getName` の上で `Alt + F7` → どこから呼ばれているかの一覧が出ることを確かめる
3. `Ctrl + Shift + F` で `人事部` を探し、どのファイルの何行目に書いてあるかを確かめる
4. Ch1 の課題 `PayslipSimple` を開き、`PayrollMethods.allowanceByYears` の上で `Ctrl + B` → 定義に移動する
5. `String` の `length()` の上で `Ctrl + B` → Java 自体のコード（String クラス）が開くことを確かめる。読めなくて当然です。「Java の部品も、Java で書かれたクラスでできている」ことだけ分かれば十分です

Ch5 以降、「既存の社員機能を参考に部署機能を作る」課題で、この操作を何度も使います。

## 5. 練習問題

1. 社員番号 `employeeId`（String）を `Employee` に追加し、コンストラクタと getter も直してください。`new Employee(...)` を使っているすべての場所がコンパイルエラーになるので、`Alt + F7` で探して直します
2. 次のクラスの問題点を3つ挙げてください

   ```java
   public class Department {
       public String code;
       public String name;
       public int memberCount;
   }
   ```

3. （発展）`Employee` に、部署を変更する `public void transfer(Department newDepartment)` を作ってください。ただし、`null` が渡されたときは部署を変えないようにします

---

課題：[assignments.md](assignments.md) の **ch02-02** に取り組みましょう。

次へ：[03 継承](03-inheritance.md)
