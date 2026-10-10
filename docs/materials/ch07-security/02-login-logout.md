# 02 ログインとログアウト（12/3 午後）

## このテーマの目標

- SecurityFilterChain の Bean を書いて、ログイン・ログアウトの設定ができる
- 画面と API で、守る URL と通す URL を分けられる
- ログイン中の社員を返す API（`GET /api/me`）を作れる
- 開発者ツールで、セッションの Cookie を確かめられる

---

## 1. 仕様（F08）

| メソッド | パス | 内容 | 成功 | 失敗 |
|---|---|---|---|---|
| POST | `/api/login` | ログイン。**フォーム形式**（`username`＝メールアドレス、`password`） | 200 ＋ ログインした社員（`EmployeeResponse`） | 401・`メールアドレスまたはパスワードが違います` |
| POST | `/api/logout` | ログアウト | 204 | — |
| GET | `/api/me` | ログイン中の社員（`EmployeeResponse`） | 200 | 401・`ログインしてください` |

| 対象 | 決まり |
|---|---|
| 画面（`/`・`*.html`・`/css/**`・`/js/**`）と `/favicon.ico`・`/error` | ログインしなくても開ける（ログインの画面も、ここに含まれる） |
| `/api/**` | ログインしていないと 401（03 で、ロールごとの制限を足す） |
| それ以外の URL | すべて拒否 |
| ログインの画面 | 自分のアプリの `login.html` |

- 画面は、`/api/me` が 401 なら、自動でログインの画面に移るように作られています

Issue のタイトル：`ログイン・ログアウト・ログイン中の社員の取得（F08）`。ブランチ：`feature/{番号}-login`。

## 2. SecurityConfig を書く（120分）

`config/SecurityConfig.java` を新しく作ります。少しずつ書いて、そのたびに動きを確かめます。

### 手順1：骨組み

```java
package com.example.shinsei.config;

import com.example.shinsei.security.JsonAuthenticationHandlers;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, JsonAuthenticationHandlers handlers) throws Exception {
        http
                .authorizeHttpRequests(auth -> auth
                        // ここに、URL ごとの決まりを書く（手順2）
                );
        return http.build();
    }
}
```

| 部分 | 意味 |
|---|---|
| `@Configuration` と `@Bean` | `AppConfig` と同じ。このメソッドが返すものを Bean にする |
| `HttpSecurity http` | 設定を組み立てる道具。Spring が渡してくれる |
| `JsonAuthenticationHandlers handlers` | 配付の部品。`@Component` なので、Spring が渡してくれる（DI） |
| `http.build()` | 組み立てた設定を、SecurityFilterChain にして返す |

**自分で SecurityFilterChain の Bean を作ると、01 の 3 で見た「全部を守る」自動の設定は使われなくなります**。ここに書いたことだけが、決まりになります。

