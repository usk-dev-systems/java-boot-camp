# Ch5 模範解答（講師用）

学習者には見せない資料です。

## ch05-03・ch05-04 のコード

[app/](app/) に、学習者版のアプリ（S5）から変わるファイルだけを置いています。S5 にそのまま重ねると、F02（名前検索）と F03（形式チェック）を終えた状態になります。

| ファイル | 課題 | 変更 |
|---|---|---|
| `repository/EmployeeRepository.java` | ch05-03 | `findAllByOrderByEmployeeCodeAsc` を `findByNameContainingOrderByEmployeeCodeAsc(String name)` に置き換え |
| `service/EmployeeService.java` | ch05-03 | `findAll()` を `findAll(String name)` に |
| `controller/EmployeeController.java` | ch05-03 | `list(@RequestParam(defaultValue = "") String name)`、`name.trim()` を渡す |
| `dto/EmployeeForm.java` | ch05-04 | `employeeCode` に `@Pattern(regexp = "^(E\\d{3})?$")`、`email` に `@Email` |
| `test/…/EmployeeControllerTest.java` | ch05-03・ch05-04 | `list` を `findAll("山")` と `.param("name", "山")` に。`create_invalid` の件数を 3 → 4、email のメッセージの確認を追加 |

### 確かめた方法（2026-10-10）

```bash
# S5 を作り、作業用のコピーに解答を重ねてテストする
python3 tools/make-learner-version/make.py
cp -r dist/learner-app/S5 <作業用>/a5 && cp -r answers/ch05/app/. <作業用>/a5/
docker run --rm --user "$(id -u):$(id -g)" -v <作業用>/a5:/w -v <Maven のキャッシュ>:/tmp/.m2 -w /w \
  maven:3.9-eclipse-temurin-21 mvn -B -q -Dmaven.repo.local=/tmp/.m2/repository test
```

- テスト：13件すべて成功
- 解答の本体だけを重ね、テストを直さないと、`EmployeeControllerTest.java:[51,29] method findAll … cannot be applied to given types` でコンパイルエラー（04 の 6 に載せたもの）
- `list` だけ直し、`create_invalid` を直さないと、`expected:<3> but was:<4>` で失敗
- 正規表現を `^E\\d{3}$` にすると、件数を 4 に直しても `expected:<4> but was:<5>`（空の社員番号でメッセージが2つ出るため）
- MySQL につないで起動し、課題の「完了の条件」の表をすべて curl で確かめた。`田` は6人、`%20山田%20` は1人、`存在しない` は `[]`、`name` なしは27人

### 別解として認めてよいもの

| 別解 | 判断 |
|---|---|
| `@RequestParam(required = false)` で受け、Service で `null` を空文字に変える | 可。`null` のまま Repository に渡すと、`name` なしの一覧が `[]`（0人）になる（2026-10-10 に確かめた）。完了の条件の #3 を試したか聞く |
| `trim()` を Service で行う | 可。どこで行うかを説明できればよい |
| `findAllByOrderByEmployeeCodeAsc` を残し、Service で `name` が空ならそちらを呼ぶ | 可（動きは同じ）。メソッドが1つで済むことに気づかせる |
| `@Query` で JPQL を書く | 可だが、Ch6 で扱う内容。メソッド名で書けることを伝える |
| F03 で `@Pattern` を `@NotBlank` の代わりに使う（`^E\\d{3}$` だけ） | **不可**。空のときのメッセージが仕様と違う（形式のメッセージになる） |
| F03 で `@Email` の代わりに自作の正規表現 | 可。ただし `@Email` があることを伝える |

`@Email` は `arai@example`（ドメインに `.` がない）も通します。仕様は「メールアドレスの形式」なので、これで合格とします。気づいた学習者には、Bean Validation の `@Email` の基準と、厳しくしたいときは `@Pattern` を足す方法があることを伝えます。

## 本文の演習

### 01

- 演習 6-1：`EmployeeController.java` の1つだけ。社員の API。部署の API が 404 なのは、部署の Controller（`/api/departments` を受け持つクラス）がないため

### 02

- 演習 3-1：1. `EmployeeController` に `@PutMapping` がない（`/api/employees/{id}` には GET しかない）ため 405。2. `400`・`リクエストの形式が正しくありません`。`abc` を `Long` に変換できないため（`MethodArgumentTypeMismatchException` → `GlobalExceptionHandler.handleUnreadable`）
- 演習 5-1：1. `DispatcherServlet`（リクエストを、URL に合う Controller のメソッドに振り分ける）、Tomcat のクラス（HTTP を受け取る）など。名前を挙げて「Spring と Tomcat が呼んでいる」と分かれば十分。2. `orElseThrow` で `ResourceNotFoundException` が投げられ、Controller には戻らずに `GlobalExceptionHandler` へ進む。ブラウザには 404 の JSON。3. `detail` のブレークポイントでは止まらない。`list` に置けば止まる

### 03

