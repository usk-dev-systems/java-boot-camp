# Ch6 課題のヒント

いきなり全部読まずに、詰まったところだけ1段ずつ開いてください。

## ch06-01

<details><summary>ヒント1：Repository のメソッド名</summary>

- 一覧：`findAllByOrderByCodeAsc()`（社員の `findAllByOrderByEmployeeCodeAsc` と同じ形。項目名を `Code` にする）
- 重複の確認：`existsByCode(String code)`

</details>

<details><summary>ヒント2：DepartmentForm の入力チェック</summary>

社員番号（F03）と同じ考え方です。

- `@NotBlank`：空はだめ
- `@Pattern`：英数字だけ。空のときにメッセージが2つ出ないよう、正規表現は空文字も通す形にする（`*` は「0回以上」）
- `@Size(max = 10)`：10文字まで

「10文字以内の英数字で入力してください」のメッセージは、`@Pattern` と `@Size` の両方に同じ文を書きます。

</details>

<details><summary>ヒント3：画面の部署の一覧が「まだ実装されていません」のまま</summary>

- `@RequestMapping("/api/departments")` のつづり（`department` と `departments`）
- `@RestController` を付け忘れていないか
- アプリを起動し直したか
- ブラウザの開発者ツール（Ch4）で、`/api/departments` のステータスコードを見る

</details>

## ch06-02

<details><summary>ヒント：git merge develop をしても conflict が起きない</summary>

- 講師の変更が、まだ develop にマージされていない可能性があります。講師からの連絡を待ってください
- `git switch develop` → `git pull` を忘れていないか確かめてください。手元の develop が古いままだと、講師の変更が入っていません

</details>

## ch06-03

<details><summary>ヒント1：update で値が変わらない</summary>

- Service の `update` に `@Transactional` が付いているか（クラスの `readOnly = true` のままだと、変更が DB に書かれない）
- `department.update(…)` を呼んでいるか

</details>

<details><summary>ヒント2：削除の API が 200 になる / 本文が返る</summary>

戻り値を `void` にし、`@ResponseStatus(HttpStatus.NO_CONTENT)` を付けます。

</details>

<details><summary>ヒント3：existsByDepartmentId が動かない</summary>

`EmployeeRepository` に書いているか確かめてください（`DepartmentRepository` ではありません。調べるのは社員のテーブルです）。`DepartmentService` のコンストラクタで `EmployeeRepository` を受け取っているかも確かめます。

</details>

## ch06-04

<details><summary>ヒント1：作るファイル</summary>

部署と同じ6つです：`entity/RequestType.java`、`repository/RequestTypeRepository.java`、`dto/RequestTypeForm.java`、`dto/RequestTypeResponse.java`、`service/RequestTypeService.java`、`controller/RequestTypeController.java`。Entity は、`Department` の作りをまねます（`@Entity`・`@Table`・`@Id`・`protected` の引数なしのコンストラクタ・getter）。

</details>

<details><summary>ヒント2：起動すると Schema validation のエラーになる</summary>

Entity のフィールドとテーブルのカラムが合っていません。`requiresAmount` ↔ `requires_amount` のように、フィールド名が正しいか確かめてください。`@Table(name = "request_types")` のつづりも確かめます。

</details>

<details><summary>ヒント3：requiresAmount を送らないのに、エラーにならない</summary>

Form のフィールドが `boolean`（小文字）になっていませんか？ `boolean` は `null` になれないので、送られてこないと `false` になり、`@NotNull` で確かめられません。`Boolean`（大文字）にします。

</details>

<details><summary>ヒント4：一覧の並び順</summary>

仕様は「id の昇順」です。`findAllByOrderByIdAsc()` と書けます。

</details>

## ch06-05

<details><summary>ヒント1：Controller の書き方</summary>

```java
@GetMapping
public PageResponse<EmployeeResponse> list(@RequestParam(defaultValue = "") String name,
        @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
    // ここで page と size の範囲をそろえてから、PageRequest.of(…) で Pageable を作る
}
```

</details>

<details><summary>ヒント2：範囲をそろえる</summary>

- page：`Math.max(page, 0)`（0 より小さければ 0）
- size：`Math.min(Math.max(size, 1), 100)`（1〜100 に収める）

</details>

<details><summary>ヒント3：テストの直し方</summary>

```java
PageResponse<EmployeeResponse> page = new PageResponse<>(List.of(yamada()), 0, 20, 1, 1);
when(employeeService.findAll(eq("山"), any(Pageable.class))).thenReturn(page);
```

`eq` は `org.mockito.ArgumentMatchers.eq` を static import します。確認の `jsonPath` は、`$.content[0].employeeCode` のようになります。

</details>

## ch06-06

<details><summary>ヒント1：変える場所の答え合わせ</summary>

| ファイル | 何を |
|---|---|
| `schema.sql` | `departments` に `extension` の列 |
| `data.sql` | 部署の INSERT に内線番号 |
| `entity/Department.java` | フィールド、コンストラクタ、`update`、getter |
| `dto/DepartmentForm.java` | フィールド、`@Pattern`、getter・setter |
| `dto/DepartmentResponse.java` | フィールド、コンストラクタ、`from`、getter |
| `service/DepartmentService.java` | `create`・`update` で内線番号を渡す |
| `test/…/EmployeeServiceTest.java` | `new Department(…)` の引数（コンストラクタを変えた影響） |

Controller は変えなくて済みます（Form と Response を受け渡しているだけなので）。

</details>

<details><summary>ヒント2：内線番号の @Pattern</summary>

`@Pattern(regexp = "^\\d{4}$", message = "内線番号は数字4桁で入力してください")`。`null` は合格になるので、任意の項目になります。

</details>

<details><summary>ヒント3：起動すると Schema validation: missing column [extension]</summary>

Entity にフィールドを足したのに、`schema.sql` に列を足していないか、足した schema.sql が別のファイル（`practice/sql/schema.sql`）です。変えるのは `app/src/main/resources/schema.sql` です。

</details>
