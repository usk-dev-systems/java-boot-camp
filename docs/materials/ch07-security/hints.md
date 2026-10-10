# Ch7 課題のヒント

いきなり全部読まずに、詰まったところだけ1段ずつ開いてください。

## ch07-01

<details><summary>ヒント1：SecurityConfig を書いたのに、まだ「Please sign in」の画面が出る</summary>

- `@Configuration` と `@Bean` が付いているか
- `config` のパッケージ（`com.example.shinsei.config`）に置いているか
- アプリを起動し直したか

自分の SecurityFilterChain の Bean があれば、標準の設定（「Please sign in」の画面）は使われなくなります。

</details>

<details><summary>ヒント2：画面を開くと、ログインの画面に移らずに 401 の JSON が出る</summary>

`/*.html` などの画面の URL に、`permitAll()` が付いているか確かめてください。画面そのものは、ログインしなくても開けるようにします（画面の JavaScript が `/api/me` を呼び、401 ならログインの画面に移ります）。

</details>

<details><summary>ヒント3：ログインのボタンを押しても 403 になる</summary>

CSRF のトークンが送られていない可能性があります。`csrf(csrf -> csrf.spa())` を書いているか確かめてください。書いていないと、Spring Security の標準の CSRF 対策（Cookie ではなくセッションにトークンを置く方式）になり、画面の JavaScript がトークンを読めません。

</details>

<details><summary>ヒント4：/api/me の書き方</summary>

```java
@RestController
public class AuthController {

    private final EmployeeService employeeService;

    // コンストラクタで EmployeeService を受け取る

    @GetMapping("/api/me")
    public EmployeeResponse me(@AuthenticationPrincipal LoginUser loginUser) {
        return employeeService.findById(loginUser.getId());
    }
}
```

</details>

## ch07-02

<details><summary>ヒント1：鈴木さんでも部署を登録できてしまう</summary>

- 決まりの順番を確かめてください。`/api/**` の `authenticated()` より **上に**、ADMIN の決まりを書きます
- `HttpMethod.POST` の import は `org.springframework.http.HttpMethod` です
- 更新の URL（`/api/departments/5/update`）は、`/api/departments` には当てはまりません。`/api/departments/**` も書きます

</details>

<details><summary>ヒント2：決まりの例</summary>

```java
.requestMatchers(HttpMethod.POST, "/api/employees", "/api/departments", "/api/departments/**",
        "/api/request-types", "/api/request-types/**").hasRole("ADMIN")
.requestMatchers(HttpMethod.DELETE, "/api/departments/**", "/api/request-types/**").hasRole("ADMIN")
```

</details>

<details><summary>ヒント3：AccessDeniedException のメソッド</summary>

`handleNotFound` と同じ形です。`@ExceptionHandler(AccessDeniedException.class)` を付け、`HttpStatus.FORBIDDEN` と `ErrorResponse.of(403, e.getMessage())` を返します。import を `java.nio.file.AccessDeniedException` にしないよう注意します。

</details>

## ch07-03

<details><summary>ヒント：1 の観察の仕方</summary>

開発者ツールの Network タブで、**Preserve log**（ログを保持）にチェックを入れてから、ログインのボタンを押します。チェックがないと、画面が移ったときに記録が消えます。Fetch/XHR の絞り込みは外し、Doc（画面）のリクエストも見てください。

</details>
