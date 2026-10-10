# 02 Service のテストを書く（12/8）

## このテーマの目標

- 自分が作った Service の、正常系・異常系のテストを書ける
- テストで、本当に不具合を見つけられることを体験する
- `git log -p`・`git blame` で、コードの履歴を調べられる

---

## 1. 何をテストするかを決める（30分）

テストを書く前に、**何を確かめるか** を一覧にします。手がかりは、Service のメソッドと、仕様書のルールです。

`DepartmentService` の場合：

| メソッド | 場合 | 確かめること | 仕様 |
|---|---|---|---|
| `findAll` | 正常 | 部署コード順の一覧を返す | F04 |
| `findById` | 異常 | 部署がなければ `ResourceNotFoundException`（メッセージも） | — |
| `create` | 正常 | 重複していなければ `save` が呼ばれ、登録した部署が返る | F04 |
| `create` | 異常 | 部署コードが重複していれば `ConflictException`、`save` は呼ばれない | R-13 |
| `update` | 正常 | Entity の値が書き換わる | F04 |
| `update` | 異常 | 自分以外に同じ部署コードがあれば `ConflictException` | R-13 |
| `delete` | 正常 | 社員がいなければ `delete` が呼ばれる | F04 |
| `delete` | 異常 | 社員がいれば `ConflictException`、`delete` は呼ばれない | R-14 |

**仕様書のルール（R-13・R-14 など）の1つ1つに、少なくとも1つのテストがある** 状態を目指します。

Issue のタイトル：`部署の Service のテスト（F10）`。ブランチ：`feature/{番号}-department-service-test`。

## 2. テストを書く（180分）

### クラスを作る

`src/test/java/com/example/shinsei/service/DepartmentServiceTest.java` を作ります。`EmployeeServiceTest` と同じ形です。

```java
@ExtendWith(MockitoExtension.class)
class DepartmentServiceTest {

    @Mock
    private DepartmentRepository departmentRepository;

    @Mock
    private EmployeeRepository employeeRepository;      // delete の R-14 で使う

    @InjectMocks
    private DepartmentService departmentService;

    // ここにテストを書く
}
```

`@Mock` にするのは、**`DepartmentService` のコンストラクタが受け取るもの全部** です。

> IntelliJ では、`DepartmentService` のクラス名の上で `Ctrl + Shift + T` → **Create New Test…** で、テストのクラスのひな形を作れます。「Testing library」は **JUnit5** を選びます。

### 1つ目：異常系から書く

最初は、一番簡単な `findById` の異常系を書いてみます。

```java
@Test
@DisplayName("findById：部署がなければ ResourceNotFoundException")
void findById_notFound() {
    // 準備：ID 99 を探しても、見つからないことにする
    when(departmentRepository.findById(99L)).thenReturn(Optional.empty());

    // 実行と確認
    assertThatThrownBy(() -> departmentService.findById(99L))
            .isInstanceOf(ResourceNotFoundException.class)
            .hasMessage("部署（ID: 99）が見つかりません");
}
```

実行して、緑になることを確かめます。

### テストが正しく失敗することを確かめる

**緑になっても、安心しないでください。** そのテストが、本当に不具合を見つけられるかは、まだ分かりません。

1. `hasMessage` の中のメッセージを、わざと1文字変えて実行する → **赤になる** ことを確かめる
2. 元に戻す

> 一度も赤にならないテストは、何も確かめていないかもしれません。「わざと壊して、赤になることを見る」のは、テストを書くときの大事な習慣です。

### 残りを書く

1 の表の残りを、順に書いていきます。書き方の手がかり：

| 確かめたいこと | 書き方 |
|---|---|
| 返ってきた値 | `assertThat(result.getName()).isEqualTo("総務部")` |
| 例外 | `assertThatThrownBy(() -> …).isInstanceOf(…).hasMessage(…)` |
| メソッドが呼ばれた | `verify(departmentRepository).save(any(Department.class))` |
| メソッドが呼ばれなかった | `verify(departmentRepository, never()).save(any())` |
| Entity の値が書き換わった（update） | Repository の Mock が返した Entity を変数に入れておき、`update` の後にその Entity の値を確かめる |

