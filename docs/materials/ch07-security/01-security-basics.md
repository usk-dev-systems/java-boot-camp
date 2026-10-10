# 01 認証の仕組みと配付物を読む（12/3 午前）

## このテーマの目標

- 認証と認可の違いを説明できる
- セッションと Cookie の役割を説明できる
- Spring Security がどこでリクエストを確かめているかを説明できる
- 配付された認証の部品が、それぞれ何をしているかを説明できる

---

## 1. 認証と認可

| 言葉 | 意味 | 確かめること | 失敗したとき |
|---|---|---|---|
| **認証**（Authentication） | あなたは誰か | メールアドレスとパスワードが正しいか | **401** Unauthorized（ログインしてください） |
| **認可**（Authorization） | あなたは、それをしてよいか | ログインした人のロールで、その操作が許されているか | **403** Forbidden（権限がありません） |

会社の入館にたとえると、認証は「社員証で、本人だと確かめる」、認可は「社員証の種類で、入ってよい部屋を決める」です。

このアプリの決まり（仕様書 R-51・R-52）：

| 操作 | 誰ができるか |
|---|---|
| 社員・部署・申請種別の一覧・詳細を見る | ログインしていれば誰でも |
| 社員・部署・申請種別を登録・更新・削除する | **ADMIN（管理者）だけ** |

## 2. ログインをどう覚えておくか：セッションと Cookie

HTTP は、リクエストごとに **独立** しています。1回目のリクエストでログインしても、2回目のリクエストのときに、サーバーは「さっきの人だ」と分かりません。

そこで、次の仕組みを使います。

```
① ブラウザ：POST /api/login（メールアドレスとパスワード）
② サーバー：正しければ、「ログイン中の社員」の情報をサーバーの中に保存する（セッション）
            保存した場所の番号（セッション ID）を、Cookie でブラウザに渡す
            Set-Cookie: JSESSIONID=BBC36D7D…; HttpOnly
③ ブラウザ：以後のリクエストに、毎回 Cookie を付けて送る（ブラウザが自動で行う）
            Cookie: JSESSIONID=BBC36D7D…
④ サーバー：セッション ID から、「ログイン中の社員」を取り出す
```

| 言葉 | 意味 |
|---|---|
| **セッション** | サーバーの中に保存する、利用者ごとの情報（ここでは、ログイン中の社員） |
| **Cookie** | サーバーがブラウザに預け、ブラウザが毎回送り返す、小さなデータ |
| **セッション ID**（`JSESSIONID`） | セッションの番号。**これを盗まれると、なりすましができてしまう** ので、ログに出さず、JavaScript からも読めない設定（`HttpOnly`）にする |

## 3. 配付物を取り込む

12/2 の配付 PR を pull すると、次のものが入ります。

| ファイル | 中身 |
|---|---|
| `pom.xml` | `spring-security-crypto`（ハッシュだけ）が、`spring-boot-starter-security`（Spring Security の全部）に変わる。テスト用の `spring-boot-starter-security-test` も増える |
| `security/LoginUser.java` | ログイン中の社員の情報 |
| `security/LoginUserDetailsService.java` | ログインのとき、メールアドレスで社員を探す |
| `security/JsonAuthenticationHandlers.java` | ログインの成功・失敗、未ログイン、権限なしのときに、JSON を返す部品 |

### 演習 3-1（15分）：何が起きるか見る

1. `git pull` したら、IntelliJ の右の Maven のパネルで 🔄（Reload All Maven Projects）を押す（pom.xml が変わったため）
2. アプリを起動して、http://localhost:8080/ を開く
3. **見たことのない「Please sign in」の画面** に移るはずです。これは、Spring Security が最初から持っている、標準のログイン画面です
4. curl で API を呼ぶ

   ```powershell
   curl.exe -i http://localhost:8080/api/employees
   ```

   `HTTP/1.1 401` が返るはずです。

**Spring Security を pom.xml に入れただけで、すべての URL がログインしないと使えなくなりました。** Spring Boot が「Security が入っているなら、全部を守る」という設定を自動で入れたためです。ここから、**自分で SecurityConfig を書いて、何を守り、何を通すかを決めていきます**。

> 標準のログイン画面で `yamada@example.com`・`password123` を入れると、ログインできます（配付の `LoginUserDetailsService` が使われるため）。ただし、このアプリの画面は自分のログイン画面（`login.html`）を使うように作られているので、02 で設定を書いて、そちらに切り替えます。

## 4. Spring Security は Controller の前にいる

Spring Security は、リクエストが Controller に届く **前に**、フィルター（関所）でリクエストを確かめます。

