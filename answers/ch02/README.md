# Ch2 模範解答（講師用）

学習者には見せない資料です。

## 課題の模範解答

`src/main/java/bootcamp/ch02/` にあります。**ch02-02〜ch02-10 をすべて終えた最終形** です（例えば `Employee` には ch02-07 の入力チェックまで入っています）。途中の課題の時点の学習者のコードと比べるときは、その課題の範囲だけを見てください。

| 課題 | ファイル |
|---|---|
| ch02-02 | `Department.java`、`Employee.java` |
| ch02-03 | `FullTimeEmployee.java`、`ContractEmployee.java` |
| ch02-04 | `Request.java`、`ExpenseRequest.java`、`LeaveRequest.java`、`RequestCounter.java` |
| ch02-05 | `CompanyReport.java` |
| ch02-06 | `RequestStatus.java`、`EmployeeDirectory.java`（add・size・findAll・findById・findByDepartmentName・countByDepartmentName） |
| ch02-07 | `Employee.java` のコンストラクタ、`EmployeeDirectory.add` |
| ch02-08 | `EmployeeDirectory.java`（findOptionalById・namesWithPayAtLeast）、`LeaveCalculator.java` |
| ch02-09 | `EmployeeConsoleApp.java` |
| ch02-10（発展） | `EmployeeNotFoundException.java`、`EmployeeDirectory.findByIdOrThrow` |

`namesWithPayAtLeast` は Stream で書いています。学習者が for 文で書いていても問題ありません（Stream を書くのは推奨の範囲）。

### 動作確認の方法（制作環境）

```bash
cp -r learner-template/practice/java/. /tmp/check/
cp -r answers/ch01/src/. /tmp/check/src/
cp -r answers/ch02/src/. /tmp/check/src/
cd /tmp/check && mvn -q test   # Ch1・Ch2 あわせて42件すべて成功すること
```

## 演習・練習問題の答え

| 問題 | 答え・ポイント |
|---|---|
| 01 演習1-3 | `佐藤 花子` と表示される。`b = a` は同じインスタンスに名札をもう1枚付けただけ |
| 01 練習3 | `department` が null のまま `department.name` を使うので NullPointerException |
| 02 練習2 | ① フィールドが public で、外から何でも入れられる（カプセル化されていない） ② コンストラクタがなく、値の入れ忘れを防げない ③ `memberCount` を外から自由に変えられ、実際の人数と食い違う・マイナスにもできる |
| 03 練習2 | `super(...)` がコンストラクタの1行目にない（`call to super must be first statement in constructor`）。さらに、super を呼ぶ前に親のコンストラクタ（引数あり）を自動で呼べないため、それ自体もエラーになる |
| 03 練習3 | `method does not override or implement a method from a supertype` でコンパイルエラー。`@Override` がないと別の新しいメソッドとして作られ、親の計算がそのまま使われ続ける（間違いに気づけない） |
| 04 練習1 | Request を実装したすべてのクラス（ExpenseRequest・LeaveRequest・演習で作った PurchaseRequest）がコンパイルエラーになる |
| 04 練習3 | B が正しい。A：interface は new できない。C：いくつでも実装できる |
| 05 練習2 | 名前の配列と件数の配列を用意し、見つかった名前の位置の件数を増やす、など。06 の Map の方が簡単なことを実感させるのが狙い |
| 06 練習1 | 存在しない社員番号では `null` が返る |
| 06 練習3 | 空の List なので `get(0)` で IndexOutOfBoundsException（`Index 0 out of bounds for length 0`） |
| 07 練習1 | ① IndexOutOfBoundsException ② 要素が3つ（番号 0〜2）の List で、番号 3 を get した ③ `Payroll.java:18`（上から見て最初の自分のコード）。上の3行は Java の内部 |
| 07 練習2 | ① 例外を握りつぶしていて、失敗に誰も気づけない ② `Exception` で何でも受け取っており、想定外のエラー（NullPointerException など）まで隠してしまう。`NumberFormatException` に絞り、何が起きたかを表示する |
| 08 演習8-4 | ② 78日（両端を含む） ③ 21日 |
| 08 練習1 | `long count = requests.stream().filter(r -> r instanceof LeaveRequest).count();` |
| 08 練習2 | `plusDays` の戻り値を受け取っていない（LocalDate は不変）ため、`2026-11-30` のまま表示される。`deadline = deadline.plusDays(7);` |
| 08 練習3 | 空の Optional で `get()` を呼ぶので `NoSuchElementException: No value present` |
