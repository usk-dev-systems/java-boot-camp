# 07 例外と null（11/4）

## このテーマの目標

- try-catch で例外を受け取り、処理を続けられる
- `throw` で、不正な値を受け付けないようにできる
- 検査例外と非検査例外の違いが分かる
- **長いスタックトレースから、自分のコードの発生箇所を探せる**
- NullPointerException の原因を調べ、防ぐ書き方ができる

---

## 1. 例外とは

**例外** は、プログラムの実行中に起きた「想定外のこと」を知らせる仕組みです。Ch1 では `ArrayIndexOutOfBoundsException` などを見ました。

例外が起きると、その場で処理が中断し、呼び出し元へ次々と伝わっていきます。どこかで受け取られなければ、プログラムが止まり、スタックトレースが表示されます。

## 2. try-catch：例外を受け取る

### サンプル 7-A

```java
String input = "28万";

try {
    int salary = Integer.parseInt(input);   // 数字に変換できないと例外になる
    System.out.println("基本給: " + salary);
} catch (NumberFormatException e) {
    System.out.println("数字で入力してください: " + input);
}
System.out.println("処理を続けます");
```

| 部分 | 意味 |
|---|---|
| `try { }` | 例外が起きるかもしれない処理 |
| `catch (例外の型 e) { }` | その型の例外が起きたときにすること。`e` に例外の情報が入る |
| `finally { }`（任意） | 例外が起きても起きなくても、最後に必ず実行する |

- `try` の中で例外が起きると、残りの行は飛ばされて `catch` に移ります
- `catch` で受け取れば、プログラムは止まらずに続きます

> ⚠️ **例外を受け取って何もしない（握りつぶす）のは厳禁です。**
>
> ```java
> } catch (Exception e) {
>     // 何も書かない ← 原因が分からなくなる
> }
> ```
>
> エラーが起きたことに誰も気づけず、原因を調べる手がかりも消えてしまいます。現場のレビューで必ず指摘されるポイントです。少なくとも、何が起きたかを表示（Ch5 以降はログに出力）します。

### 演習 7-1（10分）

`String[] inputs = {"280000", "25万", "", "320000"};` の各要素を `Integer.parseInt` で数字に変換し、変換できたものだけ合計してください。変換できなかったものは「〇〇 は数字ではありません」と表示します。

## 3. throw：不正な値を受け付けない

02 の setter では、不正な値を「表示して無視」しました。しかし、呼び出した側は失敗に気づけません。
**不正な値を渡されたら例外を投げて、呼び出した側に知らせる** のが一般的な書き方です。

### サンプル 7-B

```java
public Employee(String name, int baseSalary) {
    if (baseSalary < 0) {
        throw new IllegalArgumentException("基本給は0以上にしてください");
    }
    this.name = name;
    this.baseSalary = baseSalary;
}
```

```java
try {
    Employee e = new Employee("山田 太郎", -1);
} catch (IllegalArgumentException e) {
    System.out.println("登録できません: " + e.getMessage());   // 基本給は0以上にしてください
}
```

- `throw new 例外の型("メッセージ")` で例外を投げます
- `IllegalArgumentException` は「引数がおかしい」ことを表す、よく使う例外です
- `e.getMessage()` で、投げたときのメッセージを取り出せます

不正なインスタンスが **そもそも作られない** ようにしておけば、後の処理で「マイナスの基本給」を心配する必要がなくなります。

### 演習 7-2（15分）

`exercise` パッケージの `Employee` のコンストラクタで、次の場合に `IllegalArgumentException` を投げるようにし、それぞれを try-catch で確かめてください。

- 氏名が `null` または空文字（ヒント：`name == null || name.isBlank()`）
- 基本給がマイナス

## 4. 検査例外と非検査例外

| 種類 | 例 | 特徴 |
|---|---|---|
| **非検査例外**（RuntimeException の仲間） | `IllegalArgumentException`、`NullPointerException`、`NumberFormatException` | try-catch を書かなくてもコンパイルできる。主にプログラムの誤りを表す |
| **検査例外** | `IOException`（ファイルの読み書き）、`SQLException` | **try-catch するか、`throws` で呼び出し元に任せるか、どちらかを書かないとコンパイルエラー** |

```java
public void readFile() throws IOException {   // 「この例外は呼び出し元で対応して」という宣言
    ...
}
```

`unreported exception IOException; must be caught or declared to be thrown` というコンパイルエラーが出たら、検査例外の扱いを忘れています。

> Spring Boot では、例外の多くを非検査例外として扱い、「共通の例外処理」でまとめて受け取ります（Ch5）。今は「2種類ある」ことが分かれば十分です。

## 5. スタックトレースを読む（重要）

### サンプル 7-C

次のコードを `exercise` パッケージに作って実行してください。

