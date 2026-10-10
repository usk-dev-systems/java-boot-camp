# 01 調査の進め方（12/14 午前）

## このテーマの目標

- 調査の8ステップを説明できる
- スタックトレースの読み方が分かる
- 障害のブランチで作業し、直して、PR を出せる
- 調査の報告を書ける

---

## 1. 調査の8ステップ

障害を調べるときは、思いついたところを手当たり次第に直すのではなく、次の順番で進めます。

| # | ステップ | すること | 使う道具 |
|---|---|---|---|
| 1 | **再現する** | 報告どおりの操作をして、同じ症状が出ることを確かめる | 画面、curl |
| 2 | **症状を正確に言う** | 「動かない」ではなく、「`POST /api/departments` が 500 を返す」のように、何が・どうなったかを言葉にする | 開発者ツール、curl の `-i` |
| 3 | **ログを見る** | アプリのログに、エラーや警告が出ていないか。最初に出たエラーを探す | IntelliJ の実行結果の画面 |
| 4 | **スタックトレースを読む** | `at com.example.shinsei…` の行（自分たちのコード）を探す | ログ |
| 5 | **コードを読む** | 4 の行の前後を読む。似た機能のコード（正しく動いているもの）と見比べる | IntelliJ |
| 6 | **仮説を立てて確かめる** | 「〇〇が原因ではないか」と予想し、Debugger で値を見て確かめる | Debugger、SQL のログ、Workbench |
| 7 | **直して、確かめる** | 1か所だけ直す。1 の操作で症状が消えたか、ほかが壊れていないか（テスト）を確かめる | 画面、curl、`.\mvnw.cmd test` |
| 8 | **報告する** | 原因・直し方・再発を防ぐ方法を書く | 報告のテンプレート |

[共通ルールの「調べる順番」](../rules/self-investigation.md#調べる順番) と同じ考え方を、障害の調査向けにしたものです。

### ステータスコードで、調べる場所の見当を付ける

| 症状 | まず疑うところ |
|---|---|
| **400** | 送った内容と、入力チェック（Form のアノテーション、`@Valid`・`@RequestBody`）。レスポンスの `fieldErrors` と `message` |
| **401** | ログインしているか。Cookie |
| **403** | ロールと、SecurityConfig の決まり。CSRF のトークン |
| **404**（`{"status":404,"error":"Not Found"}`） | URL とメソッド。Controller の `@RequestMapping`・`@GetMapping` など |
| **404**（`message` がある） | URL は正しい。その ID のデータがない |
| **409** | 業務のルール（重複・使用中）。Service の確認 |
| **500** | **ログ**。必ずスタックトレースが出ている |
| 200 なのに結果がおかしい | Debugger で値を追う。DB を直接見る。SQL のログ |
| アプリが起動しない | 起動のログの、最後のほうのエラー |

## 2. スタックトレースを読む

500 になったときのログは、たとえばこうです。

```
ERROR 12345 --- [nio-8080-exec-3] c.e.s.exception.GlobalExceptionHandler : 想定外のエラーが発生しました

java.lang.NullPointerException: Cannot invoke "…Department.getName()" because "department" is null   ← ①何が起きたか
	at com.example.shinsei.service.EmployeeService.create(EmployeeService.java:58)                ← ②どこで（自分たちのコード）
	at com.example.shinsei.service.EmployeeService$$SpringCGLIB$$0.create(<generated>)
	at org.springframework.aop.framework.CglibAopProxy…                                            ← Spring の中（読み飛ばす）
	…
	at com.example.shinsei.controller.EmployeeController.create(EmployeeController.java:41)       ← ③誰が呼んだか
	…
```

| 読むところ | 意味 |
|---|---|
| ① 1行目 | **例外の種類とメッセージ**。何が起きたかが書いてある |
| ② `at com.example.shinsei…` の **一番上** | 例外が起きた場所。ファイル名と行番号 |
| ③ その下の `at com.example.shinsei…` | 呼び出しの流れ（下から上へ、呼ばれた順） |
| `at org.springframework…`・`at java.…` など | Spring や Java の中。ほとんど読み飛ばしてよい |
| `Caused by: …` | 元の原因。**`Caused by` がいくつもあるときは、一番下のものが根本の原因** であることが多い |

IntelliJ では、`EmployeeService.java:58` の部分が青いリンクになっていて、クリックするとその行が開きます。

## 3. git stash：作業中の変更をよける

障害のブランチに移るとき、今のブランチに **コミットしていない変更** があると、`git switch` が止まることがあります。

```
error: Your local changes to the following files would be overwritten by checkout:
```

途中の変更を、コミットせずに一時的によけておくのが `git stash` です。

```powershell
git stash              # 変更をよける（作業ツリーがきれいになる）
git switch bugs/01     # 別のブランチに移る
# … 調べる …
git switch feature/12-xxx   # 元のブランチに戻る
git stash pop          # よけておいた変更を戻す
```

| コマンド | すること |
|---|---|
| `git stash` | 変更をよける |
| `git stash list` | よけてあるものの一覧 |
| `git stash pop` | 最後によけたものを戻す |

> よけたまま忘れると、変更がなくなったように見えます。戻すのを忘れないでください。迷ったら、`git stash` よりも、作業用のブランチに一度コミットするほうが安全です。

## 4. 障害のブランチで作業する

### 手順

```powershell
# 1. 障害のブランチを取ってくる
git fetch
git switch bugs/01

# 2. IntelliJ で Maven を読み込み直し（🔄）、アプリを起動して、報告どおりに再現する
#    （調べる）

# 3. 直すためのブランチを作る
git switch -c fix/01

# 4. 直して、確かめて、報告を書いてコミットする
git add .
git commit -m "障害01：（何を直したか）"
git push -u origin fix/01
```

5. GitHub で PR を作ります。**base は `bugs/01`**（develop ではありません）、compare は `fix/01` です。こうすると、PR の Files changed に、**あなたが直したところと報告だけ** が出ます

### 報告を書く

報告は、`notes/ch09/01.md` のように、障害の番号のファイルに書いて、修正と一緒にコミットします。テンプレートは [report-template.md](report-template.md) です。

| 項目 | 書くこと |
|---|---|
| 症状 | 何をすると、何が起きたか（ステータスコード、画面のメッセージ） |
| 調べた順番 | 何を見て、何が分かったか。**行き止まりだったことも書く** |
| 原因 | どのファイルの、何が、なぜ問題だったか |
| 直し方 | 何をどう変えたか |
| 確かめたこと | 直った後に、何をして確かめたか |
| 再発を防ぐには | 同じ障害を起こさないために、何ができたか（テスト、レビュー、手順など） |

> 「調べた順番」がこの Chapter で一番大事です。講師は、原因が合っているかだけでなく、**どうやってたどり着いたか** を見ます。

### アプリを起動する前に

障害のブランチの `app` は、Ch8 を終えた時点の標準のコードです。

- `application-local.yml` は Git の対象外なので、ブランチを切り替えても、あなたが作ったものがそのまま使われます
- ブランチを切り替えたら、IntelliJ の Maven のパネルで 🔄（Reload All Maven Projects）を押してから起動します
- 初期データは、いつもの `data.sql` です（ログインは `yamada@example.com`・`password123` など）

---

次へ：[02 API のエラーを調べる](02-api-errors.md)
