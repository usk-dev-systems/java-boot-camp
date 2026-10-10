# 03 権限と CSRF（12/4）

## このテーマの目標

- URL とメソッドごとに、ロールで操作を制限できる
- 決まりの順番が大事な理由を説明できる
- 401 と 403 の違いを、自分で確かめて説明できる
- Service で「権限がない」と判断したときの 403 を返せる
- CSRF とは何か、このアプリでどう防いでいるかを説明できる

---

## 1. 仕様（F09）

| ID | 操作 | 許す人 | それ以外 |
|---|---|---|---|
| R-51 | 社員・部署・申請種別の一覧・詳細（GET） | ログインしていれば誰でも | 401（ログインしていない） |
| R-52 | 社員の登録（`POST /api/employees`） | ADMIN | 403 |
| R-52 | 部署・申請種別の登録・更新（`POST /api/departments`・`/api/departments/**`・`/api/request-types`・`/api/request-types/**`） | ADMIN | 403 |
| R-52 | 部署・申請種別の削除（`DELETE /api/departments/**`・`/api/request-types/**`） | ADMIN | 403 |

- 403 のときのメッセージは `この操作を行う権限がありません`（配付の `forbidden()` が返す）

Issue のタイトル：`マスタの登録・更新・削除を管理者だけにする（F09）`。ブランチ：`feature/{番号}-admin-only`。

## 2. ロールで制限する（90分）

02 で書いた `authorizeHttpRequests` に、決まりを足します。

```java
import org.springframework.http.HttpMethod;
...
.requestMatchers(HttpMethod.POST, "/api/employees").hasRole("ADMIN")
```

| 書き方 | 意味 |
|---|---|
| `.requestMatchers(HttpMethod.POST, "…")` | この URL への **POST** について（GET などには当てはまらない） |
| `.hasRole("ADMIN")` | `ROLE_ADMIN` の権限を持つ人だけ（01 の 5 の `getAuthorities()`） |
| `.hasAnyRole("MANAGER", "ADMIN")` | どちらかを持つ人（Ch10 で使う） |

`requestMatchers` には、URL をいくつも並べて書けます。

```java
.requestMatchers(HttpMethod.POST, "/api/employees", "/api/departments", "/api/departments/**").hasRole("ADMIN")
```

### 順番が大事

決まりは **上から順に** 調べられ、最初に当てはまったものが使われます。次の2つは、何が違うでしょうか。

```java
// A
.requestMatchers("/api/**").authenticated()
.requestMatchers(HttpMethod.POST, "/api/departments").hasRole("ADMIN")

// B
.requestMatchers(HttpMethod.POST, "/api/departments").hasRole("ADMIN")
.requestMatchers("/api/**").authenticated()
```

A では、`POST /api/departments` は1行目の `/api/**` に先に当てはまり、**ログインしていれば誰でも** 部署を登録できてしまいます。2行目は使われません。

**細かい（狭い）決まりを上に、大まかな（広い）決まりを下に** 書きます。

### 演習 2-1（20分）

仕様の R-52 を満たすように、決まりを足してください。足したら、次を確かめます（curl の手順は 02 の 4。鈴木さんでログインするときは、`username=suzuki@example.com` にします）。

| # | ログインする人 | 操作 | 結果 |
|---|---|---|---|
| 1 | 鈴木（EMPLOYEE） | `GET /api/departments` | `200` |
| 2 | 鈴木 | `POST /api/departments`：`{"code":"D05","name":"総務部"}` | `403`・`この操作を行う権限がありません` |
| 3 | 鈴木 | `DELETE /api/departments/4` | `403` |
| 4 | 鈴木 | `POST /api/request-types/1/update`（正しい JSON） | `403` |
| 5 | 山田（ADMIN） | 2 と同じ | `201` |
| 6 | 山田 | `DELETE /api/departments/5` | `204` |
| 7 | ログインしない | `GET /api/departments` | `401`・`ログインしてください` |
| 8 | 鈴木 | 画面の「部署」を開く | 一覧は見られるが、登録の欄と「編集」「削除」のボタンが出ない |

POST と DELETE の curl は、次の形です（ログインの後に `$token` を取り出し直してから）。本文の JSON は、`notes/ch07/department.json` に `{"code":"D05","name":"総務部"}` と書いておきます（Ch4 の 03 と同じく、IntelliJ か VS Code で作る）。

