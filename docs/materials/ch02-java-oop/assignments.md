# Ch2 課題

## 課題の一覧

| ID | 区分 | 課題 | テーマ | 所要時間 | 難易度 | 自動チェック |
|---|---|---|---|---|---|---|
| ch02-01 | 基礎 | 社員クラスを作る | 01 | 30分 | ★ | なし |
| ch02-02 | 必須 | 社員と部署のクラス | 02 | 60分 | ★★ | あり |
| ch02-03 | 必須 | 正社員と契約社員（継承） | 03 | 60分 | ★★ | あり |
| ch02-04 | 必須 | 経費申請と休暇申請（interface） | 04 | 60分 | ★★ | あり |
| ch02-05 | 必須 | 社員の支給額一覧（多態性） | 05 | 45分 | ★★ | あり |
| ch02-06 | 必須 | 社員名簿（List・Map・enum） | 06 | 120分 | ★★★ | あり |
| ch02-07 | 必須 | 不正な値を受け付けない（例外） | 07 | 60分 | ★★ | あり |
| ch02-08 | 必須 | Optional・日付・絞り込み | 08 | 90分 | ★★★ | あり |
| ch02-09 | 必須 | **Java 総合課題：社員管理レポート** | 01〜08 | 180分 | ★★★ | あり |
| ch02-10 | 発展 | 独自の例外クラス | 07 | 45分 | ★★ | なし |
| ch02-11 | 発展 | 抽象クラスに作り直す | 03 | 45分 | ★★★ | なし |

