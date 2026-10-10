# 04 Controller のテスト（MockMvc）（12/10・推奨）

## このテーマの目標

- `EmployeeControllerTest` を読み、MockMvc のテストの形を説明できる
- Controller のテストで確かめること（URL・ステータスコード・JSON・入力チェック）と、Service のテストで確かめることの違いを説明できる
- `@ParameterizedTest` で、入力だけ変えた同じテストをまとめられる

---

## 1. Controller のテストで確かめること

| | Service のテスト（02・03） | Controller のテスト（04） |
|---|---|---|
| 確かめること | 業務のルール（重複、存在、削除の条件） | **HTTP の約束**：URL とメソッド、ステータスコード、JSON の形、入力チェック（400）、例外がどのステータスコードになるか |
| Mock にするもの | Repository | **Service** |
| 道具 | Mockito | MockMvc ＋ Mockito |

Controller のテストでは、Service を Mock にして、「Service がこう返したら、Controller はこの HTTP のレスポンスを返す」を確かめます。

## 2. EmployeeControllerTest を読む（60分）

```java
@WebMvcTest(EmployeeController.class)            // ① EmployeeController と、共通の例外処理だけを動かす（DB にはつながない）
@AutoConfigureMockMvc(addFilters = false)        // ② Spring Security のフィルターを外す
class EmployeeControllerTest {

    @Autowired
    private MockMvc mockMvc;                     // ③ HTTP のリクエストを送ったつもりになる道具

    @MockitoBean
    private EmployeeService employeeService;    // ④ Service を Mock にする（Spring の Bean として）
```

| 部分 | 意味 |
|---|---|
| ① `@WebMvcTest` | アプリ全体ではなく、Web の部分（Controller・`GlobalExceptionHandler`・JSON への変換）だけを起動する。速い |
| ② `addFilters = false` | ログインのチェックを外す。**Controller の動きだけ** を確かめたいので。ログインと権限のテストは、別に行う |
| ③ `MockMvc` | 本物のサーバーを起動せずに、HTTP のリクエストを送ったのと同じことができる |
| ④ `@MockitoBean` | Service の偽物を、Spring の Bean として Controller に渡す（02・03 の `@Mock` との違い：Spring が DI で渡すので、`@InjectMocks` は使わない） |

`create_invalid` を見てください。

```java
@Test
@DisplayName("POST /api/employees：入力チェックに違反すれば 400 と、項目ごとのメッセージ。Service は呼ばれない")
void create_invalid() throws Exception {
    String json = """
            {"employeeCode": "", "name": "", "email": "bad", "password": "short",
             "role": "EMPLOYEE", "departmentId": 1, "hiredOn": "2026-10-01"}
            """;

    mockMvc.perform(post("/api/employees")                         // POST /api/employees を
                    .contentType(MediaType.APPLICATION_JSON)       //   Content-Type: application/json で
                    .content(json))                                //   この本文で送ったつもりになる
            .andExpect(status().isBadRequest())                    // 400 が返ること
            .andExpect(jsonPath("$.fieldErrors.length()").value(4))
            .andExpect(jsonPath("$.fieldErrors[?(@.field == 'name')].message").value("氏名を入力してください"));
    verify(employeeService, never()).create(any());                // 入力が間違っていたら、Service は呼ばれないこと
}
```

| 書き方 | 意味 |
|---|---|
| `perform(get("…"))`・`post`・`delete` | リクエストを送る |
| `.contentType(MediaType.APPLICATION_JSON)` | Content-Type のヘッダー（Ch4 の 415 を思い出す） |
| `.content("…")` | 本文 |
| `status().isOk()`・`isCreated()`・`isNoContent()`・`isBadRequest()`・`isNotFound()`・`isConflict()` | 200・201・204・400・404・409 |
| `jsonPath("$.name").value("…")` | JSON の `name` の値 |
| `jsonPath("$[0].code")` | 配列の1つ目の `code` |
| `jsonPath("$.fieldErrors[?(@.field == 'name')].message")` | `fieldErrors` の中で、`field` が `name` のものの `message` |

`"""` で囲んだ文字列（テキストブロック）は、改行や `"` をそのまま書ける Java の書き方です。JSON を書くときに便利です。

> 入力チェック（Form のアノテーション）は、Controller の引数の `@Valid` で働くので、**Controller のテストで確かめます**。Service のテストでは確かめられません。

## 3. 部署の Controller のテストを書く（150分）

Issue のタイトル：`部署の Controller のテスト（F11）`。ブランチ：`feature/{番号}-department-controller-test`。

`DepartmentControllerTest` を作り、次を確かめてください。

| # | リクエスト | Service の Mock の準備 | 確かめること |
|---|---|---|---|
| 1 | `GET /api/departments` | `findAll` が部署1件を返す | 200、`$[0].code` |
| 2 | `POST /api/departments`（正しい JSON） | `create` が登録した部署を返す | 201、`$.id` |
| 3 | `POST /api/departments`（部署名が空、内線番号が `12`） | なし | 400、name と extension のメッセージ、`create` は呼ばれない |
| 4 | `POST /api/departments/1/update` | `update` が更新した部署を返す | 200、`$.name` |
| 5 | `DELETE /api/departments/4` | なし | 204、`delete(4L)` が呼ばれた |
| 6 | `DELETE /api/departments/1` | `delete(1L)` が `ConflictException` を投げる | 409、`$.message` |
| 7 | `GET /api/departments/99` | `findById(99L)` が `ResourceNotFoundException` を投げる | 404、`$.message` |

- 6 は、戻り値のない `delete` に例外を投げさせるので、`doThrow(…).when(…)` を使います（03 の 1）
- 4 のように、引数の1つは決まった値、もう1つは何でもよいときは、`when(departmentService.update(eq(1L), any()))` と書きます（03 の 2）

## 4. @ParameterizedTest：入力だけ変えて同じテストをする（推奨）

部署コードの入力チェック（R-10）を確かめたいとき、`D-1`（記号）・`総務`（日本語）・`ABCDEFGHIJK`（11文字）の3つを試したいとします。テストを3つ書く代わりに、1つにまとめられます。

```java
@ParameterizedTest
@ValueSource(strings = {"D-1", "総務", "ABCDEFGHIJK"})
@DisplayName("POST /api/departments：部署コードが10文字以内の英数字でなければ 400（R-10）")
void create_invalidCode(String code) throws Exception {          // ← @ValueSource の値が1つずつ入る
    mockMvc.perform(post("/api/departments").contentType(MediaType.APPLICATION_JSON)
                    .content("{\"code\": \"" + code + "\", \"name\": \"総務部\"}"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.fieldErrors[0].message").value("部署コードは10文字以内の英数字で入力してください"));
}
```

| 書き方 | 意味 |
|---|---|
| `@ParameterizedTest` | `@Test` の代わりに付ける。値を変えて何回も実行するテスト |
| `@ValueSource(strings = {…})` | 引数に入れる値の一覧 |

実行すると、結果の画面に3つのテストとして表示されます。1つだけ失敗すれば、どの値で失敗したかが分かります。

> ほかに、`@CsvSource({"D-1, 400", "D01, 201"})` のように、入力と期待する結果の組を並べる書き方もあります。

---

課題：[assignments.md](assignments.md) の **ch08-04** は、この 04 の 3・4 の内容です。

これで Ch8 は終わりです。[checklist.md](checklist.md) で振り返りましょう。