```
ブラウザ ─▶ ┌─────────── Spring Security のフィルター ───────────┐ ─▶ Controller ─▶ Service …
            │ ・ログインのリクエストなら、メールアドレスとパスワードを確かめる │
            │ ・セッションから、ログイン中の社員を取り出す                   │
            │ ・この URL に、この社員が来てよいかを確かめる                  │
            │    → ログインしていない：401 を返して終わり（Controller は呼ばれない）│
            │    → 権限がない      ：403 を返して終わり                    │
            └──────────────────────────────────────────────┘
```

この「何を確かめるか」の設定が、02・03 で書く **SecurityFilterChain**（`SecurityConfig`）です。

## 5. 配付物を読む（90分）

### LoginUserDetailsService：社員を探す

```java
@Service
public class LoginUserDetailsService implements UserDetailsService {
    ...
    @Override
    public UserDetails loadUserByUsername(String email) {
        return employeeRepository.findByEmail(email)          // ① メールアドレスで社員を探す
                .map(LoginUser::from)                         // ② LoginUser に詰め替える
                .orElseThrow(() -> new UsernameNotFoundException("社員が見つかりません"));
    }
}
```

ログインのとき、Spring Security がこのメソッドを呼びます。**パスワードの照合は、Spring Security が行います**（返した `LoginUser` の `getPassword()` のハッシュと、入力されたパスワードを、`PasswordEncoder` で比べる）。

`UserDetailsService` という interface を実装しているので、Spring Security は「社員を探す方法」として、このクラスを使います。`@Service` が付いているので、Bean として見つけてもらえます（Ch5 の DI）。

### LoginUser：ログイン中の社員

`UserDetails`（Spring Security が決めた「ログインする人」の形）を実装したクラスです。ログインに成功すると、このオブジェクトがセッションに保存されます。

```java
@Override
public Collection<? extends GrantedAuthority> getAuthorities() {
    return List.of(new SimpleGrantedAuthority("ROLE_" + role.name()));   // ADMIN なら "ROLE_ADMIN"
}
```

`getAuthorities()` は、この人が持っている権限の一覧です。Spring Security では、ロールの名前の先頭に `ROLE_` を付ける決まりがあります。03 で書く `hasRole("ADMIN")` は、`ROLE_ADMIN` を持っているかを調べます。

### パスワードのハッシュ

data.sql の `password_hash` には、`password123` ではなく、`$2a$10$d1x4g8vN…` という文字列が入っています（Ch4 で見ました）。

| | 平文で保存 | ハッシュで保存（このアプリ） |
|---|---|---|
| DB が漏れたら | 全員のパスワードがそのまま知られる | ハッシュから元のパスワードに戻すのは、とても難しい |
| ログインの照合 | 文字列を比べる | 入力をハッシュにして比べる（`PasswordEncoder.matches`） |

このアプリは **BCrypt** という方式を使っています（`AppConfig` の `BCryptPasswordEncoder`）。同じ `password123` でも、ハッシュにするたびに違う文字列になる（ソルト）ので、「よく使われるパスワードのハッシュの一覧」と見比べる攻撃にも強くなっています。

> パスワードを平文で保存したり、ログに出したりするのは、現場では **絶対にしてはいけない** ことです。

### JsonAuthenticationHandlers：JSON で返す部品

Spring Security は、標準では、ログインに成功・失敗したときや、ログインしていないときに、**別の画面にリダイレクト**（302）します。しかし、このアプリの画面は JavaScript で API を呼んで、JSON を見る作りです。リダイレクトされると困るので、代わりに JSON を返す部品を用意しています。

| メソッド | 使われる場面 | 返すもの |
|---|---|---|
| `loginSuccess()` | ログイン成功 | 200 とログインした社員の JSON |
| `loginFailure()` | ログイン失敗 | 401・`メールアドレスまたはパスワードが違います` |
| `logoutSuccess()` | ログアウト | 204 |
| `unauthorized()` | ログインせずに API を呼んだ | 401・`ログインしてください` |
| `forbidden()` | 権限がない | 403・`この操作を行う権限がありません` |

この部品は、**まだどこからも使われていません**。02 で書く SecurityConfig で、「この場面では、この部品を使う」と設定します。

### 演習 5-1（20分）

1. ログインに失敗したとき、「メールアドレスが違う」のか「パスワードが違う」のかを、わざと区別せずに返しているのはなぜだと思いますか？
2. `LoginUser` に、`id`・`departmentId`・`role` を持たせているのはなぜだと思いますか？（ヒント：Ch10 の承認では、「承認する人が、申請者と同じ部署の上長か」を確かめます）

---

次へ：[02 ログインとログアウト](02-login-logout.md)