```powershell
$token = ((Select-String -Path $jar -Pattern "XSRF-TOKEN").Line -split "`t")[-1]
curl.exe -i -c $jar -b $jar -H "X-XSRF-TOKEN: $token" -H "Content-Type: application/json" -X POST --data-binary "@notes/ch07/department.json" http://localhost:8080/api/departments
curl.exe -i -c $jar -b $jar -H "X-XSRF-TOKEN: $token" -X DELETE http://localhost:8080/api/departments/4
```

> 画面では、一般社員には「部署を登録」のボタンが出ないように作られています。しかし、**画面でボタンを隠すだけでは守れません**。curl のように、画面を使わずに API を直接呼べるからです。**権限の確認は、必ずサーバーで行います**。

### 演習 2-2（10分）

わざと、上の A のように `/api/**` の決まりを上に移して、2 を試してください。結果を確かめたら、元に戻します。

## 3. 401 と 403

| | 401 Unauthorized | 403 Forbidden |
|---|---|---|
| 意味 | **あなたが誰か分からない**（ログインしていない、ログインが切れた） | **あなたが誰かは分かるが、それはできない** |
| 返すところ | `handlers.unauthorized()`（⑦） | `handlers.forbidden()`（⑧） |
| 画面の動き | ログインの画面に移る | メッセージを出す |
| 利用者がすること | ログインする | 権限のある人に頼む |

## 4. Service で「権限がない」と判断したとき

URL とロールだけでは決められない権限もあります。たとえば Ch10 の申請では、「申請の詳細を見られるのは、申請者本人と、承認できる人と、ADMIN だけ」というルールがあります。**同じ URL（`GET /api/approval-requests/3`）でも、誰が、どの申請を見るかで、許すかどうかが変わる** ので、SecurityConfig には書けません。

このような権限は、Service でデータを見て判断し、だめなら Spring Security の `AccessDeniedException` を投げます。

```java
throw new AccessDeniedException("この申請を見る権限がありません");
```

この例外は、Controller の中から投げられるので、⑧の `forbidden()` ではなく、**`GlobalExceptionHandler`** に届きます。今の `GlobalExceptionHandler` には、`AccessDeniedException` の扱いがないので、最後の `handleUnexpected` に届いて **500** になってしまいます。

`AccessDeniedException` を受け止めて、**403 と、例外のメッセージ** を返すメソッドを、`GlobalExceptionHandler` に足してください。

- import するのは `org.springframework.security.access.AccessDeniedException`（Java 本体の `java.nio.file.AccessDeniedException` と名前が同じなので注意）
- 返す形は、ほかのメソッドと同じ `ErrorResponse`（`ErrorResponse.of(403, e.getMessage())`）

> 今のアプリには、この例外を投げる場所がまだありません。Ch10 で使います。動きは Ch8 で、テストを書いて確かめます。

## 5. CSRF

### どんな攻撃か

**CSRF**（Cross-Site Request Forgery：クロスサイト・リクエスト・フォージェリ）は、こんな攻撃です。

```
① 山田さん（ADMIN）が、申請管理システムにログインしている（ブラウザに JSESSIONID の Cookie がある）
② 山田さんが、別のタブで、攻撃者が用意した悪いサイトを開く
③ 悪いサイトの中に、こっそり「申請管理システムの DELETE /api/departments/2 を送る」仕掛けがある
④ ブラウザは、申請管理システムへのリクエストに、自動で JSESSIONID の Cookie を付けて送る
⑤ サーバーから見ると、ログイン中の山田さん（ADMIN）からのリクエストなので、部署が削除されてしまう
```

Cookie は、**どのサイトから送られたリクエストでも、ブラウザが自動で付けてしまう** ことが、攻撃に使われます。

### どう防いでいるか

このアプリは、`csrf(csrf -> csrf.spa())` の設定で、次のように防いでいます。

```
① サーバーは、XSRF-TOKEN という Cookie に、推測できない値（トークン）を入れて渡す
② 画面の JavaScript は、POST・DELETE のたびに、その Cookie の値を読んで、ヘッダー X-XSRF-TOKEN に入れて送る
③ サーバーは、ヘッダーの値と、自分が渡した値が一致するかを確かめる。一致しなければ 403
```

悪いサイトは、申請管理システムの Cookie の **中身を読めません**（ブラウザが、別のサイトの Cookie を読ませないため）。だから、正しいヘッダーを付けられず、③で止まります。

02 の curl の確かめ方の 5 で、ヘッダーなしのログインが 403 になったのは、これが理由です。

> CSRF で拒否されたときも、メッセージは `この操作を行う権限がありません`（403）になります。⑧の `forbidden()` が使われるためです。**ロールは正しいのに 403 になるときは、CSRF のトークンを疑ってください**（[errors.md](errors.md#ロールは正しいのに-403-になる)）。

### 演習 5-1（15分）

1. 開発者ツールの Network タブで、画面から部署を登録したときの Request Headers に、`X-XSRF-TOKEN` が付いていることを確かめる。その値と、Application タブの Cookies の `XSRF-TOKEN` の値を見比べる
2. GET のリクエストには `X-XSRF-TOKEN` が付いていません。なぜ GET には必要ないのでしょうか？（ヒント：Ch4 の「GET はデータを変えない」）

---

課題：[assignments.md](assignments.md) の **ch07-02** と **ch07-03** に取り組みましょう。

これで Ch7 は終わりです。[checklist.md](checklist.md) で振り返りましょう。
