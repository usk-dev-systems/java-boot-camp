# Ch1 課題のヒント

ヒントは、**ヒント1 → ヒント2 → ヒント3** の順に、少しずつ答えに近づくように書いてあります。
1つ読んだら、まず自分で書いてみてください。それでも進まないときだけ、次のヒントを開きます。

---

## ch01-03 月給と年収

<details><summary>ヒント1：考え方</summary>

変数を4つ用意します。基本給、手当、月給、年収です。月給と年収は、ほかの変数を使って計算した結果を入れます。

</details>

<details><summary>ヒント2：手順</summary>

1. `int baseSalary = 280000;` のように、基本給と手当の変数を作る
2. 月給の変数に、基本給 ＋ 手当 を入れる
3. 年収の変数に、月給 × 12 ＋ 月給 × 2 を入れる
4. `"月給: " + 月給の変数 + "円"` の形で表示する

</details>

<details><summary>ヒント3：コードの一部</summary>

```java
int monthlySalary = baseSalary + allowance;
int annualSalary = monthlySalary * 12 + monthlySalary * 2;
```

</details>

## ch01-04 勤務時間の表示

<details><summary>ヒント1：考え方</summary>

「分」を「時間と分」に分けるには、60 で割った **商** が時間、**余り** が分です。残業時間も、まず「分」で求めてから同じように分けます。

</details>

<details><summary>ヒント2：手順</summary>

1. 合計の分を変数に入れる
2. 40時間を分に直すと 40 × 60 ＝ 2400分。合計からこれを引いたものが残業の分
3. それぞれ `/ 60` と `% 60` で時間と分に分けて表示する

</details>

<details><summary>ヒント3：コードの一部</summary>

```java
int overtimeMinutes = totalMinutes - 40 * 60;
System.out.println("残業時間: " + overtimeMinutes / 60 + "時間" + overtimeMinutes % 60 + "分");
```

</details>

## ch01-05 社員名のチェック

<details><summary>ヒント1：考え方</summary>

文字列を比べるときは `==` ではなく `equals` を使います（03 の「2. 文字列の比較は equals」）。`==` を使うと、中身が同じでも「未登録」と判定されることがあります。

</details>

<details><summary>ヒント2：手順</summary>

1. 姓・名・登録済みの氏名の3つの変数を作る
2. `姓 + " " + 名` で氏名を作る
3. 文字数は `length()`、空白を含むかは `contains(" ")` で調べる
4. 登録済みかどうかは `氏名.equals(登録済みの氏名)` を if 文の条件にする

</details>

<details><summary>ヒント3：コードの一部</summary>

```java
if (fullName.equals(registeredName)) {
    System.out.println("登録済みの社員です");
} else {
    System.out.println("未登録の社員です");
}
```

</details>

## ch01-06 手当の判定

<details><summary>ヒント1：考え方</summary>

勤続手当は「10年以上か」を **先に** 調べます。「5年以上か」を先に調べると、12年の人も 5年以上に当てはまってしまいます。

</details>

<details><summary>ヒント2：手順</summary>

1. 勤続手当を入れる変数 `int yearsAllowance;` を用意する
2. if・else if・else で、条件ごとに金額を入れる
3. 役職手当も同じように、switch 文（または if 文）で金額を入れる
4. 2つを足して合計を表示する

</details>

<details><summary>ヒント3：コードの一部</summary>

```java
if (years >= 10) {
    yearsAllowance = 30000;
} else if (years >= 5) {
    yearsAllowance = 10000;
} else {
    yearsAllowance = 0;
}
```

合計を文字列とつなぐときは、`"手当の合計: " + (yearsAllowance + gradeAllowance) + "円"` のように **かっこで囲む** こと。囲まないと、数字が足し算されずに文字としてつながります（`1000030000` のように）。

</details>

## ch01-07 1週間の勤務時間

<details><summary>ヒント1：考え方</summary>

合計・最大・日数は、どれも「配列を for 文で1つずつ見ていきながら、変数を更新する」形で求められます。1回の for 文の中で、3つまとめて更新してもかまいません。

</details>

<details><summary>ヒント2：手順</summary>

