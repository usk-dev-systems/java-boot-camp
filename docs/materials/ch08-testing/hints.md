# Ch8 課題のヒント

いきなり全部読まずに、詰まったところだけ1段ずつ開いてください。

## ch08-02

<details><summary>ヒント1：create の正常系の書き方</summary>

```java
@Test
@DisplayName("create：部署コードが重複していなければ保存する")
void create_success() {
    when(departmentRepository.existsByCode("D05")).thenReturn(false);

    DepartmentResponse result = departmentService.create(form("D05", "総務部", null));

    verify(departmentRepository).save(any(Department.class));
    assertThat(result.getName()).isEqualTo("総務部");
}
```

`form(…)` は、`DepartmentForm` を作って値を入れる、テスト用の道具のメソッドです（`EmployeeServiceTest` の `form` をまねて作る）。

</details>

<details><summary>ヒント2：update の正常系で、何を確かめる？</summary>

`update` は、Repository から取り出した `Department` の値を書き換えます（Ch6 の 03）。テストでは、`findById` の Mock が返す `Department` を変数に入れておき、`update` を呼んだ後に、**その変数の値** が変わっていることを確かめます。

```java
Department hr = department(1L, "D01", "人事部");
when(departmentRepository.findById(1L)).thenReturn(Optional.of(hr));
when(departmentRepository.existsByCodeAndIdNot("D01", 1L)).thenReturn(false);

departmentService.update(1L, form("D01", "人事総務部", "1001"));

assertThat(hr.getName()).isEqualTo("人事総務部");
```

</details>

<details><summary>ヒント3：delete の正常系で、何を確かめる？</summary>

`delete` は戻り値がないので、`verify(departmentRepository).delete(…)` で、削除が呼ばれたことを確かめます。`findById` で返した Department と同じものが渡されたかを確かめると、より正確です。

</details>

<details><summary>ヒント4：Department の id を入れたい</summary>

`Department` には id の setter がありません。`EmployeeServiceTest` の `department(…)` のように、`ReflectionTestUtils.setField(department, "id", id)` を使います。

</details>

## ch08-03

<details><summary>ヒント1：確かめることの一覧の例（一部）</summary>

| メソッド | 場合 | 確かめること |
|---|---|---|
| `findAll` | 正常 | id 順の一覧を返す |
| `findById` | 異常 | なければ ResourceNotFoundException |
| `create` | 正常 | 重複していなければ save が呼ばれる |
| `create` | 異常 | 重複していれば ConflictException、save は呼ばれない |

残りの `update`・`delete` も、部署と同じ考え方で考えてください。

</details>

<details><summary>ヒント2：演習 4-1 で、どのテストも失敗しない</summary>

`update` の正常系のテストで、「値が書き換わったこと」を確かめていないと、`requestType.update(…)` を消しても気づけません。ch08-02 のヒント2と同じ確かめ方を足します。

</details>

## ch08-04

<details><summary>ヒント1：クラスの形</summary>

```java
@WebMvcTest(DepartmentController.class)
@AutoConfigureMockMvc(addFilters = false)
class DepartmentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private DepartmentService departmentService;
}
```

import は、`EmployeeControllerTest` の上の部分と同じです。

</details>

<details><summary>ヒント2：Service に例外を投げさせる</summary>

- 戻り値があるメソッド：`when(departmentService.findById(99L)).thenThrow(new ResourceNotFoundException("部署（ID: 99）が見つかりません"));`
- 戻り値がないメソッド：`doThrow(new ConflictException("…")).when(departmentService).delete(1L);`

`doThrow` は `org.mockito.Mockito.doThrow` を static import します。

</details>

<details><summary>ヒント3：DELETE のリクエスト</summary>

`MockMvcRequestBuilders.delete` を static import して、`mockMvc.perform(delete("/api/departments/4"))` と書きます。`delete` という名前が、ほかのメソッドとぶつかる場合は、`MockMvcRequestBuilders.delete(…)` と書きます。

</details>
