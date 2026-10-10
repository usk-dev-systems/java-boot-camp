# 06 トランザクション・設定・Lombok（11/25）

## このテーマの目標

- `@Transactional` が何をしているかを説明できる
- 設定ファイルとプロファイルの考え方を説明できる
- Lombok を使ったコードを読み、同じ意味の Java のコードを思い浮かべられる
- 古いバージョンの Spring のコードを見たときに、付録A で調べられる

---

## 1. @Transactional

Ch3 で、`START TRANSACTION`・`COMMIT`・`ROLLBACK` を体験しました。「複数の SQL を、**全部成功するか、全部なかったことにするか** のどちらかにする」仕組みでした。

Spring では、メソッドに `@Transactional` を付けるだけで、これが行われます。

```java
@Service
@Transactional(readOnly = true)          // ① クラスに付けると、すべてのメソッドが「読み取りだけのトランザクション」になる
public class EmployeeService {

    public EmployeeResponse findById(Long id) { ... }   // ① が効く（読むだけ）

    @Transactional                        // ② 登録・更新・削除をするメソッドには、読み書きできるトランザクションを付け直す
    public EmployeeResponse create(EmployeeForm form) { ... }
}
```

`@Transactional` が付いたメソッドは、次のように動きます。

```
create を呼ぶ
  → START TRANSACTION（Spring が自動で）
  → メソッドの中身（SELECT・INSERT …）
  → 正常に終わった    → COMMIT（Spring が自動で）
  → 例外が投げられた → ROLLBACK（Spring が自動で）
```

- **例外（RuntimeException）が投げられると、ロールバックされます。** `ConflictException` などのこのアプリの例外も、`RuntimeException` を継承しています
- `readOnly = true` は「このメソッドでは書き込まない」という宣言です。DB やライブラリが、読み取りに向いた動き方をしてくれます
- トランザクションは **Service に付けます**。業務の1つの操作（「社員を登録する」）が、トランザクションの1つの単位になるためです

### 演習 1-1（30分）：ロールバックを体験する

1. `EmployeeService.create` の `employeeRepository.save(employee);` の **次の行** に、一時的に次の1行を足す

   ```java
   if (true) throw new IllegalStateException("ロールバックの実験");
   ```

2. アプリを起動して、社員を1人登録する（画面でも curl でもよい）。何が返ってきますか？
3. MySQL Workbench で、その社員が `employees` テーブルに入っているかを確かめる
4. 03 の SQL のログを出す設定をしていれば、ログで `insert into employees` が実行されているかも確かめる
5. 足した1行を消して、元に戻す（`git restore app/src/main/java/com/example/shinsei/service/EmployeeService.java` でも戻せる）

> INSERT は実行されたのに、テーブルには残っていないはずです。例外でロールバックされたからです。もし `create` に `@Transactional` が付いていなかったら、どうなると思いますか？

## 2. 設定とプロファイル

### 設定ファイルの役割

| ファイル | 置き場所 | 中身 | Git |
|---|---|---|---|
| `application.yml` | `src/main/resources` | 全員に共通の設定 | 入れる |
| `application-local.yml` | `app`（pom.xml と同じ場所） | 自分の PC だけの設定（DB のパスワード、SQL のログ） | **入れない** |

### プロファイル

現場のアプリは、**開発用の PC・テスト用のサーバー・本番のサーバー** など、いくつかの環境で動きます。DB の場所やログの量は、環境ごとに違います。

Spring Boot では、環境ごとの設定を **プロファイル** で切り替えます。

```
application.yml           全環境に共通
application-dev.yml       開発用（プロファイル dev のときだけ読まれる）
application-prod.yml      本番用（プロファイル prod のときだけ読まれる）
```

どのプロファイルで動かすかは、起動するときに指定します。

```powershell
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=dev"
```

本番の DB のパスワードのような秘密の値は、ファイルにも書かず、**環境変数** で渡すのが一般的です（例：`SPRING_DATASOURCE_PASSWORD`）。

> このアプリの `application-local.yml` は、プロファイルを指定しなくても読まれるように、`application.yml` の `spring.config.import` で読み込んでいます。学習中に、起動のたびにプロファイルを指定する手間を省くためです。

## 3. Lombok を読む

現場のコードでは、**Lombok** というライブラリがよく使われています。getter やコンストラクタなど、決まりきったコードを、アノテーション1つで自動で作ってくれるものです。

このアプリでは Lombok を使っていません（何が起きているかを、すべてコードで見えるようにするため）。**書けなくてよいので、読めるように** なっておきます。

### 同じ意味のコード

Lombok を使うと、`EmployeeService` の最初の部分はこう書けます。

```java
@Slf4j                       // ← private static final Logger log = LoggerFactory.getLogger(EmployeeService.class); と同じ
@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor     // ← final のフィールドをすべて受け取るコンストラクタを作る
public class EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final DepartmentRepository departmentRepository;
    private final PasswordEncoder passwordEncoder;

    // コンストラクタは書かない（@RequiredArgsConstructor が作る）
    ...
}
```

`Employee` は、こう書けます。

```java
@Entity
@Table(name = "employees")
@Getter                                              // ← すべてのフィールドの getter を作る
@NoArgsConstructor(access = AccessLevel.PROTECTED)   // ← protected Employee() {} を作る
public class Employee {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String employeeCode;
    ...
}
```

### よく見るアノテーション

| アノテーション | 自動で作るもの |
|---|---|
| `@Getter` / `@Setter` | getter / setter |
| `@RequiredArgsConstructor` | `final` のフィールドを受け取るコンストラクタ（DI でよく使う） |
| `@NoArgsConstructor` / `@AllArgsConstructor` | 引数なし / 全フィールドを受け取るコンストラクタ |
| `@Data` | getter・setter・`toString`・`equals`・`hashCode` などをまとめて |
| `@Builder` | `Employee.builder().name("山田").build()` のような作り方 |
| `@Slf4j` | `log` という名前の Logger |

> `@Data` を Entity に付けると、`toString` や `equals` が関連するオブジェクト（`department`）までたどって、思わぬ SQL が実行されたり、無限に呼び合ったりすることがあります。現場のコードで見かけたら、「注意が要る使い方」と覚えておきましょう。

### 演習 3-1（15分）

次の Lombok を使ったクラスについて、Lombok が作るメソッドとコンストラクタを、すべて書き出してください。

```java
@Getter
@RequiredArgsConstructor
public class DepartmentResponse {
    private final Long id;
    private final String code;
    private final String name;
}
```

## 4. 古いバージョンのコードを読む（付録A の紹介）

このアプリは Spring Boot 4.1 で作っています。一方、現場の既存のシステムは、もっと古いバージョン（2.x や 3.x）で作られていることがよくあります。また、インターネットで見つかる日本語の記事の多くも、古いバージョンのものです。

古いコードには、たとえば次のような違いがあります。

| 見かけるもの | このアプリでの書き方 |
|---|---|
| `import javax.persistence.Entity;` | `import jakarta.persistence.Entity;` |
| フィールドに `@Autowired` | コンストラクタで受け取る |
| テストの `@MockBean` | `@MockitoBean` |

検索で見つけたコードをそのまま使うと、**コンパイルエラーになったり、動かなかったりします**。困ったら [付録A：古いバージョンの Spring のコードを読む](../appendix/a-older-spring-code.md) を見てください。今日は、最初の「見分け方」の節だけ読んでおきます（20分）。

---

課題：[assignments.md](assignments.md) の **ch05-05** で、Ch5 のまとめをします。

これで Ch5 は終わりです。[checklist.md](checklist.md) で振り返りましょう。
