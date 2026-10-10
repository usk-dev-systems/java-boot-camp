# 03 起動しないアプリを調べる（12/16）

## このテーマの目標

- 起動に失敗したときのログから、根本の原因を読み取れる
- Bean・DI・設定ファイル・DB の接続・Entity とテーブルの食い違いを、ログで見分けられる
- ログをファイルに保存して、コマンドで探せる（推奨）

対象の障害：05・06・07・09

---

## 1. 起動に失敗したときのログ

起動に失敗すると、ログはとても長くなります。読む場所は決まっています。

```
… INFO  … Starting ShinseiApplication using Java 21 …
… （起動の途中のログ）
… WARN  … Exception encountered during context initialization - cancelling refresh attempt: …   ← ① 失敗の始まり
…
***************************
APPLICATION FAILED TO START          ← ② Spring Boot が原因を説明してくれる場合（ない場合もある）
***************************

Description:
…
Action:
…
… ERROR … Application run failed
org.springframework.beans.factory.UnsatisfiedDependencyException: Error creating bean with name '…': …
	at …
Caused by: …                          ← ③ 原因をたどる
	at …
Caused by: …                          ← ④ 一番下の Caused by が、根本の原因であることが多い
```

| 読むところ | 意味 |
|---|---|
| `APPLICATION FAILED TO START` の `Description` | Spring Boot が、原因を分かりやすく説明している。**あれば、まずここを読む** |
| `Error creating bean with name 'xxx'` | `xxx` という Bean を作れなかった。**最初に出てくる名前は、原因とは限らない**（その Bean が使う部品を作れなかった、の連鎖のことが多い） |
| 一番下の `Caused by:` | 根本の原因 |

> IntelliJ の実行結果の画面は、上にさかのぼって読みます。長すぎて見づらいときは、下の 4 のように、ログをファイルに保存してから探します。

## 2. 起動のエラーの種類

| 一番下の `Caused by`・`Description` に出る言葉 | 原因の種類 | 見るところ |
|---|---|---|
| `required a bean of type '…' that could not be found` | **Bean がない**。DI で渡すべき部品が、Spring に登録されていない | そのクラスに `@Service`・`@Repository`・`@Component` などが付いているか。パッケージは `com.example.shinsei` の下か |
| `No property '…' found for type '…'` | **Repository のメソッド名** に、Entity にない項目名がある | メソッド名と、Entity のフィールド名（`Did you mean` の後ろ） |
| `Schema validation: missing column [...] in table [...]` | **Entity とテーブルの食い違い** | Entity のフィールド名（→ 列の名前に変換される）と、schema.sql の列 |
| `Access denied for user '…'@'localhost'` | **DB にログインできない**（ユーザー名かパスワード） | application.yml の `username`、application-local.yml の `password` |
| `Communications link failure` / `Connection refused` | **DB に接続できない** | MySQL が起動しているか、URL（ホスト・ポート） |
| `Unknown database '…'` | **DB がない** | application.yml の `url` の DB 名 |
| `while parsing a block mapping` / `mapping values are not allowed here` | **YAML の書き方の誤り** | エラーに出ている行の、インデントと `:` |
| `Port 8080 was already in use` | **ポートが使われている** | 前に起動したアプリが動いていないか |

### 「Bean を作れなかった」の連鎖

```
Error creating bean with name 'authController'           ← AuthController を作れなかった。なぜなら…
Caused by: … Error creating bean with name 'employeeService'   ← その部品の EmployeeService を作れなかった。なぜなら…
Caused by: … Error creating bean with name 'employeeRepository' ← その部品の EmployeeRepository を作れなかった。なぜなら…
Caused by: … No property 'xxx' found for type 'Employee'        ← 根本の原因
```

一番上に出てくる `authController` を調べても、原因は見つかりません。**Caused by を、一番下までたどります**。

## 3. 設定ファイルを疑うとき

設定ファイル（application.yml）の誤りは、Java のコードを読んでも見つかりません。

- エラーに、設定の値（ユーザー名、DB 名、URL）が出ていないか見る
- 出ている値と、application.yml の値を見比べる
- application.yml を読むときは、**インデントの深さ** で階層が決まることを思い出す（Ch5 の 03）

## 4. ログをファイルに保存して探す（推奨・60分）

現場のサーバーでは、IntelliJ の画面はありません。ログはファイルに書かれ、それをコマンドで探します。その練習をします。

### ログをファイルに保存する

この演習は、すべて **Git Bash** で行います（Ch0 で Git と一緒に入っています。スタートメニューの「Git Bash」）。IntelliJ で起動しているアプリは止めておきます。

```bash
cd /c/dev/java-bootcamp-learner/app
./mvnw spring-boot:run > app.log 2>&1
```

| 部分 | 意味 |
|---|---|
| `./mvnw` | Git Bash では、`mvnw.cmd` ではなく `mvnw` を使う |
| `> app.log` | 画面に出るはずの文字を、`app.log` に書く |
| `2>&1` | エラーの出力も、同じファイルに書く |

起動に失敗すると、自動で終わります（起動に成功した場合は、`Ctrl + C` で止めます）。

> `app.log` は、Git に入れないファイルです（`.gitignore` で `*.log` を外しています）。調べ終わったら消してかまいません。

### ログを探す

| コマンド | すること | 例 |
|---|---|---|
| `grep -n "文字" ファイル` | その文字を含む行を、行番号付きで出す | `grep -n "Caused by" app.log` |
| `grep -n -A 3 "文字" ファイル` | 見つかった行と、その後ろ3行を出す | `grep -n -A 3 "APPLICATION FAILED" app.log` |
| `tail -n 50 ファイル` | 最後の50行を出す | `tail -n 50 app.log` |
| `less ファイル` | ファイルを1画面ずつ読む（`/文字` で検索、`n` で次、`q` で終わる） | `less app.log` |
| `grep -c "文字" ファイル` | その文字を含む行の数 | `grep -c "ERROR" app.log` |

### 演習 4-1（20分）

障害 05〜07・09 のどれか1つで、次をしてください。

1. ログを `app.log` に保存する
2. `grep -n "Caused by" app.log` で、`Caused by` の行をすべて出し、一番下のものを見つける
3. `grep -n -A 5 "APPLICATION FAILED" app.log` で、Spring Boot の説明があるか確かめる
4. 何行目に、何が書いてあったかを、報告の「調べた順番」に書く

## 5. 障害に取り組む

[incidents.md](incidents.md) の 05・06・07・09 に取り組みます。どれも「起動しない」という同じ症状ですが、原因はすべて違います。**ログの、どの行で見分けたか** を、報告に書いてください。

> 07 の報告には「テストも全部成功する」とあります。テストが成功するのに起動しないのはなぜか、も考えてみてください（ヒント：Ch8 の Service のテストと Controller のテストは、アプリ全体を起動していません）。

---

次へ：[04 エラーにならない障害を調べる](04-silent-bugs.md)