テストのデータを作る道具（`department(…)`・`form(…)`）も、`EmployeeServiceTest` と同じように作ると、テストが短くなります。

### 演習 2-1（30分）：テストで不具合を見つける

テストを書き終えたら、試してください。

1. `DepartmentService.delete` の、R-14 の確認（`existsByDepartmentId` の `if` の3行）を、一時的に消す
2. `.\mvnw.cmd test` を実行する。どのテストが、どんなメッセージで失敗しますか？
3. 元に戻す（`git restore` でも戻せる）

次のような結果になるはずです（行番号は、自分のテストによって違います）。

```
[ERROR] Failures:
[ERROR]   DepartmentServiceTest.delete_hasEmployees:125
[ERROR] Errors:
[ERROR]   DepartmentServiceTest.delete_success » UnnecessaryStubbing
[ERROR] Tests run: …, Failures: 1, Errors: 1, Skipped: 0
```

上のほうに、失敗の詳しい内容が出ています。

```
Expecting code to raise a throwable.
	at com.example.shinsei.service.DepartmentServiceTest.delete_hasEmployees(DepartmentServiceTest.java:125)
```

「例外が投げられるはずなのに、投げられなかった」という意味です。**誰かが R-14 の確認をうっかり消しても、テストが教えてくれる** ことが分かります。

`delete_success` の `UnnecessaryStubbing` は、「`existsByDepartmentId` の戻り値を `when` で決めたのに、一度も呼ばれなかった」という Mockito からの知らせです。これも、「呼ばれるはずの確認が呼ばれていない」ことに気づかせてくれています（03 で詳しく説明します）。

## 3. コードの履歴を調べる：git log -p と git blame（40分）

テストを書いていると、「このコードは、なぜこうなっているのか」を知りたくなることがあります。Git は、**誰が、いつ、なぜ** 変えたかを記録しています。

### git log -p：ファイルの変更の履歴

```powershell
git log -p -- app/src/main/java/com/example/shinsei/service/DepartmentService.java
```

そのファイルを変えたコミットが、新しい順に、変更の中身（`+` が足した行、`-` が消した行）と一緒に表示されます。`q` で終わります。

| よく使う形 | 意味 |
|---|---|
| `git log --oneline` | コミットを1行ずつ |
| `git log --oneline -- ファイル` | そのファイルを変えたコミットだけ |
| `git log -p -- ファイル` | 変更の中身も |

### git blame：行ごとに、最後に変えたコミット

```powershell
git blame app/src/main/java/com/example/shinsei/repository/DepartmentRepository.java
```

各行の左に、その行を最後に変えたコミットの番号・人・日時が出ます。

IntelliJ では、行番号の上で右クリック → **Annotate with Git Blame** で、同じものを画面で見られます。行をクリックすると、そのコミットの内容が開きます。

### 演習 3-1（15分）

1. `DepartmentRepository.java` を `git blame` で見てください。`findAllByOrderByCodeAsc` の行と、コメントの行は、誰のどのコミットですか？（Ch6 の conflict の演習を思い出してください）
2. `git log --oneline` で、自分の develop の履歴を見て、Ch5 から今までに、PR のマージ（`Merge pull request …`）がいくつあるか数えてください

> 「blame」は「責める」という意味ですが、人を責めるためではなく、**変更の理由（コミットのメッセージや PR）にたどり着くため** に使います。コミットのメッセージを丁寧に書く理由が、ここにあります。

---

課題：[assignments.md](assignments.md) の **ch08-02** は、この 02 の 1・2 の内容です。

次へ：[03 Mockito を使いこなす](03-mockito.md)