1. 合計用 `total`（0 から）、最大用 `max`（`hours[0]` から）、日数用 `overDays`（0 から）を用意する
2. for 文で `i` を 0 から `hours.length - 1` まで動かす
3. 合計に `hours[i]` を足す。`hours[i]` が `max` より大きければ `max` を入れ替える。`hours[i]` が 8 より大きければ `overDays` を 1 増やす
4. 平均は、合計を double にしてから要素の数で割る

</details>

<details><summary>ヒント3：コードの一部</summary>

```java
for (int i = 0; i < hours.length; i++) {
    total += hours[i];
    if (hours[i] > max) {
        max = hours[i];
    }
}
double average = (double) total / hours.length;
```

平均が `8.0` になる場合は、`(double)` を付け忘れています。

</details>

## ch01-08 有給休暇の残り日数

<details><summary>ヒント1：考え方</summary>

「何か月続くか」は前もって分からないので、while 文が向いています。くり返す条件は「残りが 3日以上あるか」です。

</details>

<details><summary>ヒント2：手順</summary>

1. 残り日数（20）、1か月に使う日数（3）、何か月目か（0）の変数を用意する
2. while 文の条件を「残り日数 >= 1か月に使う日数」にする
3. くり返しの中で、残り日数を減らし、月を 1 増やし、表示する
4. くり返しが終わったら、「次の月」に足りなくなるので、`月 + 1` を表示する

</details>

<details><summary>ヒント3：コードの一部</summary>

```java
while (remaining >= perMonth) {
    remaining -= perMonth;
    month++;
    System.out.println(month + "か月目: 残り" + remaining + "日");
}
```

</details>

## ch01-09 処理をメソッドにまとめる

<details><summary>ヒント1：考え方</summary>

中身は、ch01-03〜ch01-07 ですでに書いた計算です。違うのは、値を **引数で受け取り**、結果を **return で返す** ことだけです。表示（`println`）はメソッドの中ではしません。

</details>

<details><summary>ヒント2：手順</summary>

1. まず `monthlySalary` だけ作り、自動チェックを実行して、そのテストだけ緑になることを確かめる
2. 次に `allowanceByYears` を作る。ch01-06 の if 文を、金額を変数に入れる代わりに `return 10000;` のように返す形に変える
3. 1つ作るたびにテストを実行する。**一度に全部作らない**
4. `average` は、すでに作った `total` を呼び出して使える

</details>

<details><summary>ヒント3：コードの一部</summary>

```java
public static String formatMinutes(int minutes) {
    return minutes / 60 + "時間" + minutes % 60 + "分";
}
```

テストで「メソッドがありません」と表示される場合は、メソッド名のつづり、引数の型（`int` か `int[]` か `String` か）、`public static` が付いているかを確かめてください。

</details>

## ch01-10 まとめ課題：給与明細

<details><summary>ヒント1：考え方</summary>

計算はすべて ch01-09 のメソッドでできます。このクラスですることは、「データを変数に入れる → メソッドで計算する → 決まった形で表示する」の3つだけです。

</details>

<details><summary>ヒント2：手順</summary>

1. 表のデータを、変数（勤務時間は配列）に入れる
2. `PayrollMethods.allowanceByYears(years)` のように、クラス名を付けてメソッドを呼び、勤続手当・役職手当・残業時間を求める
3. 残業代と総支給額を計算する
4. 完了条件の形どおりに表示する（記号や空白も1文字ずつ同じにする）

</details>

<details><summary>ヒント3：コードの一部</summary>

```java
int[] weeklyHours = {42, 45, 38, 40};
int overtimeHours = PayrollMethods.overtimeHours(weeklyHours);
int overtimePay = overtimeHours * overtimeRate;
```

自動チェックで「表示が違います」となったら、「Click to see difference」で1文字ずつ見比べてください。`:` の後ろの半角スペースや、`=` の数の違いがよくある原因です。

</details>

## ch01-11 シフト表（発展）

<details><summary>ヒント1：考え方</summary>

外側の for 文で社員を1人ずつ、内側の for 文で曜日を1日ずつ見ます。社員ごとに出勤日数を数え直すので、日数の変数は **外側のくり返しの中で** 0 に戻します。

</details>

<details><summary>ヒント2：コードの一部</summary>

```java
for (int i = 0; i < shifts.length; i++) {
    int workDays = 0;
    for (int j = 0; j < shifts[i].length; j++) {
        // ここで workDays を増やす
    }
    // ここで表示する
}
```

</details>
