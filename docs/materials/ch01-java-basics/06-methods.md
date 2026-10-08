# 06 メソッド（10/23）

## このテーマの目標

- メソッドを作って呼び出せる
- 引数（メソッドに渡す値）と戻り値（メソッドから返ってくる値）を使える
- 同じ処理をメソッドにまとめて、何度も使い回せる
- Git で、保存前の変更を取り消せる（`git restore`）

---

## 1. メソッド ＝ 名前の付いた処理のまとまり

これまで、手当の計算や時間の表示など、似た処理を何度も書いてきました。
**メソッド** は、処理のまとまりに名前を付けたものです。一度作れば、名前を呼ぶだけで何度でも使えます。

業務にたとえると、「手当の計算方法」をマニュアルとして1か所にまとめておき、必要なときに「手当の計算をお願いします」と頼むようなものです。
計算方法が変わったときも、マニュアル1か所を直すだけで済みます。

### サンプル 6-A：引数も戻り値もないメソッド

```java
public class Ex0601 {

    public static void main(String[] args) {
        printLine();
        System.out.println("給与明細");
        printLine();
    }

    public static void printLine() {
        System.out.println("====================");
    }
}
```

- `printLine()` と書くと、`printLine` メソッドの中身が実行され、終わると呼び出した場所に戻ってきます
- `main` も、実はメソッドの1つです

> この Chapter では、メソッドには `public static` を付けて作ります。`static` の意味は Ch2 で学びます。

## 2. 引数と戻り値

### サンプル 6-B

```java
public class Ex0602 {

    public static void main(String[] args) {
        int allowance = allowanceByYears(7);
        System.out.println("勤続手当: " + allowance + "円");

        System.out.println("12年: " + allowanceByYears(12) + "円");
        System.out.println("3年: " + allowanceByYears(3) + "円");
    }

    public static int allowanceByYears(int years) {
        if (years >= 10) {
            return 30000;
        } else if (years >= 5) {
            return 10000;
        }
        return 0;
    }
}
```

```
public static int allowanceByYears(int years) {
              ①       ②              ③
```

| 部分 | 意味 |
|---|---|
| ① 戻り値の型 | このメソッドが返す値の型。返す値がないときは `void` |
| ② メソッド名 | 動詞から始めるか、何を返すかが分かる名前にする |
| ③ 引数 | 呼び出すときに渡される値を受け取る変数。`allowanceByYears(7)` と呼ぶと `years` に 7 が入る |
| `return 値;` | 値を返して、メソッドを終わる |

### 演習 6-1（10分）

`Ex0603` を作り、次のメソッドを作って `main` から呼び出してください。

1. `public static int annualSalary(int monthlySalary)`：月給を受け取り、年収（12か月＋賞与2か月）を返す
2. `public static void printSalary(String name, int salary)`：名前と金額を受け取り、`山田さん: 300000円` の形で表示する（戻り値なし）

### 演習 6-2（10分）：条件を変えて

演習 6-1 の `annualSalary` に、賞与の月数も引数で渡せるようにした `annualSalaryWithBonus(int monthlySalary, double bonusMonths)` を作ってください。戻り値は小数点以下を切り捨てた int とします。

## 3. 配列を受け取るメソッド

### サンプル 6-C

```java
public static int total(int[] values) {
    int sum = 0;
    for (int i = 0; i < values.length; i++) {
        sum += values[i];
    }
    return sum;
}
```

`total(new int[] {8, 9, 7})` や、配列の変数を渡して `total(hours)` のように呼び出します。

### 演習 6-3（10分）

`Ex0604` を作り、次のメソッドを作ってください。

1. `public static int max(int[] values)`：最大値を返す
2. `public static int countOver(int[] values, int limit)`：`limit` より大きい値の個数を返す

`main` で `{8, 9, 7, 10, 8}` を渡し、`max` が 10、`countOver(…, 8)` が 2 を返すことを確かめてください。

## 4. メソッドからメソッドを呼ぶ

メソッドの中から、別のメソッドを呼ぶこともできます。

```java
public static double average(int[] values) {
    return (double) total(values) / values.length;  // total メソッドを使い回す
}
```

**同じ計算を2回書かない** ことが、メソッドを使う一番の理由です。

## 5. Debugger：メソッドの中に入る

05 で使った Step Over（F8）は、メソッドの呼び出しを「1行」として飛ばします。
メソッドの **中に入って** 1行ずつ見たいときは **Step Into（F7）** を使います。

### 演習 6-4（10分）

サンプル 6-B の `int allowance = allowanceByYears(7);` にブレークポイントを置いて Debug 実行し、F7 でメソッドの中に入ってください。
`years` に 7 が入っていること、どの `return` で戻るかを確かめてください。メソッドから戻るときは **Step Out（Shift + F8）** も使えます。

## 6. Git：保存前の変更を取り消す

コードをいじっているうちに、元の状態が分からなくなったときは、**最後にコミットした状態に戻す** ことができます。

```powershell
git status                                   # どのファイルを変更したか確かめる
git diff                                     # どこを変更したか確かめる
git restore practice/java/src/main/java/bootcamp/ch01/exercise/Ex0602.java
```

> ⚠️ `git restore` で取り消した変更は、**元に戻せません**。必ず `git diff` で、消してよい変更かを確かめてから実行してください。

## 7. 練習問題

1. （`Ex0605`）`public static boolean isOvertimeLimitExceeded(int overtimeHours)` を作ってください。45時間を超えたら `true` を返します。境目（45・46）で確かめること
2. （`Ex0606`）`public static String evaluate(int score)` を作り、03 の演習 3-2 と同じ基準で `"A"`・`"B"`・`"C"` を返してください。`main` では、配列 `{95, 80, 79, 60, 59}` の全員を判定して表示します
3. （`Ex0607`）次のコードの問題点を説明してください（コンパイルエラーになります）

   ```java
   public static int discount(int price) {
       if (price >= 10000) {
           return price - 1000;
       }
   }
   ```

---

課題：[assignments.md](assignments.md) の **ch01-09** と、まとめ課題 **ch01-10** に取り組みましょう。

これで Ch1 は終わりです。[checklist.md](checklist.md) で振り返ってください。
