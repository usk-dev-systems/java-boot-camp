# Ch6 模範解答（講師用）

学習者には見せない資料です。

## コード

[app/](app/) に、Ch6 を終えた時点（F04〜F07）で、Ch5 の解答から変わる・増えるファイルを置いています。**S5 → [answers/ch05/app](../ch05/app/) → この app/ の順に重ねる** と、Ch6 を終えた状態になります。

| ファイル | 課題 | 備考 |
|---|---|---|
| `entity/Department.java` | ch06-03・ch06-06 | `update`、`extension`。ch06-03 の時点では引数2つ（下を参照） |
| `repository/DepartmentRepository.java` | ch06-01・ch06-03 | `findAllByOrderByCodeAsc`・`existsByCode`・`existsByCodeAndIdNot` |
| `dto/DepartmentForm.java`・`DepartmentResponse.java` | ch06-01・ch06-06 | |
| `service/DepartmentService.java` | ch06-01・ch06-03・ch06-06 | |
| `controller/DepartmentController.java` | ch06-01・ch06-03 | |
| `repository/EmployeeRepository.java` | ch06-03・ch06-05 | `existsByDepartmentId`、`Page` を返す名前検索 |
| `entity/RequestType.java` ほか申請種別の5ファイル | ch06-04 | `RequestTypeService` は R-18 なし（Ch10 で足す） |
| `controller/Paging.java`・`EmployeeController.java`・`service/EmployeeService.java` | ch06-05 | `Paging` は完成版と同じ。範囲をそろえる処理を Controller に直接書いてもよい |
| `resources/schema.sql`・`data.sql` | ch06-06 | 学習者用の SQL に `extension` を足したもの |
| `test/…/EmployeeControllerTest.java` | ch06-05 | `list` を `PageResponse` の形に |
| `test/…/EmployeeServiceTest.java` | ch06-06 | `new Department(code, name, null)` |

ほとんどのファイルは、完成版（`app-complete`）と同じです。違うのは、`RequestTypeService`（R-18 がない）、`schema.sql`・`data.sql` の先頭のコメント、テスト2本だけです。

### 課題の途中の形

ch06-01〜03 の時点では、内線番号（F07）がまだないので、次の形になります。

```java
// entity/Department.java（ch06-03 の時点）
public Department(String code, String name) { … }        // 配付のまま
public void update(String code, String name) { … }       // ch06-03 で足す

// service/DepartmentService.java（ch06-01 の時点の create）
Department department = new Department(form.getCode(), form.getName());
```

`DepartmentService` の `blankToNull` は、ch06-06 で内線番号を足すときのもの。`@Pattern` で空文字は 400 になるので、実際には `null` か4桁の数字しか届かず、なくても動く（完成版に合わせて残している）。

### 確かめた方法（2026-10-10）

- S5 に Ch5・Ch6 の解答を重ねてテスト：13件すべて成功
- 解答の本体だけを重ね、`EmployeeServiceTest` を直さないと、`EmployeeServiceTest.java:[140,33] no suitable constructor found for Department(java.lang.String,java.lang.String)`（06 の 5 に載せたもの）
- MySQL につないで起動し、01・03・04・05・06 の「確かめる」の表をすべて curl で確かめた
  - 使われている申請種別の削除は 500。ログの一番下は `java.sql.SQLIntegrityConstraintViolationException: Cannot delete or update a parent row: a foreign key constraint fails (… CONSTRAINT fk_approval_requests_request_type …)`
  - ページングの SQL は `select count(*) …` と `… limit ?,?` の2本
  - `@EntityGraph` を外すと、社員一覧（20件）で、社員の SELECT 1本・件数 1本・部署の SELECT 3本（社員の所属する部署が3つ。同じ部署は1回だけ）
- conflict の演習は、使い捨てのリポジトリで「学習者が ch06-01 のブランチで DepartmentRepository に2つのメソッドを足して push → `deliver.py ch06-conflict` を develop にマージ → 学習者のブランチで `git merge develop`」を流し、02 の本文と同じ conflict が起きることを確かめた

## 別解として認めてよいもの

| 課題 | 別解 | 判断 |
|---|---|---|
| ch06-01 | 一覧を `findAll(Sort.by("code"))` で取る | 可。メソッド名の書き方も知っているか聞く |
| ch06-01 | Response を Java の `record` で書く | 可。お手本と違う書き方なので、理由を説明できればよい |
| ch06-03 | `update` の最後で `save` を呼ぶ | 可。呼ばなくてよい理由（変更の自動検出）を説明できるか聞く |
| ch06-03 | Entity に setter を付けて、Service で1つずつ set する | 可だが `[want]`。「更新という操作の単位でメソッドを作る」意図を伝える |
| ch06-03 | 更新の重複の確認を、`findByCode` で取り出して ID を比べる | 可 |
| ch06-03 | R-14 を `countByDepartmentId(id) > 0` で確かめる | 可。`exists` のほうが、件数を数えないぶん軽いことを伝える |
| ch06-04 | Form の true / false を `boolean` にする | **不可**。04 の 3 の理由（送られないと false になる）。完了の条件の #4 で4つ目のメッセージが出ない |
| ch06-05 | Service で `PageRequest.of` を作る（Controller は int のまま渡す） | 可。どこで範囲をそろえているかを説明できればよい |
| ch06-05 | 範囲をそろえずに `PageRequest.of` に渡す | **不可**。`?page=-1` で 500 になる |
| ch06-06 | コンストラクタを2つ（引数2つと3つ）残し、テストを直さない | 可。PR に理由が書いてあればよい。使われなくなったコンストラクタが残る点は `[ask]` で聞く |

## よく出る質問への答え

- **Department の Entity と Repository が最初からあったのはなぜ？**：社員の Entity が `@ManyToOne` で部署を使うため、S5 の時点で必要だった
- **申請種別の一覧が id 順なのはなぜ？（部署はコード順）**：仕様。申請の画面の選択肢を、登録した順に並べたいため。コードは英語なので、利用者には並びの意味が分かりにくい
- **R-18 は本当に作らなくてよい？**：よい。申請の Entity がないため作れない。Ch10 の Issue で足す（2026-10-10 の決定。全体設計の決定ログ）
