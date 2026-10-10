# Ch5 課題

| 課題 | 種類 | 内容 | ブランチ | 提出物 |
|---|---|---|---|---|
| ch05-01 | 必須 | 社員の API の処理の流れを図にする | `ch05-notes` | `notes/ch05/ch05-01.md` |
| ch05-02 | 必須 | 社員の登録のデータの流れを説明する | `ch05-notes` | `notes/ch05/ch05-02.md` |
| ch05-03 | 必須（実務） | 社員の名前検索（F02） | `feature/{番号}-employee-name-search` | PR |
| ch05-04 | 必須（実務） | 社員登録の形式チェック（F03） | `feature/{番号}-employee-form-validation` | PR |
| ch05-05 | 必須 | Ch5 のまとめ：社員の機能の全体を説明する | `ch05-notes` | `notes/ch05/ch05-05.md`、PR |
| ch05-06 | 発展 | 余裕があれば | `feature/{番号}-…` | PR |

- ch05-03・ch05-04・ch05-06 は、Issue を立てて、課題ごとのブランチで作業し、PR を出します（[04](04-name-search.md) の流れ）
- ch05-01・ch05-02・ch05-05 は、`ch05-notes` のブランチに1課題ずつコミットし、ch05-05 が終わったら1つの PR にします
- PR を出す前に、[完了の定義](../rules/definition-of-done.md) を確かめてください。特に **`.\mvnw.cmd test` がすべて成功すること**
- メモは **自分の言葉で** 書いてください。コードの貼り付けは、説明に必要な数行だけにします

---

## ch05-01 社員の API の処理の流れを図にする（必須）

