# 01 既存のテストを読む（12/7 午後）

## このテーマの目標

- テストを実行して、結果を読める
- テストの「準備 → 実行 → 確認」の形を読める
- `EmployeeServiceTest` の各テストが、何を確かめているかを説明できる

---

## 1. テストを実行する（20分）

### IntelliJ で

1. `src/test/java/com/example/shinsei/service/EmployeeServiceTest.java` を開く
2. クラス名の左の ▶ → **Run 'EmployeeServiceTest'**
3. 下に結果が出る。緑のチェック ✓ が付けば成功、赤い ✗ なら失敗

| 実行のしかた | 実行されるもの |
|---|---|
| クラス名の左の ▶ | そのクラスのテストすべて |
| メソッド名の左の ▶ | そのテスト1つだけ |
| `src/test/java` を右クリック → Run 'All Tests' | すべてのテスト |

### mvnw で

```powershell
cd app
.\mvnw.cmd test                                 # すべて
.\mvnw.cmd test "-Dtest=EmployeeServiceTest"    # 1つのクラスだけ
```

> PR を出す前は、必ず **すべて** のテストを実行します。自分の変更が、ほかのテストを壊していないかを確かめるためです。

## 2. テストの形

`EmployeeServiceTest` の最初のテストを見てください。

```java
@Test                                                         // ① これはテストのメソッド
@DisplayName("findById：社員がいれば、その社員の情報を返す")   // ② 結果の画面に表示される説明
void findById_found() {
    // 準備
    Employee yamada = employee(1L, "E001", "山田 太郎", department(1L, "D01", "人事部"));
    when(employeeRepository.findWithDepartmentById(1L)).thenReturn(Optional.of(yamada));

    // 実行
    EmployeeResponse response = employeeService.findById(1L);

    // 確認
    assertThat(response.getEmployeeCode()).isEqualTo("E001");
    assertThat(response.getName()).isEqualTo("山田 太郎");
    assertThat(response.getDepartmentName()).isEqualTo("人事部");
}
```

どのテストも、**準備 → 実行 → 確認** の3段で書かれています。

| 段 | すること | この例では |
|---|---|---|
| 準備 | テストに必要なデータや状況を用意する | 山田さんの社員を作り、「Repository に ID 1 を聞かれたら山田さんを返す」と決める |
| 実行 | テストしたいメソッドを **1回だけ** 呼ぶ | `employeeService.findById(1L)` |
| 確認 | 結果が期待どおりかを確かめる | 返ってきた社員番号・氏名・部署名 |

### 確認の書き方（AssertJ）

このアプリのテストは、確認に **AssertJ** という道具を使っています。

```java
assertThat(実際の値).isEqualTo(期待する値);
```

英語の文のように、「（実際の値）が（期待する値）と等しいことを確かめる」と読みます。

| 書き方 | 確かめること |
|---|---|
| `assertThat(x).isEqualTo(y)` | x が y と等しい |
| `assertThat(x).isNull()` / `.isNotNull()` | x が null である / ない |
| `assertThat(x).isTrue()` / `.isFalse()` | x が true / false |
| `assertThat(list).hasSize(3)` | リストの要素が3つ |
| `assertThat(list).extracting(DepartmentResponse::getCode).containsExactly("D01", "D02")` | リストの各要素の code が、この順で D01・D02 |
| `assertThatThrownBy(() -> 処理).isInstanceOf(〇〇Exception.class).hasMessage("…")` | 処理が、その例外を、そのメッセージで投げる |

> JUnit にも `assertEquals(期待する値, 実際の値)` や `assertThrows(…)` という書き方があります。現場のコードでよく見かけます。意味は同じです。このアプリでは、読みやすい AssertJ にそろえています。

## 3. DB を使わないテスト：Mock

`EmployeeService` は、`EmployeeRepository` を使って DB から社員を取り出します。しかし、このテストは **DB に接続していません**。

```java
@ExtendWith(MockitoExtension.class)     // ① Mockito を使う
class EmployeeServiceTest {

    @Mock                                // ② 偽物（Mock）の EmployeeRepository を作る
    private EmployeeRepository employeeRepository;

    @Mock
    private DepartmentRepository departmentRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks                         // ③ 上の Mock たちをコンストラクタに渡して、本物の EmployeeService を作る
    private EmployeeService employeeService;
```

