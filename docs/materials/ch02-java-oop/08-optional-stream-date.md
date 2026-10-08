# 08 Optional・Stream・日付（11/5）

## このテーマの目標

- Optional を使ったコードを読み、「値がないかもしれない」ことを扱える
- Stream API のコード（`filter`・`map`・`toList` など）を読んで、何をしているか説明できる
- Stream で簡単な絞り込みを書ける（推奨）
- LocalDate / LocalDateTime で日付を扱える
- record を読める（推奨）

> このテーマは **「読める」ことが目標** です。現場のコードには Stream や Optional がたくさん出てきます。自分で書くときは、for 文で書いてもかまいません。

---

## 1. Optional

07 で、「探して、なければ null」という戻り値は、null チェックを忘れやすいと学びました。
**Optional** は、「**値が入っているかもしれないし、空かもしれない入れ物**」です。戻り値の型を見ただけで「見つからないことがある」と分かります。

### サンプル 8-A

```java
import java.util.Optional;

public Optional<Employee> findOptionalById(String employeeId) {
    for (Employee employee : employees) {
        if (employee.getEmployeeId().equals(employeeId)) {
            return Optional.of(employee);   // 見つかった：中身を入れて返す
        }
    }
    return Optional.empty();                // 見つからなかった：空で返す
}
```

```java
Optional<Employee> result = directory.findOptionalById("E001");

if (result.isPresent()) {                   // 中身があるか
    System.out.println(result.get().getName());
} else {
    System.out.println("見つかりません");
}
```

### よく見る書き方

| 書き方 | 意味 |
|---|---|
| `Optional.of(値)` / `Optional.empty()` | 中身のある / 空の Optional を作る |
| `Optional.ofNullable(値)` | 値が null なら空、そうでなければ中身ありの Optional を作る |
| `isPresent()` / `isEmpty()` | 中身があるか / 空か |
| `get()` | 中身を取り出す（**空のときに呼ぶとエラー**） |
| `orElse(代わりの値)` | 中身があれば中身、空なら代わりの値 |
| `orElseThrow(() -> new 例外(...))` | 空なら例外を投げる |

```java
String name = directory.findOptionalById("E999")
        .map(Employee::getName)       // 中身があれば名前に変換
        .orElse("（該当なし）");       // 空なら代わりの値
```

> Spring Data JPA（Ch5）の `findById` は、`Optional` を返します。Ch5 で `orElseThrow` を何度も見ることになります。

### 演習 8-1（10分）

`exercise` パッケージで `Map<String, Employee>` を使い、社員番号で探して `Optional<Employee>` を返すメソッドを作ってください（ヒント：`Optional.ofNullable(map.get(id))`）。
見つかった場合と見つからない場合の両方で、`orElse` を使って名前を表示します。

## 2. Stream API（読めるようになる）

**Stream** は、List などのデータを「流れ作業」で処理する書き方です。

### サンプル 8-B：for 文と Stream の比較

「支給額が 300000円 以上の社員の名前の List を作る」処理を、2通りで書きます。

```java
// for 文で書いた場合
List<String> names = new ArrayList<>();
for (Employee employee : employees) {
    if (employee.calculateMonthlyPay() >= 300000) {
        names.add(employee.getName());
    }
}
```

```java
// Stream で書いた場合
List<String> names = employees.stream()
        .filter(employee -> employee.calculateMonthlyPay() >= 300000)
        .map(employee -> employee.getName())
        .toList();
```

### 読み方

| 行 | 意味 | for 文のどこにあたるか |
|---|---|---|
| `employees.stream()` | 社員を1人ずつ流す | `for (Employee employee : employees)` |
| `.filter(employee -> 条件)` | 条件に合うものだけ通す | `if (条件)` |
| `.map(employee -> 変換)` | 1つずつ別のものに変換する | `employee.getName()` |
| `.toList()` | 流れてきたものを List に集める | `names.add(...)` |

`employee -> employee.getName()` は **ラムダ式** といい、「`employee` を受け取って、`employee.getName()` を返す」小さなメソッドを、その場で書いたものです。
`Employee::getName` と書いても同じ意味です（**メソッド参照**）。

### よく見る Stream の操作