- 課題のクラスは、パッケージ `bootcamp.ch02` に、**課題文のとおりのクラス名・メソッド名・引数の型** で作ります（自動チェックが名前と型で探します）
- **ch02-02 で作ったクラスを、後の課題でも使い続けます。** 新しい課題のたびにクラスを作り直すのではなく、同じクラスに追加・修正していきます
- 自動チェックは `src/test/java/bootcamp/ch02` にあります。使い方は [Ch1 と同じ](../ch01-java-basics/assignments.md#自動チェックテストの使い方) です
- 後の課題で前のクラスを直したら、**前の課題の自動チェックも実行し直して**、緑のままか確かめてください（現場では「回帰テスト」と呼びます）

---

## ch02-01 社員クラスを作る【基礎】

| 項目 | 内容 |
|---|---|
| 所要時間・難易度 | 30分 ／ ★ |
| 使う知識 | クラス、フィールド、メソッド、new |
| 場所 | `bootcamp.ch02.exercise`（自動チェックなし） |

01 のサンプル 1-A・1-B と演習 1-1・1-2 を終わらせ、社員3人の自己紹介・年収・高収入かどうかを表示してください。

**完了条件**：3人分が表示され、コミットしてある。

## ch02-02 社員と部署のクラス【必須】

| 項目 | 内容 |
|---|---|
| 所要時間・難易度 | 60分 ／ ★★ |
| 使う知識 | コンストラクタ、private、final、getter、this |
| クラス | `bootcamp.ch02.Department`、`bootcamp.ch02.Employee` |

次の2つのクラスを作ってください。**フィールドはすべて private** にします。

**Department（部署）**

| 作るもの | 内容 |
|---|---|
| フィールド | 部署コード `code`（String）、部署名 `name`（String） |
| コンストラクタ | `public Department(String code, String name)` |
| メソッド | `getCode()`、`getName()` |

**Employee（社員）**

| 作るもの | 内容 |
|---|---|
| フィールド | 社員番号 `employeeId`（String）、氏名 `name`（String）、部署 `department`（**Department**）、基本給 `baseSalary`（int） |
| コンストラクタ | `public Employee(String employeeId, String name, Department department, int baseSalary)` |
| getter | `getEmployeeId()`、`getName()`、`getDepartment()`、`getBaseSalary()` |
| `public int calculateMonthlyPay()` | 月の支給額を返す。Employee では基本給そのもの |
| `public String getEmploymentType()` | 雇用区分を返す。Employee では `"社員"` |
| `public String introduce()` | `"E001 山田 太郎（人事部）"` の形の文字列を返す（括弧は全角） |

**完了条件**：`Ch0202EmployeeTest` がすべて緑になる。

## ch02-03 正社員と契約社員（継承）【必須】

| 項目 | 内容 |
|---|---|
| 所要時間・難易度 | 60分 ／ ★★ |
| 使う知識 | extends、super、@Override |
| クラス | `bootcamp.ch02.FullTimeEmployee`、`bootcamp.ch02.ContractEmployee` |
| 参考にするコード | ch02-02 の Employee、Ch1 の ch01-09（勤続手当の計算） |

`Employee` を継承した2つのクラスを作ってください。フィールドは private にします。

| | FullTimeEmployee（正社員） | ContractEmployee（契約社員） |
|---|---|---|
| コンストラクタ | `(String employeeId, String name, Department department, int baseSalary, int years)` | `(String employeeId, String name, Department department, int baseSalary, int overtimeHours)` |
| 追加の getter | `getYears()` | `getOvertimeHours()` |
| `calculateMonthlyPay()` | 基本給 ＋ 勤続手当（10年以上 30000円、5年以上 10000円、それ以外 0円） | 基本給 ＋ 残業時間 × 1800円 |
| `getEmploymentType()` | `"正社員"` | `"契約社員"` |

`introduce()` は Employee のものをそのまま使います（子クラスに書き直さない）。

**完了条件**：`Ch0203InheritanceTest` がすべて緑になり、`Ch0202EmployeeTest` も緑のまま。

## ch02-04 経費申請と休暇申請（interface）【必須】

| 項目 | 内容 |
|---|---|
| 所要時間・難易度 | 60分 ／ ★★ |
| 使う知識 | interface、implements、多態性 |
| クラス | `bootcamp.ch02.Request`（interface）、`ExpenseRequest`、`LeaveRequest`、`RequestCounter` |

**Request（interface）** に、次の3つのメソッドを宣言してください。

| メソッド | 意味 |
|---|---|
| `String getApplicantName()` | 申請者の名前 |
| `boolean requiresManagerApproval()` | 上長の承認が必要か |
| `String summary()` | 一覧に表示する1行の説明 |

**実装するクラス**

| | ExpenseRequest（経費申請） | LeaveRequest（休暇申請） |
|---|---|---|
| コンストラクタ | `(String applicantName, String purpose, int amount)` | `(String applicantName, int days)` |
| 追加の getter | `getAmount()` | `getDays()` |
| `requiresManagerApproval()` | 金額が **30000円以上** なら true | 日数が **3日以上** なら true |
| `summary()` | `"経費申請: 交通費 12000円（山田 太郎）"` | `"休暇申請: 2日（佐藤 花子）"` |

**RequestCounter**：`public static int countRequiringApproval(Request[] requests)` を作り、承認が必要な申請の数を返してください。**経費か休暇かを if で調べずに** 書くこと。

**完了条件**：`Ch0204RequestTest` がすべて緑になる。

## ch02-05 社員の支給額一覧（多態性）【必須】

| 項目 | 内容 |
|---|---|
| 所要時間・難易度 | 45分 ／ ★★ |
| 使う知識 | 親クラスの型の配列、多態性、複数クラスの組み合わせ |
| クラス | `bootcamp.ch02.CompanyReport`（main を持つ） |

次の部署と社員を作り、`Employee[]` の配列に入れて、1人ずつ表示したあと合計を表示してください。
for 文の中で、正社員か契約社員かを **if で調べない** こと。

| 部署 | 社員 |
|---|---|
| D01 人事部 | 正社員 E001 山田 太郎、基本給 280000円、勤続 7年 |
| D02 開発部 | 契約社員 E002 佐藤 花子、基本給 250000円、残業 10時間 |
| D02 開発部 | 正社員 E003 鈴木 一郎、基本給 320000円、勤続 12年 |

**完了条件**：次のとおり表示される。

```
E001 山田 太郎（人事部） 正社員 290000円
E002 佐藤 花子（開発部） 契約社員 268000円
E003 鈴木 一郎（開発部） 正社員 350000円
支給額の合計: 908000円
```

## ch02-06 社員名簿（List・Map・enum）【必須】

| 項目 | 内容 |
|---|---|
| 所要時間・難易度 | 120分 ／ ★★★ |
| 使う知識 | List、Map、拡張 for 文、enum |
| クラス | `bootcamp.ch02.RequestStatus`（enum）、`bootcamp.ch02.EmployeeDirectory` |

**RequestStatus（enum）**：申請の状態を表します。`getLabel()` で日本語の表示名を返してください。

| 値 | 表示名 |
|---|---|
| `APPLIED` | 申請中 |
| `APPROVED` | 承認済み |
| `REJECTED` | 却下 |

**EmployeeDirectory（社員名簿）**：社員を `List<Employee>` で管理するクラスです。List のフィールドは private にします。

| メソッド | 内容 |
|---|---|
| `public void add(Employee employee)` | 社員を追加する |
| `public int size()` | 登録されている人数を返す |
| `public List<Employee> findAll()` | 全員を **登録した順に** 返す。返した List を呼び出した側が変更しても、名簿の中身は変わらないようにする（ヒント：新しい List にコピーして返す） |
| `public Employee findById(String employeeId)` | 社員番号で探す。いなければ `null` を返す |
| `public List<Employee> findByDepartmentName(String departmentName)` | 部署名が一致する社員を、登録した順に返す。いなければ **空の List** を返す（null ではない） |
| `public Map<String, Integer> countByDepartmentName()` | 部署名 → 人数 の Map を返す |

**完了条件**：`Ch0206CollectionTest` がすべて緑になる。

## ch02-07 不正な値を受け付けない（例外）【必須】

| 項目 | 内容 |
|---|---|
| 所要時間・難易度 | 60分 ／ ★★ |
| 使う知識 | throw、IllegalArgumentException |
| クラス | ch02-02 の `Employee`、ch02-06 の `EmployeeDirectory` を修正する |

次の場合に `IllegalArgumentException` を投げるようにしてください。**メッセージは表のとおり** にします。

| 場所 | 条件 | メッセージ |
|---|---|---|
| Employee のコンストラクタ | 氏名が null または空（空白だけも含む） | `氏名は必須です` |
| Employee のコンストラクタ | 基本給がマイナス | `基本給は0以上にしてください` |
| EmployeeDirectory の add | 同じ社員番号の社員がすでに登録されている | `社員番号 E001 はすでに登録されています`（E001 の部分は実際の社員番号） |

- 例外になったときは、名簿に追加しないこと
- 修正したら、ch02-02〜ch02-06 の自動チェックも緑のままか確かめること

**完了条件**：`Ch0207ExceptionTest` がすべて緑になり、それまでの課題のテストも緑のまま。

## ch02-08 Optional・日付・絞り込み【必須】

| 項目 | 内容 |
|---|---|
| 所要時間・難易度 | 90分 ／ ★★★ |
| 使う知識 | Optional、LocalDate、（推奨）Stream |
| クラス | `EmployeeDirectory` に追加、`bootcamp.ch02.LeaveCalculator` を新規作成 |

**EmployeeDirectory に追加するメソッド**

| メソッド | 内容 |
|---|---|
| `public Optional<Employee> findOptionalById(String employeeId)` | 社員番号で探す。いなければ空の Optional を返す |
| `public List<String> namesWithPayAtLeast(int amount)` | 支給額（`calculateMonthlyPay()`）が amount 以上の社員の **名前** を、登録した順に返す。for 文でも Stream でもよい |

**LeaveCalculator**

| メソッド | 内容 |
|---|---|
| `public static long countDays(LocalDate start, LocalDate end)` | 休暇の日数を返す。**開始日と終了日の両方を含めて** 数える（10/26〜10/30 なら 5日） |
| `public static boolean isBusinessDay(LocalDate date)` | 平日（月〜金）なら true、土日なら false を返す（祝日は考えなくてよい） |

**完了条件**：`Ch0208OptionalAndDateTest` がすべて緑になる。

## ch02-09 Java 総合課題：社員管理レポート【必須】

| 項目 | 内容 |
|---|---|
| 所要時間・難易度 | 180分 ／ ★★★ |
| 使う知識 | Ch1・Ch2 のすべて |
| クラス | `bootcamp.ch02.EmployeeConsoleApp`（main を持つ） |
| 参考にするコード | ch02-05 の CompanyReport、ch02-06〜08 の EmployeeDirectory |

これまでに作ったクラスを使って、社員管理のレポートを表示するプログラムを作ってください。

**データ**

| 部署 | 社員 |
|---|---|
| D01 人事部 | 正社員 E001 山田 太郎、基本給 280000円、勤続 7年 |
| D02 開発部 | 契約社員 E002 佐藤 花子、基本給 250000円、残業 10時間 |
| D02 開発部 | 正社員 E003 鈴木 一郎、基本給 320000円、勤続 12年 |
| D01 人事部 | 正社員 E004 高橋 美咲、基本給 300000円、勤続 3年 |

| 申請 |
|---|
| 経費申請：山田 太郎、交通費、12000円 |
| 経費申請：鈴木 一郎、出張費、85000円 |
| 休暇申請：佐藤 花子、2日 |
| 休暇申請：高橋 美咲、5日 |

**条件**

- 社員は `EmployeeDirectory` に登録し、一覧は `findAll()` で取り出す
- 部署別の人数は `countByDepartmentName()` を使う。ただし、表示の順番は **人事部 → 開発部** にする（HashMap の順番に頼らない）
- 申請は `List<Request>` に入れ、承認が必要なものだけを表示する

**完了条件**：次のとおり表示される。

```
===== 社員一覧 =====
E001 山田 太郎（人事部） 正社員 290000円
E002 佐藤 花子（開発部） 契約社員 268000円
E003 鈴木 一郎（開発部） 正社員 350000円
E004 高橋 美咲（人事部） 正社員 300000円
===== 部署別の人数 =====
人事部: 2人
開発部: 2人
===== 上長の承認が必要な申請 =====
経費申請: 出張費 85000円（鈴木 一郎）
休暇申請: 5日（高橋 美咲）
```

週次レビュー（チェックポイント1）では、このプログラムを使って説明してもらいます（[09 復習日](09-review-day.md#週次レビューで説明すること)）。

---

## ch02-10 独自の例外クラス【発展】

| 項目 | 内容 |
|---|---|
| 所要時間・難易度 | 45分 ／ ★★ |
| 使う知識 | 継承、例外 |
| クラス | `bootcamp.ch02.EmployeeNotFoundException`、`EmployeeDirectory` に追加 |

`RuntimeException` を継承した `EmployeeNotFoundException` を作り、`EmployeeDirectory` に `public Employee findByIdOrThrow(String employeeId)`（見つからなければこの例外を投げる）を追加してください。メッセージは `社員番号 E999 の社員は見つかりません` とします。

Spring Boot（Ch5〜6）では、このような独自の例外を「共通の例外処理」で受け取り、HTTP の 404 として返す形をよく使います。

**完了条件**：main で存在する社員と存在しない社員を探し、後者で例外のメッセージが表示される。

## ch02-11 抽象クラスに作り直す【発展】

| 項目 | 内容 |
|---|---|
| 所要時間・難易度 | 45分 ／ ★★★ |
| 使う知識 | abstract |
| 場所 | `bootcamp.ch02.exercise`（課題の Employee は変えないこと。自動チェックが壊れるため） |

ch02-02・ch02-03 のクラスを `exercise` パッケージにコピーし、`Employee` を抽象クラス、`calculateMonthlyPay()` と `getEmploymentType()` を抽象メソッドに作り直してください。
作り直す前と後で、何が良くなり、何が不便になったかを日報に書いてください。

**完了条件**：作り直したクラスで ch02-05 と同じ表示ができる。良くなった点・不便になった点を日報に書いた。
