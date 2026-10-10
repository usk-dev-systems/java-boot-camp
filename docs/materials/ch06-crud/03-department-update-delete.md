# 03 部署の更新・削除（11/27）

## このテーマの目標

- 更新の API を作り、Entity の値を変えるだけで UPDATE が実行される理由を説明できる
- 「ほかのデータから使われていたら削除できない」ルールを実装できる
- 削除の API を、204 で返せる

---

## 1. 仕様

### API

| メソッド | パス | 内容 | 成功 |
|---|---|---|---|
| POST | `/api/departments/{id}/update` | 更新。受け取る形・返す形は登録と同じ | 200 |
| DELETE | `/api/departments/{id}` | 削除。返す本文はなし | **204** |

### ルールとエラー

| ID | 内容 | ステータス | メッセージ |
|---|---|---|---|
| R-10・R-11 | 入力チェックは登録と同じ | 400 | 登録と同じ |
| R-13 | 部署コードが、**自分以外の** 部署と重複していたら | 409 | `部署コード D01 はすでに使われています` |
| R-14 | 所属する社員がいる部署は、削除できない | 409 | `所属する社員がいるため削除できません` |
| — | その ID の部署がない（更新・削除とも） | 404 | `部署（ID: 99）が見つかりません` |

- 更新では、部署コードを **変えずに** 部署名だけ変えることができます（自分自身とは重複しない扱い）

Issue のタイトル：`部署の更新・削除（F04）`。ブランチ：`feature/{番号}-department-update-delete`（ch06-01 の PR がマージされてから作る）。

## 2. 更新

### Entity に、値を変えるメソッドを足す

`Department` には setter がありません。値を変える手段を **必要な分だけ** 用意します。

```java
public void update(String code, String name) {
    this.code = code;
    this.name = name;
}
```

> setter をすべての項目に付けると、どこからでも好きな値に変えられてしまいます。「更新する」という操作の単位でメソッドを用意すると、どこで値が変わるかを追いやすくなります。

### Service の update

流れは次のとおりです。

```
① ID で部署を探す。なければ 404（findById と同じ処理）
② 部署コードが、自分以外の部署と重複していないか確かめる。重複していたら 409
③ department.update(…) で値を変える
④ DepartmentResponse で返す
```

②の「自分以外の部署と」は、Repository のメソッド名で表せます。

```java
boolean existsByCodeAndIdNot(String code, Long id);   // WHERE code = ? AND id <> ?
```

`Not` は「〜ではない」です。`existsByCode` だけだと、部署コードを変えずに部署名だけ更新したときに、**自分自身と重複している** と判定されてしまいます。

### save を呼ばなくても UPDATE される

③で値を変えた後、`departmentRepository.save(department)` を呼ぶ必要はありません。

```
@Transactional の付いた update が始まる
  → findById で取り出した Department は、JPA が「見張っている」状態になる
  → department.update(…) で値を変える
  → メソッドが終わり、COMMIT する直前に、JPA が「取り出したときと値が変わった」ことに気づく
  → UPDATE departments SET code=?, name=? WHERE id=? を自動で実行する
```

これを **変更の自動検出**（dirty checking）と呼びます。ただし、**`@Transactional` が付いていないと、この仕組みは働きません**。

> `save` を呼んでも動きは同じなので、呼んでもかまいません。チームの書き方に合わせます。このアプリのお手本は、呼ばない書き方です。

### 同じ処理をまとめる

`findById`・`update`・`delete` の3つで、「ID で部署を探し、なければ 404」が必要です。同じコードを3回書かずに、`private` のメソッドにまとめるとよいでしょう。

```java
private Department getDepartment(Long id) {
    return departmentRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("部署（ID: " + id + "）が見つかりません"));
}
```

### Controller

```java
@PostMapping("/{id}/update")
public DepartmentResponse update(@PathVariable Long id, @Valid @RequestBody DepartmentForm form) {
    ...
}
```

URL の ID と、本文の JSON の両方を受け取ります。

## 3. 削除

### 所属する社員がいたら削除できない（R-14）

部署を削除する前に、「この部署に所属する社員がいるか」を確かめます。社員のテーブルのことなので、**`EmployeeRepository` に** メソッドを足します。

```java
boolean existsByDepartmentId(Long departmentId);   // employees に department_id = ? の行があるか
```

`Employee` には `departmentId` というフィールドはなく、`department`（`Department` のオブジェクト）があります。Spring Data JPA では、`DepartmentId` と書くと「`department` の `id`」とたどってくれます。

`DepartmentService` で `EmployeeRepository` を使うには、コンストラクタで受け取ります（Ch5 の 03 の DI）。

> DB にも外部キーの制約があるので、確かめなくても、社員がいる部署の削除は DB で止まります。ただし、そのままだと **500** になり、画面には「システムエラー」としか出ません。**利用者に理由が分かるメッセージを返すために、先に確かめます**（`EmployeeService` の社員番号の重複の確認と同じ考え方）。

### 204 で返す

削除が成功したとき、返すデータはありません。「成功したが、返す本文はない」ことを表すのが **204 No Content** です。

```java
@DeleteMapping("/{id}")
@ResponseStatus(HttpStatus.NO_CONTENT)
public void delete(@PathVariable Long id) {
    ...
}
```

戻り値を `void` にし、`@ResponseStatus` で 204 を指定します。

Service では、`departmentRepository.delete(department)` で削除します。削除したら、INFO のログを出します。

## 4. 確かめる（30分）

| # | 確かめること | 結果 |
|---|---|---|
| 1 | 画面で D05 を「編集」し、部署名を「総務課」にして「更新する」 | 一覧の部署名が変わる |
| 2 | `POST /api/departments/5/update`：`{"code":"D05","name":"総務課"}`（コードはそのまま） | `200` |
| 3 | `POST /api/departments/5/update`：`{"code":"D01","name":"総務課"}` | `409`・`部署コード D01 はすでに使われています` |
| 4 | `POST /api/departments/99/update`：正しい JSON | `404` |
| 5 | `DELETE /api/departments/2`（開発部。社員がいる） | `409`・`所属する社員がいるため削除できません` |
| 6 | `DELETE /api/departments/4`（経理部。社員がいない） | `204`。本文なし |
| 7 | 6 をもう一度 | `404` |
| 8 | 画面で D05 を削除する | 一覧から消える |
| 9 | `.\mvnw.cmd test` | `BUILD SUCCESS` |

curl で DELETE を送るときは、`-X DELETE` を付けます。

```powershell
curl.exe -i -X DELETE http://localhost:8080/api/departments/4
```

> 削除した経理部は、アプリを起動し直すと元に戻ります（起動のたびに data.sql が実行されるため）。

---

課題：[assignments.md](assignments.md) の **ch06-03** は、この 03 の内容そのものです。

次へ：[04 申請種別を作る](04-request-type.md)
