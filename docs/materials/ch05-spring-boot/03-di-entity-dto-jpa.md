# 03 DI・Entity・DTO・JPA（11/19）

## このテーマの目標

- DI（コンストラクタインジェクション）が何をしているかを説明できる
- Entity とテーブルの対応を読める
- Entity と DTO（Form・Response）を分ける理由を説明できる
- Spring Data JPA のメソッド名から、実行される SQL を読める
- application.yml の設定を読める

---

## 1. DI：部品を Spring が渡してくれる

`EmployeeController` は `EmployeeService` を使いますが、`new EmployeeService(...)` はどこにも書いてありません。

```java
@RestController
public class EmployeeController {

    private final EmployeeService employeeService;

    // Spring が、自分で作った EmployeeService を、ここに渡してくれる
    public EmployeeController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }
}
```

Spring は起動するときに、次のことをしています。

1. `@RestController`・`@Service`・`@Repository`・`@Configuration` などが付いたクラスを探す
2. それらのインスタンスを **1つずつ** 作る。Spring が作って管理するインスタンスを **Bean**（ビーン）と呼ぶ
3. コンストラクタの引数に必要な Bean を、**自動で渡す**

これを **DI（Dependency Injection：依存性の注入）** と呼びます。「使う部品（依存）を、自分で作らずに、外から渡して（注入して）もらう」という意味です。

```
Spring が作る順番（イメージ）

PasswordEncoder（AppConfig の @Bean）  EmployeeRepository（JPA が実装を作る）  DepartmentRepository
              └──────────────┬──────────────┴──────────────────┘
                             ▼
                     EmployeeService（3つを受け取る）
                             ▼
                     EmployeeController（EmployeeService を受け取る）
```

### なぜ自分で new しないのか

- `EmployeeService` を作るには、Repository 2つと PasswordEncoder が必要です。それぞれを作るのにも、また別の部品が必要です。**組み立てを全部 Spring に任せられる** ので、自分のクラスは「何を使うか」をコンストラクタに書くだけで済みます
- テストのときに、本物の代わりに **偽物（Mock）を渡せる** ようになります（Ch8 で使います）

### 書き方の決まり

このアプリでは、**コンストラクタで受け取り、`private final` のフィールドに入れる** 書き方（コンストラクタインジェクション）にそろえています。

> 現場の古いコードでは、フィールドに `@Autowired` を付ける書き方（フィールドインジェクション）もよく見かけます。読めれば十分で、新しく書くときは使いません。[付録A](../appendix/a-older-spring-code.md) で紹介します。

### 演習 1-1（10分）

1. `EmployeeService` のコンストラクタは、何を受け取っていますか？ それぞれ、どのクラス（またはどこの `@Bean`）から来ていますか？
2. `config/AppConfig.java` を開いてください。`@Bean` が付いたメソッドは何を返していますか？ それは、どのクラスで使われていますか？

## 2. Entity：テーブルと対応するクラス

`entity/Employee.java` は、`employees` テーブルの1行に対応するクラスです。

| Java（Employee） | テーブル（employees） | 対応のさせ方 |
|---|---|---|
| `@Entity` `@Table(name = "employees")` | `employees` | クラスとテーブル |
| `@Id` `@GeneratedValue(...IDENTITY)` `Long id` | `id BIGINT AUTO_INCREMENT` | 主キー。値は DB が振る |
| `String employeeCode` | `employee_code VARCHAR(10)` | **名前は自動で変換される**（`employeeCode` → `employee_code`） |
| `@Enumerated(EnumType.STRING)` `Role role` | `role VARCHAR(20)` | enum を文字列（`'ADMIN'` など）で保存する |
| `@ManyToOne` `@JoinColumn(name = "department_id")` `Department department` | `department_id BIGINT`（外部キー） | 社員から、所属する部署のオブジェクトをたどれる |
| `LocalDate hiredOn` | `hired_on DATE` | 日付 |