**Mock**（モック）は、本物の代わりに使う偽物です。何もしない代わりに、**「このメソッドがこう呼ばれたら、これを返す」と決めておける** ものです。

```java
when(employeeRepository.findWithDepartmentById(1L)).thenReturn(Optional.of(yamada));
// 「findWithDepartmentById(1L) が呼ばれたら、山田さんを返す」と決める
```

### なぜ Mock にするのか

| | 本物の DB を使う | Mock を使う |
|---|---|---|
| 速さ | DB に接続するので遅い | 一瞬 |
| 準備 | MySQL を起動し、データを入れておく | 不要 |
| 確かめられること | Repository の SQL も含めて全部 | **Service のルールだけ** |
| 異常な状況を作る | 「部署がない」状況を DB に作るのは手間 | `thenReturn(Optional.empty())` と書くだけ |

Service のテストで確かめたいのは、「重複していたら例外」「部署がなければ例外」といった **Service が持つルール** です。Repository が正しい SQL を実行するかは、別の問題です。だから、Repository を Mock にして、Service だけを切り離してテストします。

> Ch5 の 03 で、「DI にすると、テストのときに偽物を渡せる」と書きました。`@InjectMocks` が、まさにそれをしています。

## 4. 異常系のテスト

`findById_notFound` を見てください。

```java
@Test
@DisplayName("findById：社員がいなければ、ResourceNotFoundException を投げる")
void findById_notFound() {
    when(employeeRepository.findWithDepartmentById(99L)).thenReturn(Optional.empty());   // 準備：99 は「いない」

    assertThatThrownBy(() -> employeeService.findById(99L))       // 実行と確認：例外が投げられること
            .isInstanceOf(ResourceNotFoundException.class)
            .hasMessage("社員（ID: 99）が見つかりません");
}
```

| | 意味 | 例 |
|---|---|---|
| **正常系** | 正しい入力・状況で、期待どおりの結果になるか | 社員がいれば、その社員を返す |
| **異常系** | おかしな入力・状況で、決めたとおりに失敗するか | 社員がいなければ、例外を投げる |

**異常系のテストのほうが大事なことも多い** です。正常系は画面で触ればすぐ分かりますが、「重複したとき」「部署がないとき」は、わざと試さないと分かりません。

## 5. 呼ばれたこと・呼ばれなかったことを確かめる

`create_duplicateEmployeeCode` の最後の行を見てください。

```java
verify(employeeRepository, never()).save(any());
```

「`save` は、どんな引数でも（`any()`）、一度も（`never()`）呼ばれていない」ことを確かめています。社員番号が重複していたら、**保存してはいけない** からです。例外が投げられることだけでなく、**保存されていないこと** まで確かめることで、ルールを正確に約束しています。

`create_success` では、`ArgumentCaptor` という道具で、`save` に渡された社員を取り出して中身を確かめています。

```java
ArgumentCaptor<Employee> saved = ArgumentCaptor.forClass(Employee.class);
verify(employeeRepository).save(saved.capture());                              // save に渡されたものを捕まえる
assertThat(saved.getValue().getPasswordHash()).isEqualTo("ハッシュ化された値");  // パスワードはハッシュになっているか
```

> `ArgumentCaptor` は、今は「渡されたものを取り出す道具」と読めれば十分です（発展）。

## 6. テストのためのデータを作る道具

テストの最後に、`department(…)`・`employee(…)`・`form(…)` という `private static` のメソッドがあります。どのテストでも使うデータを、短く作るための道具です。

```java
private static Department department(Long id, String code, String name) {
    Department department = new Department(code, name, null);
    // ID は DB が振る値なので setter がない。テストでは ReflectionTestUtils で直接入れる
    ReflectionTestUtils.setField(department, "id", id);
    return department;
}
```

`ReflectionTestUtils.setField` は、private のフィールドに、無理やり値を入れる道具です。**テストでだけ** 使います。

---

課題：[assignments.md](assignments.md) の **ch08-01** に取り組みましょう。

次へ：[02 Service のテストを書く](02-service-test.md)
