# 付録A：古いバージョンの Spring のコードを読む

想定時間：2時間（Ch5 の 06 で「1. 見分け方」だけ読み、残りは必要になったときに読む）

この教材のアプリは **Spring Boot 4.1・Java 21** で作っています。一方、現場の既存のシステムや、インターネットの記事には、古いバージョンのコードがたくさんあります。この付録は、古いコードを見たときに **「これは古い書き方で、今のアプリでは何に当たるか」** を判断できるようにするためのものです。

古い書き方を、このアプリで **書く必要はありません**。読めれば十分です。

---

## 1. 見分け方

コードを見て、次のどれかがあれば、古いバージョンのコードです。

| 見かけるもの | 意味 |
|---|---|
| `import javax.persistence.…`、`import javax.validation.…`、`import javax.servlet.…` | Spring Boot **2.x 以前**（2022年まで） |
| `extends WebSecurityConfigurerAdapter` | Spring Boot **2.x 以前**（Spring Security 5 まで） |
| `.antMatchers(…)`、`.and()` でつなぐ設定 | Spring Boot **2.x 以前** |
| `@RunWith(SpringRunner.class)`、`import org.junit.Test;` | JUnit 4（Spring Boot **2.x 以前**） |
| テストの `@MockBean` | Spring Boot **3.3 以前**（3.4 で非推奨、4.0 で削除） |
| `spring-boot-starter-web`（pom.xml） | Spring Boot **3.x 以前**（4.0 で `spring-boot-starter-webmvc` に名前が変わった） |
| `import com.fasterxml.jackson.databind.ObjectMapper;` | Spring Boot **3.x 以前**（4.0 から Jackson 3 の `tools.jackson.databind`） |

バージョンは、`pom.xml` の `<parent>` の `<version>` を見れば分かります。

```xml
<parent>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-parent</artifactId>
    <version>2.7.18</version>   ← これなら 2.x
</parent>
```

> 検索で見つけた記事も、まず **いつ書かれた記事か、どのバージョンの話か** を確かめます。困ったら、公式のドキュメント（https://docs.spring.io/spring-boot/ ）を見るのが確実です。

## 2. javax と jakarta

Spring Boot 3.0（2022年11月）で、Java の標準の部品のパッケージ名が、`javax` から `jakarta` に変わりました。**中身はほぼ同じで、名前だけが変わった** ものです。

| 古い（2.x 以前） | 今（3.0 以降） |
|---|---|
| `javax.persistence.Entity` | `jakarta.persistence.Entity` |
| `javax.persistence.Id` | `jakarta.persistence.Id` |
| `javax.validation.Valid` | `jakarta.validation.Valid` |
| `javax.validation.constraints.NotBlank` | `jakarta.validation.constraints.NotBlank` |
| `javax.servlet.http.HttpServletRequest` | `jakarta.servlet.http.HttpServletRequest` |

古い記事のコードをこのアプリに貼ると、`Cannot resolve symbol 'persistence'` のようなエラーになります。`javax` を `jakarta` に読み替えてください。

> `javax.sql.DataSource` や `javax.crypto` のように、Java 本体の部品で `javax` のままのものもあります。変わったのは、Jakarta EE（旧 Java EE）と呼ばれる部品だけです。

## 3. DI の書き方

### フィールドインジェクション

```java
@Service
public class EmployeeService {

    @Autowired                               // フィールドに直接入れてもらう
    private EmployeeRepository employeeRepository;
}
```

古いコードでよく見かけます。動きは、このアプリのコンストラクタインジェクションと同じです（Spring が Bean を入れてくれる）。

今は、コンストラクタインジェクションが勧められています。

- `final` にできるので、後から別のものに差し替えられない
- テストで、`new EmployeeService(偽物の Repository)` のように、自分で部品を渡して作れる
- 部品が多すぎる（コンストラクタの引数が長い）と、クラスが大きくなりすぎていることに気づける

### コンストラクタに @Autowired

```java
@Autowired
public EmployeeService(EmployeeRepository employeeRepository) { ... }
```

コンストラクタが1つだけなら、`@Autowired` は書かなくても同じ意味です（Spring 4.3 以降）。古いコードでは、書いてあることがあります。

## 4. Controller の書き方

### ResponseEntity を毎回返す

```java
@GetMapping("/{id}")
public ResponseEntity<EmployeeResponse> detail(@PathVariable Long id) {
    return ResponseEntity.ok(employeeService.findById(id));
}

@PostMapping
public ResponseEntity<EmployeeResponse> create(@RequestBody @Valid EmployeeForm form) {
    return ResponseEntity.status(HttpStatus.CREATED).body(employeeService.create(form));
}
```

古い書き方というより、**チームの好み** です。このアプリでは、戻り値をそのまま返し、ステータスコードは `@ResponseStatus` で指定しています。どちらも同じ結果になります。

### Controller の中で try-catch する

```java
@GetMapping("/{id}")
public ResponseEntity<?> detail(@PathVariable Long id) {
    try {
        return ResponseEntity.ok(employeeService.findById(id));
    } catch (ResourceNotFoundException e) {
        return ResponseEntity.status(404).body(e.getMessage());
    }
}
```

エラーの返し方が Controller ごとにばらばらになりやすい書き方です。このアプリでは、`@RestControllerAdvice` でまとめて扱っています（Ch5 の 05）。

### @RequestMapping(method = …)