[02 の 5](02-project-and-layers.md#5-debugger-で処理を追う90分) の Debugger の手順で、次の2つの API を追いかけ、処理の流れを書いてください。

1. `GET /api/employees/3`（見つかる場合）
2. `GET /api/employees/99`（見つからない場合）

書き方（`notes/ch05/ch05-01.md`）：

````markdown
# ch05-01 社員の API の処理の流れ

## GET /api/employees/3

```
ブラウザ
  │ GET /api/employees/3
  ▼
EmployeeController.detail(id = 3)
  │ employeeService.findById(3)
  ▼
（続きを書く。どのクラスのどのメソッドが、何を受け取り、何を返したか）
```

- 実行された SQL：（03 のログの設定をしていれば貼る。していなければ「どんな SQL だと思うか」を書く）
- 返ってきた JSON：

## GET /api/employees/99

（同じように。どこで流れが変わり、最後に何が返ったか）

## 分かったこと・分からなかったこと
````

## ch05-02 社員の登録のデータの流れを説明する（必須）

社員を1人登録し（画面でも curl でもよい）、データが **どのクラスの、どの形に変わりながら** DB に入り、JSON で返ってくるかを、**実際に送った値で** 書いてください。

書き方（`notes/ch05/ch05-02.md`）：

```markdown
# ch05-02 社員の登録のデータの流れ

## 1. 流れ
| 順番 | どこで | データの形（クラス） | 中身（実際の値） |
|---|---|---|---|
| 1 | ブラウザ → サーバー | リクエストの JSON | {"employeeCode":"E031", …} |
| 2 | EmployeeController.create | EmployeeForm | employeeCode=E031, password=… |
| 3 | | | |
…

## 2. 質問に答える
1. EmployeeForm にあって Employee にない項目、Employee にあって EmployeeForm にない項目は何ですか？ なぜ違うのですか？
2. EmployeeResponse に passwordHash がないのはなぜですか？
3. EmployeeService.create で、部署（Department）を DB から探しているのはなぜですか？ departmentId をそのまま Employee に入れられないのはなぜですか？
4. 社員番号の重複を、DB の UNIQUE 制約に任せずに、Service で先に確かめているのはなぜですか？（コメントを読む）
```

> パスワードは、架空の社員の初期パスワード（`password123` など）を使ってください。DB のパスワードは書かないでください。

## ch05-03 社員の名前検索（F02）（必須・実務）

[04 小さな改修：社員の名前検索](04-name-search.md) の手順で作ります。

### 完了の条件

| # | 確かめること | 結果 |
|---|---|---|
| 1 | `GET /api/employees?name=田` | 山田・田中・吉田・池田・前田・藤田 の6人（社員番号の昇順） |
| 2 | `GET /api/employees?name=山田` | 山田 太郎 の1人 |
| 3 | `GET /api/employees?name=` と `GET /api/employees` | 全員（27人。起動し直していない場合は、登録した分だけ多い） |
| 4 | `GET /api/employees?name=%20山田%20`（前後に空白） | 山田 太郎 の1人 |
| 5 | `GET /api/employees?name=存在しない` | `[]`（200） |
| 6 | 画面の検索欄で「田」を検索 | 6人が表示される |
| 7 | `.\mvnw.cmd test` | `BUILD SUCCESS` |

PR の説明欄には、上の表のどれをどう確かめたかを書きます。

## ch05-04 社員登録の形式チェック（F03）（必須・実務）

[05 の 5](05-validation-exception-log.md#5-今日つくるもの社員登録の形式チェックf03) の仕様で作ります。

### 手順

1. Issue を立てる。タイトルは `社員登録の形式チェック（F03）`。本文の「完了の条件」は、下の表をもとに自分で書く
2. develop を pull してから、`feature/{番号}-employee-form-validation` のブランチを切る
3. `EmployeeForm` の `employeeCode` と `email` に、アノテーションを足す
4. アプリを起動して、下の表のとおりになるかを curl で確かめる
5. アプリを止めて、`.\mvnw.cmd test` を実行する。**テストが1つ失敗するはず** です。失敗のメッセージを読み、なぜ失敗したかを説明できるようにしてから、テストを仕様に合わせて直す
6. PR を出す。説明欄の「なぜそうしたか」に、**テストが失敗した理由と、どう直したか** を書く

### 完了の条件

社員番号とメールアドレス以外の項目は、正しい値（例：`name` は `新井 未来`）で送ります。

| # | employeeCode | email | 結果 |
|---|---|---|---|
| 1 | `X1` | `arai@example.com` | `400`。employeeCode に `社員番号は「E」と数字3桁で入力してください` だけ |
| 2 | `E1234` | `arai@example.com` | 同上 |
| 3 | `e028` | `arai@example.com` | 同上（小文字の e はだめ） |
| 4 | `""`（空） | `arai@example.com` | `400`。employeeCode に `社員番号を入力してください` **だけ**（形式のメッセージは出ない） |
| 5 | `E028` | `arai` | `400`。email に `メールアドレスの形式で入力してください` |
| 6 | `E028` | `arai@example.com` | `201`。登録される |
| 7 | — | — | `.\mvnw.cmd test` が `BUILD SUCCESS` |

> `fieldErrors` の中の並び順は、送るたびに変わることがあります。順番ではなく、`field` と `message` の組で確かめてください。

## ch05-05 Ch5 のまとめ：社員の機能の全体を説明する（必須）

Ch5 で読んだこと・作ったことをもとに、次の質問に答えてください。**来週から、部署の機能（Ch6）を、社員の機能をお手本にして自分で作ります。** そのときに見返すメモになるように書きます。

書き方（`notes/ch05/ch05-05.md`）：

```markdown
# ch05-05 Ch5 のまとめ

## 1. ファイルと役割
社員の機能に関わるファイルを、すべて表にしてください（Controller・Service・Repository・Entity・DTO・例外・設定・テスト）。
| ファイル | 層・種類 | 役割（1行） |
|---|---|---|

## 2. 新しい機能を作るときの順番
「部署の一覧の API（GET /api/departments）」を作るとしたら、どのファイルを、どの順番で作りますか？ 理由も書いてください。

## 3. 質問に答える
1. Controller・Service・Repository の役割を、それぞれ1〜2行で
2. DI とは何か。コンストラクタで受け取る書き方にする理由
3. Entity と DTO を分ける理由
4. @Valid で入力チェックに違反したとき、400 と fieldErrors が返るまでの流れ
5. @Transactional が付いたメソッドで例外が起きると、どうなるか
6. Ch5 で一番難しかったこと、まだ分からないこと
```

書けたら `ch05-notes` のブランチを push し、develop に向けて PR を出します（タイトル：`Ch5 のメモ`）。

## ch05-06 発展

時間に余裕があれば、どちらかに取り組んでください。どちらも Issue → ブランチ → PR の流れで行います。

1. **ロールでも絞り込む**：`GET /api/employees?name=田&role=MANAGER` のように、ロールでも絞り込めるようにする。`role` がないときは、名前だけで絞り込む（今と同じ）。画面は `role` を送らないので、curl で確かめる。既存のテストも、新しい形に合わせて直すこと
2. **`%` と `_` を調べる**：SQL の LIKE では、`%` と `_` は特別な意味を持つ文字でした（Ch3）。`GET /api/employees?name=%25`（`%25` は `%` を URL に入れるための変換）を送ると、何人返ってきますか？ 03 の SQL のログで、実際に実行された SQL を見て、なぜその結果になるのかを `notes/ch05/ch05-06.md` に書く（コードの変更はなし。PR は ch05-notes に含めてよい）
