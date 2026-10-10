# Ch7 模範解答（講師用）

学習者には見せない資料です。

## コード

[app/](app/) に、Ch7 で学習者が書くファイルを置いています。**S5 → [ch05](../ch05/app/) → [ch06](../ch06/app/) → S7-delta（配付）→ この app/ の順に重ねる** と、Ch7 を終えた状態になります。

| ファイル | 課題 | 備考 |
|---|---|---|
| `config/SecurityConfig.java` | ch07-01・ch07-02 | 完成版と同じ。ただし完成版には Ch10 の決まり（`/api/approval-requests/pending`・`/api/reports/**`）も入っている。Ch7 の時点では、その2行はなくてよい（下を参照） |
| `controller/AuthController.java` | ch07-01 | 完成版と同じ |
| `exception/GlobalExceptionHandler.java` | ch07-02 | 完成版と同じ（`AccessDeniedException` の扱いを足したもの） |

### Ch7 の時点の SecurityConfig の決まり

```java
.authorizeHttpRequests(auth -> auth
        .requestMatchers("/", "/*.html", "/css/**", "/js/**", "/favicon.ico", "/error").permitAll()
        .requestMatchers(HttpMethod.POST, "/api/employees", "/api/departments", "/api/departments/**",
                "/api/request-types", "/api/request-types/**").hasRole("ADMIN")
        .requestMatchers(HttpMethod.DELETE, "/api/departments/**", "/api/request-types/**").hasRole("ADMIN")
        .requestMatchers("/api/**").authenticated()
        .anyRequest().denyAll())
```

ch07-01 の時点では、2〜3行目（ADMIN の決まり）がない形。ch07-02 で足す。

## 確かめた方法（2026-10-10）

- **Ch7 の出発点**（S5 ＋ ch05 ＋ ch06 ＋ S7-delta。SecurityConfig なし）を起動：画面（`Accept: text/html`）は `/login`（Spring Security の標準の「Please sign in」の画面）へ 302、API は `401`（`WWW-Authenticate: Basic`）。テストは 13件すべて成功
- **解答を重ねた版**：テスト 13件すべて成功。起動して curl で確かめた結果

| 操作 | 結果 |
|---|---|
| 未ログインで `GET /api/me` | `401`・`ログインしてください`。`Set-Cookie: XSRF-TOKEN=…` と `JSESSIONID` が返る |
| 未ログインで `GET /employees.html` | `200` |
| `X-XSRF-TOKEN` なしで `POST /api/login` | `403`・`この操作を行う権限がありません`（CSRF） |
| 誤ったパスワード | `401`・`メールアドレスまたはパスワードが違います` |
| 鈴木（EMPLOYEE）：`GET /api/departments` | `200` |
| 鈴木：`POST /api/departments`・`DELETE /api/departments/4` | どちらも `403` |
| 山田（ADMIN）：`POST /api/departments`・`DELETE /api/departments/5` | `201`・`204` |
| `POST /api/logout` → `GET /api/me` | `204` → `401` |
| ログインの前のトークンで、ログインの後に POST | `403`（ログインでトークンが新しくなる）。取り出し直すと `201` |

## 課題の答え

### ch07-01 の説明欄

1. 1行目：画面・CSS・JS・エラーの URL は誰でも。2行目：`/api/` で始まる URL はログインが必要。3行目：それ以外はすべて拒否
2. `formLogin` の `loginProcessingUrl("/api/login")` で、Spring Security のフィルターが受け付けるため。社員を探すのは `LoginUserDetailsService`、パスワードの照合は Spring Security（`PasswordEncoder`）

### ch07-02 の説明欄

2. `/api/**` の `authenticated()` に先に当てはまり、ログインしていれば誰でも登録できる（演習 2-1 の 2 が `201` になる）
3. 画面を使わずに API を直接呼べる（curl など）ため。画面の制御は使いやすさのため、サーバーの確認は守るため

### ch07-03

1. 例：`POST /api/login`（200。レスポンスに新しい `JSESSIONID` と `XSRF-TOKEN` の Set-Cookie。リクエストに `X-XSRF-TOKEN`）→ `GET /index.html`（など、ログイン前に開こうとした画面）→ `GET /api/me`（200。Cookie に `JSESSIONID`）→ 部署の画面へ → `GET /api/me` → `GET /api/departments`（200）
   - ログインで `JSESSIONID` が変わることに気づいていれば `[good]`（セッション固定攻撃への対策。Spring Security が自動で行う）
2. 盗まれると、パスワードを知らなくても、その人としてログインした状態になれる（なりすまし）
4. 前（フィルター）
5. 01 の演習 5-1：1. どちらが違うかを教えると、「このメールアドレスは登録されている」と攻撃者に分かってしまうため。2. Ch10 の承認・詳細の権限の判断に、毎回 DB を見に行かずに使うため
7. GET はデータを変えないので、悪いサイトから送られても被害がない（このアプリは GET でデータを変えない決まりにしている）。また、CSRF のトークンを確かめるのは、データを変えるメソッドだけ

### ch07-04 の1

- 出してよい：ログインの成功・失敗の事実、社員の ID、日時
- 出してはいけない：パスワード（入力されたもの）
- メールアドレス：個人情報なので、出さないか、社内のルールに従う、と考えられていればよい。失敗のログに入力されたメールアドレスを出すと、打ち間違えたパスワードを誤ってメールアドレスの欄に入れた場合に、パスワードがログに残る危険がある、まで書ければ `[good]`