```java
@RequestMapping(value = "/{id}", method = RequestMethod.GET)
```

`@GetMapping("/{id}")` と同じ意味です（`@GetMapping` は Spring 4.3 から）。

## 5. Spring Security の設定（Ch7 の後に読む）

Ch7 で、ログインと権限の設定（`SecurityConfig`）を書きます。古いコードの設定は、見た目がかなり違います。

### 古い：WebSecurityConfigurerAdapter を継承する

```java
@Configuration
@EnableWebSecurity
public class SecurityConfig extends WebSecurityConfigurerAdapter {

    @Override
    protected void configure(HttpSecurity http) throws Exception {
        http
            .authorizeRequests()
                .antMatchers("/api/login").permitAll()
                .antMatchers(HttpMethod.POST, "/api/departments/**").hasRole("ADMIN")
                .anyRequest().authenticated()
                .and()
            .formLogin()
                .loginProcessingUrl("/api/login")
                .and()
            .csrf().disable();
    }
}
```

### 今：SecurityFilterChain の Bean を返す

```java
@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/api/login").permitAll()
                .requestMatchers(HttpMethod.POST, "/api/departments/**").hasRole("ADMIN")
                .anyRequest().authenticated())
            .formLogin(form -> form.loginProcessingUrl("/api/login"));
        return http.build();
    }
}
```

| 古い | 今 |
|---|---|
| `extends WebSecurityConfigurerAdapter` ＋ `configure` を上書き | `SecurityFilterChain` を返す `@Bean` |
| `authorizeRequests()` | `authorizeHttpRequests(…)` |
| `antMatchers(…)` / `mvcMatchers(…)` | `requestMatchers(…)` |
| `.and()` でつなぐ | ラムダ式（`auth -> auth…`）で項目ごとに書く |
| `.csrf().disable()` | `.csrf(csrf -> csrf.disable())`（このアプリでは無効にしない） |

> 古いコードでは `.csrf().disable()` がよく書かれていますが、**意味を理解しないまま真似しない** でください。CSRF という攻撃への守りを外す設定です（Ch7 で学びます）。

## 6. テストの書き方（Ch8 の後に読む）

### JUnit 4

```java
@RunWith(SpringRunner.class)
@WebMvcTest(EmployeeController.class)
public class EmployeeControllerTest {

    @Test                                   // import org.junit.Test;（JUnit 4）
    public void list() throws Exception { ... }
}
```

| JUnit 4 | JUnit 5（このアプリ） |
|---|---|
| `import org.junit.Test;` | `import org.junit.jupiter.api.Test;` |
| `@RunWith(SpringRunner.class)` | 不要（`@WebMvcTest` などに含まれる） |
| `@Before` / `@After` | `@BeforeEach` / `@AfterEach` |
| `public` が必要 | クラス・メソッドとも `public` は不要 |
| `@Test(expected = …)` | `assertThrows(…)` |

### @MockBean と @MockitoBean

```java
@MockBean                                    // Spring Boot 3.3 以前
private EmployeeService employeeService;

@MockitoBean                                 // Spring Boot 3.4 以降（このアプリ）
private EmployeeService employeeService;
```

意味は同じです（Spring の Bean を偽物に置き換える）。4.0 で `@MockBean` は削除されたので、このアプリで使うとコンパイルエラーになります。

### テスト用のクラスのパッケージ

Spring Boot 4.0 で、テスト用のクラスのパッケージが変わりました。

| クラス | 3.x 以前 | 4.0 以降（このアプリ） |
|---|---|---|
| `@WebMvcTest` | `org.springframework.boot.test.autoconfigure.web.servlet` | `org.springframework.boot.webmvc.test.autoconfigure` |
| `@AutoConfigureMockMvc` | 同上 | 同上 |
| `@MockitoBean` | — | `org.springframework.test.context.bean.override.mockito` |

古い記事の `import` をそのまま使うと、`Cannot resolve symbol` になります。IntelliJ で `Alt + Enter` を押すと、正しい `import` を選べます。

## 7. pom.xml の starter の名前

Spring Boot 4.0 で、starter が細かく分かれ、名前が変わったものがあります。

| 3.x 以前 | 4.0 以降（このアプリ） | 用途 |
|---|---|---|
| `spring-boot-starter-web` | `spring-boot-starter-webmvc` | Web（Controller と JSON） |
| `spring-boot-starter-test`（何でも入り） | `spring-boot-starter-webmvc-test` など、用途ごと | テスト |

## 8. このほか見かけるもの

| 見かけるもの | 意味 | このアプリでは |
|---|---|---|
| `application.properties`（`spring.datasource.url=…`） | 設定ファイルの別の書き方。中身は YAML と同じ | `application.yml` |
| `RestTemplate` | ほかのサーバーの API を呼ぶ部品（古い） | 使わない（今なら `RestClient`） |
| `@Data`・`@Getter` など | Lombok（Ch5 の 06） | 使わない |
| Entity をそのまま返す Controller | DTO を使わない書き方 | DTO（Response）に詰め替える（Ch5 の 03） |
| Thymeleaf（`templates/*.html`、`th:text`） | サーバーで HTML を作る方式 | 画面は HTML・JavaScript で、API は JSON を返す |
| MyBatis（`@Mapper`、SQL を書いた XML） | JPA ではなく SQL を書く方式 | [付録B](b-mybatis.md) で読む |