`auth -> auth…` は、Ch2 で読んだラムダ式です。「`auth` という設定の道具を受け取って、それに決まりを足していく」という書き方です（Spring Security の今の書き方。古い書き方は [付録A の 5](../appendix/a-older-spring-code.md#5-spring-security-の設定ch7-の後に読む)）。

### 手順2：URL ごとの決まり

```java
.authorizeHttpRequests(auth -> auth
        .requestMatchers("/", "/*.html", "/css/**", "/js/**", "/favicon.ico", "/error").permitAll()
        .requestMatchers("/api/**").authenticated()
        .anyRequest().denyAll())
```

| 書き方 | 意味 |
|---|---|
| `.requestMatchers("…")` | この形の URL について |
| `.permitAll()` | 誰でも（ログインしなくても）よい |
| `.authenticated()` | ログインしていればよい |
| `.denyAll()` | 誰もだめ |
| `.anyRequest()` | ここまでに当てはまらなかった、すべての URL |

| URL の書き方 | 当てはまるもの |
|---|---|
| `/*.html` | `/login.html`・`/employees.html` など（1階層だけ） |
| `/css/**` | `/css/` の下の、すべての階層 |

**決まりは上から順に調べられ、最初に当てはまったものが使われます**（03 で大事になります）。

> `/error` は、Spring Boot がエラーのときに使う URL です。ここを守ってしまうと、エラーの内容の代わりに 401 が返り、原因が分かりにくくなります。

### 手順3：ログイン・ログアウト・エラーの返し方

`authorizeHttpRequests(…)` の後ろに、続けて書きます。

```java
.formLogin(form -> form
        .loginPage("/login.html")                       // ① ログインの画面
        .loginProcessingUrl("/api/login")                // ② ログインのリクエストを受け付ける URL
        .successHandler(handlers.loginSuccess())         // ③ 成功したら、200 と社員の JSON
        .failureHandler(handlers.loginFailure())         // ④ 失敗したら、401 の JSON
        .permitAll())
.logout(logout -> logout
        .logoutUrl("/api/logout")                        // ⑤ ログアウトの URL
        .logoutSuccessHandler(handlers.logoutSuccess())) // ⑥ 成功したら 204
.exceptionHandling(exceptions -> exceptions
        .authenticationEntryPoint(handlers.unauthorized())   // ⑦ ログインしていない：401 の JSON
        .accessDeniedHandler(handlers.forbidden()))          // ⑧ 権限がない：403 の JSON
.csrf(csrf -> csrf.spa());                               // ⑨ CSRF 対策（03 で説明する）
```

- ②の `/api/login` は、**自分で Controller を作りません**。Spring Security のフィルターが受け付けて、`LoginUserDetailsService` で社員を探し、パスワードを照合します
- ⑤のログアウトも同じです。セッションを消して、⑥を呼びます
- ⑦⑧を書かないと、Spring Security の標準の動き（ログインの画面へのリダイレクトなど）になります

> ⑨の `csrf.spa()` を **書き忘れたり、`csrf.disable()` にしたりしないでください**。03 で説明する攻撃を防ぐための設定です。

## 3. ログイン中の社員を返す API（30分）

`GET /api/me` は、自分で Controller を作ります。`controller/AuthController.java` を作ってください。

ログイン中の社員（`LoginUser`）は、引数に `@AuthenticationPrincipal` を付けると受け取れます。

```java
@GetMapping("/api/me")
public EmployeeResponse me(@AuthenticationPrincipal LoginUser loginUser) {
    // loginUser.getId() で社員の ID が分かる。それを使って EmployeeResponse を返す
}
```

`LoginUser` をそのまま返さずに、`EmployeeResponse` を返します（`LoginUser` にはパスワードのハッシュが入っているため。Ch5 の 03 と同じ理由）。`EmployeeService` に、ID で社員を探して `EmployeeResponse` を返すメソッドがすでにあります。

> `/api/me` は `/api/**` に当てはまるので、ログインしていなければ、Controller が呼ばれる前に 401 になります。そのため、`loginUser` が `null` になることを心配しなくて済みます。

## 4. 確かめる（60分）

### 画面で

1. アプリを起動して、http://localhost:8080/ を開く。**自分のアプリのログインの画面** に移ることを確かめる
2. `yamada@example.com`・`password123` でログインする。メニューに戻り、右上に名前が出る
3. 開発者ツール（Ch4）の **Application** タブ → 左の **Cookies** → `http://localhost:8080` を開き、`JSESSIONID` と `XSRF-TOKEN` があることを確かめる。`JSESSIONID` の **HttpOnly** の欄に ✓ が付いていることも見る
4. **Network** タブで、画面を開くたびのリクエストの Request Headers に `Cookie: JSESSIONID=…` が付いていることを確かめる
5. 右上の「ログアウト」を押す。ログインの画面に戻り、Cookies の `JSESSIONID` が変わる（または消える）
6. 間違ったパスワードでログインして、メッセージを確かめる

### curl で

curl はブラウザと違って、Cookie を自動で覚えません。`-c`（受け取った Cookie をファイルに書く）と `-b`（ファイルの Cookie を送る）で、Cookie を覚えさせます。

さらに、このアプリは CSRF 対策（03）をしているので、**POST のときは、Cookie の `XSRF-TOKEN` の値を、ヘッダー `X-XSRF-TOKEN` に入れて送る** 必要があります。PowerShell で、次を1行ずつ実行してください。

```powershell
# Cookie を覚えておくファイル（リポジトリの外に置く。セッション ID が入るので、コミットしない）
$jar = "$env:TEMP\shinsei-cookies.txt"

# ① まず何かを GET して、XSRF-TOKEN の Cookie を受け取る（ログイン前なので 401 でよい）
curl.exe -s -c $jar -b $jar http://localhost:8080/api/me

# ② ファイルから XSRF-TOKEN の値を取り出す
$token = ((Select-String -Path $jar -Pattern "XSRF-TOKEN").Line -split "`t")[-1]

# ③ ログイン（フォーム形式なので -d で送る）
curl.exe -i -c $jar -b $jar -H "X-XSRF-TOKEN: $token" -X POST -d "username=yamada@example.com&password=password123" http://localhost:8080/api/login

# ④ ログイン中の社員
curl.exe -i -c $jar -b $jar http://localhost:8080/api/me
```

| # | 確かめること | 結果 |
|---|---|---|
| 1 | ① | `401`・`ログインしてください`。`Set-Cookie: XSRF-TOKEN=…` が返る |
| 2 | ③ | `200`・山田 太郎の JSON |
| 3 | ③ をパスワード `wrong` で | `401`・`メールアドレスまたはパスワードが違います` |
| 4 | ④ | `200`・山田 太郎の JSON |
| 5 | ③ を `-H "X-XSRF-TOKEN: $token"` なしで | `403`（03 で理由を学ぶ） |
| 6 | 画面の一覧・登録（ログインした状態で） | Ch6 までと同じように動く |
| 7 | `.\mvnw.cmd test` | `BUILD SUCCESS` |

> ログインすると、`XSRF-TOKEN` の値が新しくなります。**ログインの後に POST するときは、②をもう一度実行して、新しい値を取り出してください**（03 で使います）。

---

課題：[assignments.md](assignments.md) の **ch07-01** は、この 02 の内容そのものです。

次へ：[03 権限と CSRF](03-authorization-csrf.md)
