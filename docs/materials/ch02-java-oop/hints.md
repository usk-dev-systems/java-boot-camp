# Ch2 課題のヒント

ヒント1 → ヒント2 → ヒント3 の順に、少しずつ答えに近づきます。1つ読んだら、まず自分で書いてみてください。

---

## ch02-02 社員と部署のクラス

<details><summary>ヒント1：考え方</summary>

02 のサンプル 2-B と同じ形です。違うのは、部署のフィールドの型が String ではなく **Department** になっていることだけです。`introduce()` では、部署の「名前」を表示するために、Department の getter を呼びます。

</details>

<details><summary>ヒント2：手順</summary>

1. Department を作る（フィールド2つ、コンストラクタ、getter 2つ）
2. Employee のフィールドを4つ書く（`private final` を付ける）
3. コンストラクタで、引数を `this.フィールド = 引数;` で入れる
4. getter を4つ書く
5. `calculateMonthlyPay`・`getEmploymentType`・`introduce` を書く
6. テストを実行し、赤いものから1つずつ直す

</details>

<details><summary>ヒント3：コードの一部</summary>

```java
public String introduce() {
    return employeeId + " " + name + "（" + department.getName() + "）";
}
```

</details>

## ch02-03 正社員と契約社員

<details><summary>ヒント1：考え方</summary>

子クラスに書くのは「親と違う部分」だけです。正社員なら勤続年数のフィールド、支給額の計算、雇用区分の3つです。社員番号や氏名のフィールドは、子クラスには書きません（親が持っている）。

</details>

<details><summary>ヒント2：手順</summary>

1. `public class FullTimeEmployee extends Employee` を作る
2. フィールド `private final int years;` を書く
3. コンストラクタの1行目で `super(employeeId, name, department, baseSalary);` を呼び、2行目で years を入れる
4. `calculateMonthlyPay()` と `getEmploymentType()` に `@Override` を付けて書き直す
5. ContractEmployee も同じ手順で作る

</details>

<details><summary>ヒント3：コードの一部</summary>

```java
@Override
public int calculateMonthlyPay() {
    return super.calculateMonthlyPay() + allowanceByYears();
}
```

`allowanceByYears()` は、Ch1 の ch01-09 の if 文を、このクラスの private メソッドとして書いたものです（引数の代わりにフィールドの years を使う）。

</details>

## ch02-04 経費申請と休暇申請

<details><summary>ヒント1：考え方</summary>

interface には「メソッドの名前・引数・戻り値の型」だけを書き、中身（`{ }`）は書きません。中身は、implements したクラスがそれぞれ書きます。

</details>

<details><summary>ヒント2：手順</summary>

1. New → Java Class で種類を **Interface** にして `Request` を作り、メソッドを3つ宣言する
2. `public class ExpenseRequest implements Request` を作る。赤い波線が出たら `Alt + Enter` → Implement methods で、メソッドの枠を自動で作れる
3. LeaveRequest も同じように作る
4. RequestCounter の for 文では、`requests[i].requiresManagerApproval()` を呼ぶだけにする

</details>

<details><summary>ヒント3：コードの一部</summary>

```java
public interface Request {
    String getApplicantName();
    boolean requiresManagerApproval();
    String summary();
}
```

</details>

## ch02-05 社員の支給額一覧

<details><summary>ヒント1：考え方</summary>

配列の型を `Employee[]` にすると、正社員も契約社員も同じ配列に入れられます。`employee.calculateMonthlyPay()` を呼べば、中身の種類に合った計算が自動で選ばれます。

</details>

<details><summary>ヒント2：コードの一部</summary>

```java
Employee[] employees = {
    new FullTimeEmployee("E001", "山田 太郎", hr, 280000, 7),
    // 残りの2人
};
```

表示の形は `introduce() + " " + getEmploymentType() + " " + 支給額 + "円"` です。

</details>

## ch02-06 社員名簿

<details><summary>ヒント1：考え方</summary>

名簿クラスは、フィールドに `private final List<Employee> employees = new ArrayList<>();` を1つ持つだけです。各メソッドは、この List を拡張 for 文で調べます。06 のサンプル 6-C と演習 6-2 の形がそのまま使えます。

</details>

<details><summary>ヒント2：手順</summary>

1. まず enum の RequestStatus を作り、テストの該当部分だけ緑にする（06 の「フィールドを持つ enum」と同じ形）
2. EmployeeDirectory の `add` と `size` を作り、テストを実行する
3. `findAll` → `findById` → `findByDepartmentName` → `countByDepartmentName` の順に、1つ作るたびにテストを実行する

</details>

<details><summary>ヒント3：コードの一部</summary>

```java
public List<Employee> findAll() {
    return new ArrayList<>(employees);   // コピーを返す
}

public Employee findById(String employeeId) {
    for (Employee employee : employees) {
        if (employee.getEmployeeId().equals(employeeId)) {
            return employee;
        }
    }
    return null;
}
```

`findAll` で `return employees;` と中の List をそのまま返すと、呼び出した側で `clear()` されたときに名簿まで空になります。テストの「findAll で受け取ったリストを変更しても…」はこれを確かめています。

</details>

## ch02-07 不正な値を受け付けない

<details><summary>ヒント1：考え方</summary>

チェックは、フィールドに値を入れる **前** に行います。不正な値なら、その場で `throw` して処理を止めます。

</details>

<details><summary>ヒント2：コードの一部</summary>

```java
if (name == null || name.isBlank()) {
    throw new IllegalArgumentException("氏名は必須です");
}
```

`name == null` を先に書くのは、null のときに `name.isBlank()` を呼ぶと NullPointerException になるためです（`||` は左が true なら右を調べない）。
名簿の重複チェックには、ch02-06 で作った `findById` が使えます。

</details>

## ch02-08 Optional・日付・絞り込み

<details><summary>ヒント1：考え方</summary>

`findOptionalById` は、`findById` の結果を Optional に包むだけで作れます。`countDays` の「両端を含める」は、08 のサンプル 8-C の `ChronoUnit.DAYS.between` が「終わりの日を含まない」ことに注意します。

</details>

<details><summary>ヒント2：コードの一部</summary>

```java
public Optional<Employee> findOptionalById(String employeeId) {
    return Optional.ofNullable(findById(employeeId));
}
```

`isBusinessDay` は、`date.getDayOfWeek()` が `DayOfWeek.SATURDAY` でも `DayOfWeek.SUNDAY` でもないとき true です。

</details>

## ch02-09 Java 総合課題

<details><summary>ヒント1：考え方</summary>

新しく作るのは main を持つクラスだけです。計算や検索は、すでに作ったクラスのメソッドを呼びます。「データを作る → 名簿と申請リストに入れる → 3つのブロックを順に表示する」の順に書きます。

</details>

<details><summary>ヒント2：手順</summary>

1. 部署2つと、部署の配列 `Department[] departments = {hr, dev};` を作る
2. 名簿を作り、4人を add する
3. `List<Request>` を作り、4件を add する
4. 社員一覧：`findAll()` を拡張 for 文で回す（表示の形は ch02-05 と同じ）
5. 部署別の人数：Map を受け取り、部署の配列の順に `counts.get(部署名)` を表示する
6. 申請：拡張 for 文で回し、`requiresManagerApproval()` が true のものだけ `summary()` を表示する

</details>

<details><summary>ヒント3：コードの一部</summary>

```java
Map<String, Integer> counts = directory.countByDepartmentName();
for (Department department : departments) {
    System.out.println(department.getName() + ": " + counts.get(department.getName()) + "人");
}
```

</details>
