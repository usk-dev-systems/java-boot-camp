# Ch7 よくあるエラー

## 画面・API の動きがおかしい

| 症状 | よくある原因 | 対処 |
|---|---|---|
| どの画面を開いても「Please sign in」の画面になる | 自分の SecurityConfig がない、または Bean になっていない | `@Configuration`・`@Bean`、パッケージ、起動し直したか（[hints の ch07-01](hints.md#ch07-01)） |
| 画面を開くと、ログインの画面に移らず、401 の JSON が表示される | 画面の URL に `permitAll()` がない | `/`・`/*.html`・`/css/**`・`/js/**` を `permitAll()` に |
| 画面は出るが、色やレイアウトが崩れている | `/css/**` か `/js/**` が `permitAll()` になっていない | 開発者ツールの Network で、CSS・JS のステータスコードを見る |
| ログインした後も、右上に「認証なし（Ch7 で追加）」と出る | `/api/me` を作っていない（ログインした後は 404 になり、画面が「まだ認証がない段階」と判断する） | `AuthController` を作る。開発者ツールで `/api/me` のステータスコードを見る |
| 一般社員でも部署を登録できる | 決まりの順番が逆（`/api/**` が上にある） | 03 の「順番が大事」 |
| 更新（`/api/departments/5/update`）だけ一般社員でもできる | `/api/departments/**` を書いていない | `/**` の付いた URL も足す |
| ログアウトしても、ログインしたまま | `logoutUrl("/api/logout")` がない | 02 の手順3 |
| ログインの失敗で、401 ではなく 302 や HTML が返る | `failureHandler(handlers.loginFailure())` がない | 02 の手順3 |

## ロールは正しいのに 403 になる

```
{"status":403,"message":"この操作を行う権限がありません","fieldErrors":[]}
```

ADMIN でログインしているのに、POST・DELETE が 403 になるときは、**CSRF のトークン** を疑います。CSRF で拒否されたときも、同じメッセージになるためです。

| 確かめること | 対処 |
|---|---|
| curl で、`-H "X-XSRF-TOKEN: $token"` を付けているか | 付ける |
| ログインの **後に**、`$token` を取り出し直したか | ログインすると値が変わる。もう一度取り出す |
| `-c $jar -b $jar` の両方を付けているか | `-b` がないと Cookie が送られず、`-c` がないと新しい値が保存されない |
| SecurityConfig に `csrf(csrf -> csrf.spa())` があるか | 書く |

## 起動のエラー

| 出ているメッセージ（一部） | 原因 | 対処 |
|---|---|---|
| `package org.springframework.security… does not exist` | pom.xml の変更が IntelliJ に読み込まれていない | Maven のパネルで 🔄（Reload All Maven Projects） |
| `package com.example.shinsei.security does not exist` | 配付の `security` フォルダがない | develop を pull したか、自分のブランチに develop を取り込んだか確かめる |
| `Cannot resolve symbol 'AccessDeniedException'`、または 403 にならず 500 になる | import が `java.nio.file.AccessDeniedException` になっている | `org.springframework.security.access.AccessDeniedException` にする |

## テスト

| 症状 | 原因 | 対処 |
|---|---|---|
| Ch6 まで通っていた `EmployeeControllerTest` が 401・403 で失敗する | `@AutoConfigureMockMvc(addFilters = false)` を消した | 元に戻す。このテストは、Controller の動きだけを確かめるため、Spring Security を外している（Ch8 で学ぶ） |

## curl（PowerShell）

| 症状 | 対処 |
|---|---|
| `Select-String : パス … が存在しないため検出できません` | `$jar` を設定していない、または①（最初の GET）を実行していない |
| `$token` が空 | ①のレスポンスに `Set-Cookie: XSRF-TOKEN` がなかった。SecurityConfig の `csrf.spa()` を確かめる |
| ログインの `-d` で、`&` の後ろが別のコマンドとして実行される | `-d` の値全体を `"` で囲む |
