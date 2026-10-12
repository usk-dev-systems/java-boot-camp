# 01 部署の一覧・詳細・登録（11/26 午前）

## このテーマの目標

- 仕様書を読んで、作るファイルとメソッドを決められる
- 社員の機能をお手本にして、部署の一覧・詳細・登録の API を作れる

---

## 1. 仕様

### API

| メソッド | パス | 内容 | 成功 |
|---|---|---|---|
| GET | `/api/departments` | 一覧（**部署コードの昇順**） | 200 |
| GET | `/api/departments/{id}` | 詳細。なければ 404 | 200 |
| POST | `/api/departments` | 登録 | 201 |

### 受け取る形・返す形

| | 形 |
|---|---|
| 受け取る（DepartmentForm） | `{ "code": "D05", "name": "総務部" }` |
| 返す（DepartmentResponse） | `{ "id": 5, "code": "D05", "name": "総務部" }` |
| 一覧 | `[ DepartmentResponse, … ]`（DepartmentResponse の配列） |

### 入力チェックとエラー

| ID | 項目 | ルール | メッセージ |
|---|---|---|---|
| R-10 | code | 必須 | `部署コードを入力してください` |
| | | 10文字以内の英数字 | `部署コードは10文字以内の英数字で入力してください` |
| R-11 | name | 必須 | `部署名を入力してください` |
| | | 50文字以内 | `部署名は50文字以内で入力してください` |
| R-13 | code | ほかの部署と重複していたら 409 | `部署コード D01 はすでに使われています`（D01 の部分は送られたコード） |
| — | id | 詳細で、その ID の部署がなければ 404 | `部署（ID: 99）が見つかりません` |

- code が空のときは、`部署コードを入力してください` **だけ** を出します（Ch5 の F03 と同じ考え方）

## 2. Issue とブランチ

Issue のタイトル：`部署の一覧・詳細・登録（F04）`。本文の「完了の条件」は、1 の仕様と、4 の確かめ方をもとに自分で書きます。

```powershell
git switch develop
git pull
git switch -c feature/{番号}-department-list-create
```

## 3. 作るものを決める（30分）

社員の機能で、同じ役割のファイルを探して、部署で作るものを表にします。**この表を作ってから、コードを書き始めてください。**

| 社員（お手本） | 部署（作るもの） | 状態 | すること |
|---|---|---|---|
| `entity/Employee.java` | `entity/Department.java` | **ある**（配付済み） | 今回は変えない |
| `repository/EmployeeRepository.java` | `repository/DepartmentRepository.java` | **ある**（中身は空） | 一覧・重複の確認のメソッドを足す |
| `dto/EmployeeForm.java` | `dto/DepartmentForm.java` | ない | 作る |
| `dto/EmployeeResponse.java` | `dto/DepartmentResponse.java` | ない | 作る |
| `service/EmployeeService.java` | `service/DepartmentService.java` | ない | 作る |
| `controller/EmployeeController.java` | `controller/DepartmentController.java` | ない | 作る |

> 部署の Entity と Repository が最初からあるのは、社員の Entity が部署を使っている（`@ManyToOne`）ためです。

### 作る順番

Ch5 の ch05-05 で考えたとおり、**DB に近い側から** 作ると、作ったものをすぐ次のクラスで使えます。

```
① Repository にメソッドを足す → ② DTO（Response・Form）→ ③ Service → ④ Controller
```

## 4. 作る（180分）

### ① Repository

必要なメソッドを考えます。

- 一覧：「全件を、部署コードの昇順で」→ Ch5 の 03 の表を見て、メソッド名を考える
- 重複の確認：「部署コードが一致する部署があるか」→ `EmployeeRepository` の `existsByEmployeeCode` と同じ形
- 詳細：`findById` は `JpaRepository` にあるので、書かなくてよい

> 部署は、社員のように別の Entity（部署から見た何か）を一緒に取ってくる必要がないので、`@EntityGraph` は要りません。

### ② DTO

- `DepartmentResponse`：`EmployeeResponse` と同じ形で、`id`・`code`・`name` を持たせる。`from(Department)` も作る
- `DepartmentForm`：`EmployeeForm` と同じ形で、`code`・`name` を持たせ、1 の入力チェックのアノテーションを付ける

### ③ Service

`EmployeeService` と同じ形で、`findAll`・`findById`・`create` を作ります。

- クラスに `@Service` と `@Transactional(readOnly = true)`、`create` に `@Transactional`
- `create`：重複していたら `ConflictException`、していなければ `new Department(…)` を `save` して、`DepartmentResponse` で返す
- 登録したら、INFO のログを出す（例：`部署を登録しました: code=D05`）

### ④ Controller

`EmployeeController` と同じ形で、`@RequestMapping("/api/departments")` のクラスを作り、3つのメソッドを書きます。

## 5. 確かめる（30分）

1. アプリを起動して、画面の「部署」を開く。**「まだ実装されていません」が消えて、部署の一覧が表示されれば、API が動いています**
2. 画面の「部署を登録」から、D05・総務部 を登録する
3. 社員の登録の画面を開く。部署の欄が、数字の入力欄から **選択肢** に変わっているはず（画面が部署の一覧の API を使えるようになったため）
4. curl で、次を確かめる

| # | 確かめること | 結果 |
|---|---|---|
| 1 | `GET /api/departments` | 4件（D01〜D04）が部署コードの順に。登録した後なら D05 も |
| 2 | `GET /api/departments/2` | 開発部 |
| 3 | `GET /api/departments/99` | `404`・`部署（ID: 99）が見つかりません` |
| 4 | `POST`：`{"code":"D05","name":"総務部"}` | `201`。`id` が振られている |
| 5 | 4 をもう一度 | `409`・`部署コード D05 はすでに使われています` |
| 6 | `POST`：`{"code":"","name":""}` | `400`。code に `部署コードを入力してください`、name に `部署名を入力してください` |
| 7 | `POST`：`{"code":"D-6","name":"広報部"}` | `400`。code に `部署コードは10文字以内の英数字で入力してください` |
| 8 | `.\mvnw.cmd test` | `BUILD SUCCESS` |

## 6. PR を出す

PR を出したら、講師に連絡します。**講師がこの PR をマージする前に、講師から「conflict の演習」の連絡が来ます。** [02](02-conflict.md) に進んでください。

---

課題：[assignments.md](assignments.md) の **ch06-01** は、この 01 の内容そのものです。

次へ：[02 conflict を解消する](02-conflict.md)