- テーブルの `created_at`・`updated_at` は、Entity にありません。DB が自動で値を入れるので、Java から扱う必要がないためです
- `protected Employee() {}`（引数のないコンストラクタ）は、JPA が DB から読んだ値でインスタンスを作るために使います。アプリのコードからは使いません
- `@ManyToOne` は、Ch3 の JOIN を Java のオブジェクトで表したものです。Ch6 で詳しく扱います

> `application.yml` の `ddl-auto: validate` は、「起動するときに、Entity とテーブルが合っているかを確かめる」設定です。合っていないと、起動の時点でエラーになります（[errors.md](errors.md#schema-validation-missing-column)）。

## 3. DTO：API で受け取る形・返す形

社員の API では、Entity をそのまま受け取ったり返したりせず、**専用のクラス（DTO）に詰め替え** ています。

| クラス | 向き | 中身 |
|---|---|---|
| `EmployeeForm` | 受け取る（リクエストの JSON → Java） | 登録で入力する項目。`password`（入力されたそのもの）がある。入力チェックの決まり（`@NotBlank` など）を書く |
| `Employee`（Entity） | DB とのやり取り | `passwordHash`（ハッシュにした値）がある。部署は `Department` のオブジェクト |
| `EmployeeResponse` | 返す（Java → レスポンスの JSON） | 画面に必要な項目だけ。**パスワードは含めない**。部署は `departmentId` と `departmentName` |

### なぜ詰め替えるのか

- **返してはいけない項目を返さないため**：Entity をそのまま返すと、`passwordHash` まで JSON に入ってしまいます
- **画面に合わせた形にするため**：画面は部署名を表示したいので、`departmentName` を平らに持たせています
- **入力と保存で、項目が違うため**：入力はパスワードそのもの、保存はハッシュです。ID は入力させません

### POST /api/employees のデータの流れ

```
リクエストの JSON
{"employeeCode":"E028","name":"新井 未来","password":"password123","departmentId":2,…}
        │ Spring が変換（@RequestBody）
        ▼
EmployeeForm（employeeCode, name, password, departmentId, …）
        │ EmployeeService.create：重複を確かめ、部署を探し、パスワードをハッシュにする
        ▼
Employee（employeeCode, name, passwordHash, department, …）
        │ employeeRepository.save → INSERT
        ▼
EmployeeResponse.from(employee)（id, employeeCode, name, departmentId, departmentName, …）
        │ Spring が変換
        ▼
レスポンスの JSON（201）
{"id":28,"employeeCode":"E028","name":"新井 未来","departmentId":2,"departmentName":"開発部",…}
```

## 4. Spring Data JPA：メソッド名から SQL ができる

`EmployeeRepository` は interface で、中身を書いていません。

```java
public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    @EntityGraph(attributePaths = "department")
    List<Employee> findAllByOrderByEmployeeCodeAsc();

    @EntityGraph(attributePaths = "department")
    Optional<Employee> findWithDepartmentById(Long id);

    boolean existsByEmployeeCode(String employeeCode);
    ...
}
```

### JpaRepository からもらえるメソッド

`extends JpaRepository<Employee, Long>`（「Employee を扱う、主キーが Long の Repository」）と書くだけで、よく使うメソッドがそろいます。

| メソッド | すること |
|---|---|
| `findById(id)` | 主キーで1件探す（`Optional` で返る） |
| `findAll()` | 全件 |
| `save(entity)` | 登録（id がなければ INSERT）または更新 |
| `deleteById(id)` | 削除 |
| `count()` | 件数 |

### メソッド名の決まり

それ以外は、**決まった形の名前** を書くと、Spring Data JPA が名前を読んで SQL を作ります。

| メソッド名 | 意味 | WHERE・ORDER BY |
|---|---|---|
| `existsByEmployeeCode(code)` | 社員番号が一致する行があるか | `WHERE employee_code = ?` |
| `findByEmail(email)` | メールアドレスが一致する社員 | `WHERE email = ?` |
| `findAllByOrderByEmployeeCodeAsc()` | 全員を社員番号の昇順で | `ORDER BY employee_code` |
| `findByNameContaining(name)` | 氏名に name を含む | `WHERE name LIKE '%…%'` |
| `findByRoleAndDepartmentId(role, id)` | ロールと部署の両方が一致 | `WHERE role = ? AND department_id = ?` |

`find…By` の後ろに **項目名（フィールド名）** と **条件**（`Containing`・`And`・`OrderBy…Asc` など）をつなげます。項目名はテーブルのカラム名ではなく、**Entity のフィールド名** です。

`@EntityGraph(attributePaths = "department")` は、「社員と一緒に部署も JOIN して取ってくる」という指定です。付けないと、社員ごとに部署を取りに行く SQL が何回も実行されます（N+1 問題。Ch6 で扱います）。

### 実行される SQL を見る

JPA が作った SQL は、ログに出せます。`app\application-local.yml` の最後に次を足して、アプリを起動し直してください（このファイルは Git に入らないので、自分の PC でだけ有効になります）。

```yaml
logging:
  level:
    org.hibernate.SQL: debug
```

`GET /api/employees/3` を開くと、ログにこう出ます（見やすいように改行しています）。

```
org.hibernate.SQL : select e1_0.id,d1_0.id,d1_0.code,d1_0.name,e1_0.email,e1_0.employee_code,
                    e1_0.hired_on,e1_0.name,e1_0.password_hash,e1_0.role
                    from employees e1_0 left join departments d1_0 on d1_0.id=e1_0.department_id
                    where e1_0.id=?
```

`e1_0`・`d1_0` は、JPA が付けた別名（Ch3 の `e`・`d` と同じ）です。`?` の部分に、`3` が入って実行されます。

社員を登録すると、4つの SQL が順に実行されます。

```
select e1_0.id from employees e1_0 where e1_0.employee_code=? limit ?      ← existsByEmployeeCode
select e1_0.id from employees e1_0 where e1_0.email=? limit ?              ← existsByEmail
select d1_0.id,d1_0.code,d1_0.name from departments d1_0 where d1_0.id=?   ← departmentRepository.findById
insert into employees (department_id,email,employee_code,hired_on,name,password_hash,role) values (?,?,?,?,?,?,?)   ← save
```

### 演習 4-1（20分）

1. 上の4つの SQL が、`EmployeeService.create` のどの行から実行されているかを確かめてください
2. 社員の一覧（`GET /api/employees`）を開いたときの SQL をログで見て、`findAllByOrderByEmployeeCodeAsc` の名前のどの部分が、SQL のどこになったかを説明してください
3. 次のメソッド名から、どんな SQL ができると思いますか？（Repository に書かなくてかまいません）

   - `findByDepartmentIdOrderByHiredOnDesc(Long departmentId)`
   - `countByRole(Role role)`

## 5. application.yml

`src/main/resources/application.yml` は、アプリの設定です。

```yaml
spring:
  config:
    import: optional:file:./application-local.yml   # ① 自分で作った application-local.yml も読み込む
  datasource:
    url: jdbc:mysql://localhost:3306/shinsei        # ② どの DB につなぐか
    username: bootcamp                               #    パスワードは application-local.yml に書く
  sql:
    init:
      mode: always          # ③ 起動のたびに schema.sql・data.sql を実行する
  jpa:
    hibernate:
      ddl-auto: validate    # ④ Entity とテーブルが合っているかだけ確かめる
    open-in-view: false

logging:
  level:
    com.example.shinsei: DEBUG   # ⑤ このアプリのクラスのログは DEBUG 以上を出す
```

- YAML は、**インデント（半角スペース）で階層を表す** 書き方です。`spring:` の下の `datasource:` の下の `url:` は、`spring.datasource.url` という1つの設定になります
- 同じ設定が application.yml と application-local.yml の両方にあれば、application-local.yml のほうが使われます。**パスワードのように、人によって違う値や、Git に入れてはいけない値** を、application-local.yml に分けています

---

課題：[assignments.md](assignments.md) の **ch05-02** に取り組みましょう。

次へ：[04 小さな改修：社員の名前検索](04-name-search.md)
