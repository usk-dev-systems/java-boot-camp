# 03 継承（10/28）

## このテーマの目標

- 継承（`extends`）で、親クラスの機能を受け継いだ子クラスを作れる
- オーバーライドで、子クラスごとに処理を変えられる
- `super` で親クラスのコンストラクタやメソッドを呼べる
- 抽象クラスを読める（推奨）

---

## 1. なぜ継承が必要か

正社員と契約社員を考えます。

| | 正社員 | 契約社員 |
|---|---|---|
| 社員番号・氏名・部署・基本給 | ある | ある |
| 勤続手当 | ある（勤続年数で決まる） | ない |
| 残業代 | （この教材では、なしとする） | ある |
| 月の支給額 | 基本給 ＋ 勤続手当 | 基本給 ＋ 残業代 |

共通の部分（社員番号・氏名・部署・基本給）が多く、違うのは「支給額の計算」だけです。
2つのクラスに同じフィールドや getter を書くと、修正するときに2か所直す必要があり、直し忘れが起きます。

そこで、**共通部分を親クラスにまとめ、違う部分だけを子クラスに書きます**。これが **継承** です。

## 2. 継承の書き方

### サンプル 3-A：親クラス

```java
public class Employee {

    private final String name;
    private final int baseSalary;

    public Employee(String name, int baseSalary) {
        this.name = name;
        this.baseSalary = baseSalary;
    }

    public String getName() {
        return name;
    }

    public int getBaseSalary() {
        return baseSalary;
    }

    public int calculateMonthlyPay() {
        return baseSalary;
    }
}
```

### サンプル 3-B：子クラス

```java
public class FullTimeEmployee extends Employee {

    private final int years;

    public FullTimeEmployee(String name, int baseSalary, int years) {
        super(name, baseSalary);   // 親クラスのコンストラクタを呼ぶ（必ず最初の行）
        this.years = years;
    }

    @Override
    public int calculateMonthlyPay() {
        int allowance = years >= 5 ? 10000 : 0;
        return getBaseSalary() + allowance;
    }
}
```

| 書き方 | 意味 |
|---|---|
| `extends Employee` | Employee を **継承** する。Employee のフィールドとメソッドを受け継ぐ |
| `super(name, baseSalary)` | 親クラスのコンストラクタを呼ぶ。子クラスのコンストラクタの **最初の行** に書く |
| `@Override` | 「親クラスのメソッドを書き換えている（**オーバーライド**）」という印。つづりを間違えるとコンパイルエラーで教えてくれる |
| `getBaseSalary()` | 親クラスから受け継いだメソッドは、そのまま使える |

```java
FullTimeEmployee yamada = new FullTimeEmployee("山田 太郎", 280000, 7);
System.out.println(yamada.getName());               // 親から受け継いだメソッド
System.out.println(yamada.calculateMonthlyPay());   // 子で書き換えたメソッド → 290000
```

> 親クラスの `baseSalary` は private なので、子クラスからも直接は触れません。`getBaseSalary()` を通して使います。

### 演習 3-1（15分）

サンプル 3-A・3-B を `exercise` パッケージに作り、勤続 3年 と 7年 の正社員を作って支給額を表示してください。

### 演習 3-2（15分）：もう1つの子クラス

`ContractEmployee`（契約社員）を作ってください。残業時間 `overtimeHours` を持ち、支給額は「基本給 ＋ 残業時間 × 1800円」とします。

## 3. super でメソッドを呼ぶ

オーバーライドしたメソッドの中から、**親クラスの元のメソッド** を呼ぶこともできます。

```java
@Override
public int calculateMonthlyPay() {
    return super.calculateMonthlyPay() + allowance();   // 親の計算結果（基本給）に手当を足す
}
```

「親の処理 ＋ 自分の追加分」という形は、現場のコードでもよく見かけます。

### 演習 3-3（5分）

演習 3-2 の `ContractEmployee` の計算を、`super.calculateMonthlyPay()` を使う形に書き直してください。

## 4. 親クラスの型で扱う

子クラスのインスタンスは、**親クラスの型の変数に入れられます**。

```java
Employee e1 = new FullTimeEmployee("山田 太郎", 280000, 7);
Employee e2 = new ContractEmployee("佐藤 花子", 250000, 10);

System.out.println(e1.calculateMonthlyPay());   // 290000（正社員の計算）
System.out.println(e2.calculateMonthlyPay());   // 268000（契約社員の計算）
```

変数の型は同じ `Employee` でも、**実際に入っているインスタンスの種類によって、呼ばれるメソッドが変わります**。
これを **多態性（ポリモーフィズム）** といいます。04 で interface と一緒に詳しく学びます。

### 演習 3-4（10分）

`Employee[] employees = { ... };` に正社員と契約社員を混ぜて入れ、for 文で全員の支給額を表示してください。
for 文の中では、正社員か契約社員かを **if で調べずに** 書けることを確かめてください。

## 5. 抽象クラス（推奨・読めればよい）

「社員」としての共通部分はあるが、「ただの社員」というインスタンスは作らせたくない場合、**抽象クラス** にします。

```java
public abstract class Employee {
    ...
    public abstract int calculateMonthlyPay();   // 中身は子クラスで必ず書かせる
}
```

- `abstract class` は `new` できません（`new Employee(...)` はコンパイルエラー）
- `abstract` メソッドは中身（`{ }`）を書かず、子クラスでオーバーライドすることを強制します

現場のコードで `abstract` を見かけたら、「子クラスで中身を書く前提の親クラスだな」と読めれば十分です。

## 6. 継承の注意点

- Java では、親クラスは **1つだけ** です（`extends A, B` とは書けない）
- 「子クラスは親クラスの一種である」（正社員は社員の一種）と言えるときにだけ継承を使います。「部署は社員の一種」とは言えないので、`Department extends Employee` は間違いです
- 現場では、継承を深く重ねたコードは読みにくいとされ、次の 04 の interface の方がよく使われます

## 7. 練習問題

1. （`exercise` パッケージ）`PartTimeEmployee`（パート社員）を作ってください。基本給は 0 とし、時給 `hourlyWage` と勤務時間 `hours` から支給額を計算します
2. 次のコードがコンパイルエラーになる理由を説明してください

   ```java
   public class FullTimeEmployee extends Employee {
       private final int years;

       public FullTimeEmployee(String name, int baseSalary, int years) {
           this.years = years;
           super(name, baseSalary);
       }
   }
   ```

3. `@Override` を付けたメソッドの名前を `calculateMonthlypay`（p が小文字）に変えると、何が起きるか試してください。`@Override` を付ける理由を説明してください

---

課題：[assignments.md](assignments.md) の **ch02-03** に取り組みましょう。

次へ：[04 interface と多態性](04-interface-polymorphism.md)