- 演習 1-1：1. `EmployeeRepository`（Spring Data JPA が作る）、`DepartmentRepository`（同）、`PasswordEncoder`（`AppConfig.passwordEncoder()`）。2. `Clock`（今は使われていない。Ch10 の申請で使う）と `PasswordEncoder`（`EmployeeService`）
- 演習 4-1：2. `findAll` → `select … from employees`、`By` の後ろが空なので WHERE なし、`OrderByEmployeeCodeAsc` → `order by e1_0.employee_code`、`@EntityGraph` → `left join departments`。3. `… where department_id = ? order by hired_on desc`、`select count(…) from employees where role = ?`

### 05

- 演習 3-1：1. `ResourceNotFoundException` を `handleNotFound` が受け、`ErrorResponse.of(404, e.getMessage())` で作る。2. 想定外のエラー（バグ）を 500 で返すため。詳しい原因（スタックトレース、SQL、内部のクラス名）を返すと、攻撃の手がかりを与えてしまうため、ログにだけ出す。3. `404`・`部署（ID: 99）が見つかりません`

### 06

- 演習 1-1：`500`・`システムエラーが発生しました`。ログには `insert into employees` が出ているが、テーブルには残っていない（ロールバック）。`create` の `@Transactional` を外すと、クラスに付けた `@Transactional(readOnly = true)` が効いて、INSERT が `Connection is read-only. Queries leading to data modification are not allowed` で失敗し、500 になる（2026-10-10 に確かめた）。「エラーなのに社員が登録されてしまう」と答えても、トランザクションの考え方としては正しいので可。readOnly の話まで答えられなくてよい
- 演習 3-1：`getId()`・`getCode()`・`getName()`、`DepartmentResponse(Long id, String code, String name)`

## ch05-01

```
ブラウザ
  │ GET /api/employees/3
  ▼
EmployeeController.detail(id = 3)
  │ employeeService.findById(3)
  ▼
EmployeeService.findById(id = 3)
  │ employeeRepository.findWithDepartmentById(3)
  ▼
EmployeeRepository.findWithDepartmentById（Spring Data JPA）
  │ select … from employees e1_0 left join departments d1_0 on d1_0.id=e1_0.department_id where e1_0.id=?
  ▼
Optional<Employee>（鈴木 一郎、部署は開発部）
  │ .map(EmployeeResponse::from)
  ▼
EmployeeResponse → Controller が返す → JSON（200）
```

99 の場合は、`Optional.empty()` → `orElseThrow` で `ResourceNotFoundException` → `GlobalExceptionHandler.handleNotFound` → 404 の JSON。Controller の `return` には戻らない、ことに気づいていればよい。

## ch05-02

| 順番 | どこで | データの形 | 中身の例 |
|---|---|---|---|
| 1 | ブラウザ → サーバー | JSON | `{"employeeCode":"E031","name":"…","password":"password123","departmentId":2,…}` |
| 2 | `EmployeeController.create` | `EmployeeForm` | 同じ項目。`password` は入力されたそのもの |
| 3 | `EmployeeService.create`（重複の確認、部署を探す） | `Department` | 開発部（id 2） |
| 4 | `new Employee(…)` | `Employee` | `passwordHash` は `$2a$10$…`、`department` は 3 の Department、`id` はまだ `null` |
| 5 | `employeeRepository.save` | INSERT | `id` が振られる |
| 6 | `EmployeeResponse.from` | `EmployeeResponse` | `departmentId`・`departmentName` に平らにする。パスワードなし |
| 7 | サーバー → ブラウザ | JSON（201） | `{"id":29,…,"departmentName":"開発部",…}` |

質問：1. Form だけ：`password`、`departmentId`。Entity だけ：`id`、`passwordHash`、`department`。入力と保存で必要なものが違うため。2. ハッシュでも、返すと総当たりで元のパスワードを調べる手がかりになる。画面にも不要。3. `Employee` は `Department` のオブジェクトを持つ（`@ManyToOne`）ため。存在しない部署なら 404 にする（R-06）ため。4. 分かりやすいメッセージを 409 で返すため（UNIQUE 制約の違反は、そのままだと 500 になる）

## ch05-05

2. の答えの例：Entity（`Department` はすでにある）→ Repository → DTO（`DepartmentResponse`）→ Service → Controller。**DB に近い側から作る** と、作ったものをすぐ次のクラスで使えるため。逆（Controller から）でも、理由を説明できれば可。

## ch05-06

1. `EmployeeRepository` に `findByNameContainingAndRoleOrderByEmployeeCodeAsc(String name, Role role)` を足し、Service で `role == null` なら今のメソッド、そうでなければ新しいメソッドを呼ぶ。Controller は `@RequestParam(required = false) Role role`。テストの `when(employeeService.findAll("山"))` を `findAll("山", null)` などに直していること
2. 0人。Spring Data JPA は `Containing` に渡した値の `%`・`_` をエスケープする（SQL は `where e1_0.name like ? escape '\'`）ため、`%` という文字そのものを含む氏名を探している。自分で `LIKE` を組み立てる場合（`@Query` や MyBatis）は、エスケープしないと `%` で全員が返ってしまう、まで書けていれば十分