| 操作 | 意味 | 例 |
|---|---|---|
| `filter` | 絞り込む | `.filter(e -> e.getYears() >= 5)` |
| `map` | 変換する | `.map(Employee::getName)` |
| `toList()` | List に集める | |
| `count()` | 数を数える | `.filter(...).count()` |
| `mapToInt(...).sum()` | 合計する | `.mapToInt(Employee::calculateMonthlyPay).sum()` |
| `anyMatch` | 条件に合うものが1つでもあるか | `.anyMatch(Request::requiresManagerApproval)` |
| `sorted` | 並べ替える | `.sorted(Comparator.comparing(Employee::getName))` |
| `findFirst()` | 最初の1つを Optional で返す | `.filter(...).findFirst()` |

### 演習 8-2（15分）：Stream を読む

次のコードが何をしているか、日本語で説明を書いてください。そのあと、実行して確かめます。

```java
long count = requests.stream()
        .filter(Request::requiresManagerApproval)
        .count();

int total = employees.stream()
        .filter(e -> e.getDepartment().getName().equals("開発部"))
        .mapToInt(Employee::calculateMonthlyPay)
        .sum();

boolean hasHighEarner = employees.stream()
        .anyMatch(e -> e.calculateMonthlyPay() >= 350000);
```

### 演習 8-3（15分・推奨）：Stream で書く

06 の演習 6-2（支給額が 300000円 以上の社員を集める）を、Stream で書き直してください。

## 3. 日付と時刻

日付は、String や int ではなく、専用のクラスで扱います。申請日、休暇の期間、作成日時など、業務システムは日付だらけです。

| クラス | 表すもの | 例 |
|---|---|---|
| `LocalDate` | 日付 | 2026-11-05 |
| `LocalDateTime` | 日付と時刻 | 2026-11-05T09:30 |
| `LocalTime` | 時刻 | 09:30 |

### サンプル 8-C

```java
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

LocalDate today = LocalDate.now();                   // 今日
LocalDate start = LocalDate.of(2026, 12, 28);        // 2026年12月28日
LocalDate end = start.plusDays(3);                   // 3日後 → 2026-12-31

System.out.println(end);                             // 2026-12-31
System.out.println(start.isBefore(end));             // true
System.out.println(start.getDayOfWeek());            // MONDAY
System.out.println(ChronoUnit.DAYS.between(start, end));   // 3（終わりの日は含まない）

LocalDate parsed = LocalDate.parse("2026-10-15");    // 文字列から作る
LocalDateTime appliedAt = LocalDateTime.now();       // 申請日時など
```

| 書き方 | 意味 |
|---|---|
| `plusDays(n)` / `minusDays(n)` | n日後 / n日前（`plusMonths` なども） |
| `isBefore(日付)` / `isAfter(日付)` | より前か / より後か |
| `getDayOfWeek()` | 曜日（`DayOfWeek.SATURDAY` などの enum） |
| `ChronoUnit.DAYS.between(a, b)` | a から b までの日数（b は含まない） |

> ⚠️ `LocalDate` は変更できません（不変）。`start.plusDays(3);` だけ書いても `start` は変わりません。**戻り値を変数に入れる** 必要があります。

### 演習 8-4（15分）

1. 今日から 30日後の日付を表示してください
2. 2026-10-15（学習開始日）から 2026-12-31 までの日数を表示してください（両端の日を含めると何日か）
3. 2026年11月の平日（月〜金）の日数を、for 文と `getDayOfWeek()` で数えてください（祝日は考えなくてよい）

## 4. record（推奨・読めればよい）

getter しかない「値をまとめて運ぶだけのクラス」は、**record** で短く書けます。

```java
public record EmployeeSummary(String name, int pay) {
}
```

これだけで、コンストラクタ、`name()`・`pay()`（getter にあたる。`get` が付かない）などが自動で作られます。

```java
EmployeeSummary summary = new EmployeeSummary("山田 太郎", 290000);
System.out.println(summary.name());
```

Spring Boot の DTO（Ch5）で使われることがあります。見かけたら「値を運ぶだけのクラスだな」と読めれば十分です。

## 5. 練習問題

1. 次の for 文を、Stream で書き直してください（推奨）

   ```java
   int count = 0;
   for (Request request : requests) {
       if (request instanceof LeaveRequest) {
           count++;
       }
   }
   ```

2. 次のコードの問題点を説明してください

   ```java
   LocalDate deadline = LocalDate.of(2026, 11, 30);
   deadline.plusDays(7);
   System.out.println("延長後の締め切り: " + deadline);
   ```

3. 次のコードを実行するとどうなるか、理由とあわせて答えてください

   ```java
   Optional<Employee> result = Optional.empty();
   System.out.println(result.get().getName());
   ```

---

課題：[assignments.md](assignments.md) の **ch02-08** に取り組みましょう。

次へ：[09 復習日：Java 総合課題](09-review-day.md)