```java
public class StackTraceSample {

    public static void main(String[] args) {
        printReport();
    }

    static void printReport() {
        Employee employee = findEmployee("E999");
        System.out.println(employee.getName());
    }

    static Employee findEmployee(String id) {
        return null;   // 見つからなかった
    }
}
```

次のようなスタックトレースが表示されます（行番号は、書いた位置によって変わります）。

```
Exception in thread "main" java.lang.NullPointerException: Cannot invoke "bootcamp.ch02.exercise.Employee.getName()" because "employee" is null
	at bootcamp.ch02.exercise.StackTraceSample.printReport(StackTraceSample.java:9)
	at bootcamp.ch02.exercise.StackTraceSample.main(StackTraceSample.java:4)
```

### 読む順番

| 順番 | 見るところ | このサンプルでは |
|---|---|---|
| ① | 1行目の **例外の種類** | `NullPointerException`（null の変数でメソッドを呼んだ） |
| ② | 1行目の **メッセージ** | `employee` が null なのに `getName()` を呼ぼうとした |
| ③ | `at` の行を **上から** 見て、**最初に出てくる自分のコード** | `StackTraceSample.java:9`（printReport の中） |
| ④ | その下の `at` | 9行目の printReport は、4行目の main から呼ばれた |

`at` の行は、**「どこで起きたか」が一番上、「誰が呼んだか」が下へ続く** 順に並んでいます。
Spring Boot のエラーでは、`at` の行が数十〜数百行になります。そのほとんどは Spring や Java の内部の行です。**自分のパッケージ名（`bootcamp` や、アプリのパッケージ名）で始まる行を探す** のがコツです。

### 演習 7-3（15分）：原因を探す

サンプル 7-C の原因は「`findEmployee` が null を返した」ことです。しかし、エラーが起きたのは `printReport` の中です。
このように、**エラーが起きた場所と、原因がある場所は違うことがよくあります**。

Debugger で `printReport` の1行目にブレークポイントを置き、`employee` に何が入ったかを確かめてから、原因の行（`findEmployee`）を特定してください。

### 演習 7-4（10分）：エラーの種類を集める

次の3つをわざと起こし、スタックトレースの「種類」「メッセージ」「自分のコードの行」をノートにまとめてください。

1. 空の List で `get(0)` を呼ぶ
2. `Integer.parseInt("abc")`
3. `employees` の Map に存在しないキーで `get` して、戻り値の `getName()` を呼ぶ

## 6. null を防ぐ

NullPointerException を防ぐには、**null が来るかもしれない場所で、使う前に確かめます**。

```java
Employee employee = findEmployee("E999");
if (employee == null) {
    System.out.println("社員が見つかりません");
} else {
    System.out.println(employee.getName());
}
```

| null が来やすい場所 | 例 |
|---|---|
| 「探す」メソッドの戻り値 | 見つからなかったとき |
| Map の `get` | キーがなかったとき |
| 外から渡された引数 | 呼び出し元が null を渡したとき |
| 値を入れ忘れたフィールド | コンストラクタで入れていない |

**「探して、なければ null」という戻り値は、呼び出した側が null チェックを忘れやすい** という問題があります。08 で学ぶ `Optional` は、この問題を減らすための仕組みです。

### 文字列の比較と null

```java
String status = null;
if (status.equals("承認済み")) { ... }   // NullPointerException
if ("承認済み".equals(status)) { ... }   // false になるだけ（安全）
```

決まった文字列の方から `equals` を呼ぶと、相手が null でもエラーになりません。現場のコードでよく見かける書き方です。

## 7. 練習問題

1. 次のスタックトレースから、①例外の種類、②原因、③最初に見るべき行 を答えてください

   ```
   Exception in thread "main" java.lang.IndexOutOfBoundsException: Index 3 out of bounds for length 3
   	at java.base/jdk.internal.util.Preconditions.outOfBounds(Preconditions.java:100)
   	at java.base/java.util.Objects.checkIndex(Objects.java:385)
   	at java.base/java.util.ArrayList.get(ArrayList.java:427)
   	at bootcamp.ch02.exercise.Payroll.calculate(Payroll.java:18)
   	at bootcamp.ch02.exercise.Payroll.main(Payroll.java:7)
   ```

2. 次のコードの問題点を、少なくとも2つ挙げてください

   ```java
   try {
       int salary = Integer.parseInt(input);
       total += salary;
   } catch (Exception e) {
   }
   ```

3. （発展）独自の例外クラス `EmployeeNotFoundException`（`RuntimeException` を継承）を作り、社員が見つからないときに投げてください

---

課題：[assignments.md](assignments.md) の **ch02-07** に取り組みましょう。

次へ：[08 Optional・Stream・日付](08-optional-stream-date.md)
