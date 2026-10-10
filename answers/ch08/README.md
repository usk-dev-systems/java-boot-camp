# Ch8 模範解答（講師用）

学習者には見せない資料です。

## コード

[app/](app/) に、Ch8 で学習者が書くテストを置いています。Ch7 を終えた状態（S5 → ch05 → ch06 → S7-delta → ch07）に重ねます。

| ファイル | 課題 | テストの数 | 備考 |
|---|---|---|---|
| `service/DepartmentServiceTest.java` | ch08-02 | 8 | 完成版と同じ |
| `service/RequestTypeServiceTest.java` | ch08-03 | 7 | 完成版から R-18 のテストを外し、`findAll`・`findById`・`update` の重複・`delete` の正常系を足したもの |
| `controller/DepartmentControllerTest.java` | ch08-04 | 10 | 完成版に、404 のテストと `@ParameterizedTest`（3件）を足したもの |

### 確かめた方法（2026-10-10）

- Ch7 を終えた状態に重ねてテスト：**38件すべて成功**（社員 13 ＋ 部署 Service 8 ＋ 申請種別 Service 7 ＋ 部署 Controller 10）
- 02 の演習 2-1（`DepartmentService.delete` から R-14 の確認を消す）：`DepartmentServiceTest.delete_hasEmployees` が `Expecting code to raise a throwable.` で失敗、`delete_success` が `UnnecessaryStubbing` でエラー（教材に載せたもの）
- 03 の演習 4-1（`RequestTypeService.update` から `requestType.update(…)` を消す）：`update_success` が失敗する（値が書き換わったことを確かめているため）

## ch08-01 の答え

| テスト | 系 | 準備 | 実行 | 確認 | 仕様 |
|---|---|---|---|---|---|
| findById_found | 正常 | `findWithDepartmentById(1L)` が山田さん | `findById(1L)` | 社員番号・氏名・部署名 | — |
| findById_notFound | 異常 | `findWithDepartmentById(99L)` が空 | `findById(99L)` | `ResourceNotFoundException` とメッセージ | — |
| create_success | 正常 | 重複なし、部署あり、`encode` がハッシュを返す | `create(form)` | `save` に渡された社員のパスワードがハッシュ、部署が開発部、返った社員番号 | R-01〜R-08 の正常 |
| create_duplicateEmployeeCode | 異常 | `existsByEmployeeCode("E001")` が true | `create` | `ConflictException` とメッセージ、`save` が呼ばれない | R-08 |
| create_duplicateEmail | 異常 | 社員番号は重複なし、メールアドレスが重複 | `create` | 同上 | R-08 |
| create_departmentNotFound | 異常 | 重複なし、部署が空 | `create` | `ResourceNotFoundException`、`save` が呼ばれない | R-06 |

質問：1. DB がなくても速く動き、Service のルールだけを確かめられ、「部署がない」などの状況を簡単に作れるため。2. 重複のときに保存されていないこと（データが壊れていないこと）を確かめるため。3. 例：`findById` で部署名が返ること、`create` でメールアドレスの重複を確かめる前に社員番号の重複で止まること、など。

## 別解として認めてよいもの

| 別解 | 判断 |
|---|---|
| JUnit の `assertEquals`・`assertThrows` で書く | 可。お手本と書き方をそろえるよう `[want]` |
| 1つのテストで、複数の場合（重複あり・なし）をまとめて確かめる | `[want]`。1つのテストは1つのことを確かめると、失敗したときに原因が分かりやすい |
| `@BeforeEach` で共通のデータを作る | 可。ただし、使わないテストがあると `UnnecessaryStubbing` になるので、`when` は各テストに書く |
| update の正常系で、`verify(departmentRepository).save(…)` を確かめる | **不可**（Service は save を呼ばないので、テストが失敗する）。Ch6 の 03 の「save を呼ばなくても UPDATE される」を思い出させる |
| Controller のテストで、`jsonPath("$.fieldErrors[0].field")` のように順番に頼る | 入力の誤りが1つだけなら可。複数のときは順番が変わることがあるので、`[?(@.field == '…')]` の形にする |
