# 02 プロジェクトの構成と3つの層（11/18）

## このテーマの目標

- pom.xml に何が書いてあるかを読める
- mvnw でテスト・起動ができる
- Controller・Service・Repository の役割の違いを説明できる
- Debugger で、リクエストが Controller → Service → Repository と進むのを追える

---

## 1. Maven と pom.xml

Ch1 から使ってきた `practice\java` も、Maven のプロジェクトでした。Maven は、

- **使うライブラリ（依存関係）を、インターネットから自動で取ってくる**
- コンパイル・テスト・起動を、決まったコマンドで行う

ための道具です。何を使うかは `pom.xml` に書きます。

### pom.xml を読む

`app\pom.xml` を開いてください。大事なところは3つです。

```xml
<!-- ① 親：Spring Boot の決まった設定をまとめて受け継ぐ。ライブラリのバージョンもここで決まる -->
<parent>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-parent</artifactId>
    <version>4.1.1</version>
</parent>

<!-- ② Java のバージョン -->
<properties>
    <java.version>21</java.version>
</properties>

<!-- ③ 使うライブラリ -->
<dependencies>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-webmvc</artifactId>
    </dependency>
    ...
</dependencies>
```

③ の `dependency` が、使うライブラリです。**starter**（スターター）は、「この用途に必要なライブラリ一式」をまとめたものです。

| artifactId | 用途 | このアプリでの使いどころ |
|---|---|---|
| `spring-boot-starter-webmvc` | Web（HTTP を受けて JSON を返す） | Controller |
| `spring-boot-starter-data-jpa` | DB アクセス | Repository・Entity |
| `spring-boot-starter-validation` | 入力チェック | Form の `@NotBlank` など（05 で学ぶ） |
| `spring-security-crypto` | パスワードのハッシュ化 | 社員の登録 |
| `mysql-connector-j` | MySQL につなぐための部品 | （設定だけで使われる） |
| `spring-boot-starter-webmvc-test` | テスト（`scope` が `test`） | `src/test` のテスト（Ch8 で学ぶ） |

`version` を書いていないのは、① の親が、組み合わせて動くことが確かめられたバージョンを決めてくれるからです。

> ⚠️ ライブラリは、必要になったときに講師と相談してから追加します。勝手に増やすと、動かなくなったり、安全でないライブラリが混ざったりするためです。

### mvnw でテストと起動をする

`mvnw.cmd`（Maven Wrapper）は、Maven を PC に入れなくても、決まったバージョンの Maven を自動で取ってきて動かすスクリプトです。

IntelliJ の下の **Terminal** を開き（`Alt + F12`）、`app` フォルダで実行します。

```powershell
cd C:\dev\java-bootcamp-learner\app
.\mvnw.cmd test
```

✅ 最後に次のように出れば、テストがすべて成功しています。

```
[INFO] Tests run: 13, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

> 初回は、Maven とライブラリのダウンロードで数分かかります。

| コマンド | すること |
|---|---|
| `.\mvnw.cmd test` | コンパイルして、テストを実行する |
| `.\mvnw.cmd spring-boot:run` | アプリを起動する（止めるのは `Ctrl + C`） |

IntelliJ の ▶ で起動しても、mvnw で起動しても、動くアプリは同じです。**PR を出す前には、必ず `.\mvnw.cmd test` でテストがすべて成功することを確かめます**（[完了の定義](../rules/definition-of-done.md) の 8）。

> ▶ で起動するときは、テストのコードはコンパイルされません。そのため、「アプリは動くのに、テストがコンパイルエラー」ということが起こります。mvnw でテストを実行すると気づけます。

## 2. 3つの層

社員の機能は、役割ごとに3つのクラスに分かれています。

```
行き：ブラウザ ─HTTP─▶ EmployeeController ─▶ EmployeeService ─▶ EmployeeRepository ─SQL─▶ MySQL
帰り：ブラウザ ◀─JSON─ EmployeeController ◀─ EmployeeService ◀─ EmployeeRepository ◀─────  MySQL
```

| 層 | クラス | 役割 | たとえ（レストラン） |
|---|---|---|---|
| **Controller** | `EmployeeController` | HTTP の受け口。URL とメソッドで受け取り、Service を呼び、結果を返す | 注文を聞いて、料理を運ぶ店員 |
| **Service** | `EmployeeService` | 業務のルール。「社員番号の重複はだめ」などを確かめる | 調理する料理人 |
| **Repository** | `EmployeeRepository` | DB とのやり取り | 食材の倉庫番 |

### なぜ分けるのか

- **Controller に業務のルールを書かない**：同じルールを、別の API や画面からも使えるようにするため
- **Service に HTTP や SQL のことを書かない**：ルールだけに集中でき、テストしやすくなるため（Ch8）
- 現場のほとんどの Spring Boot のアプリが、この分け方をしています。**分け方が分かれば、初めて見るアプリでも、どこに何が書いてあるかの見当がつきます**

## 3. Controller を読む

`controller/EmployeeController.java` を開いてください。

```java
@RestController                         // ① このクラスは API の受け口。戻り値は JSON にして返す
@RequestMapping("/api/employees")       // ② このクラスのメソッドは、すべて /api/employees で始まる URL を受け持つ
public class EmployeeController {

    private final EmployeeService employeeService;

    public EmployeeController(EmployeeService employeeService) {   // ③ 03 で学ぶ（DI）
        this.employeeService = employeeService;
    }

    @GetMapping                          // ④ GET /api/employees
    public List<EmployeeResponse> list() {
        return employeeService.findAll();
    }

    @GetMapping("/{id}")                 // ⑤ GET /api/employees/3 など。{id} の部分を引数で受け取る
    public EmployeeResponse detail(@PathVariable Long id) {
        return employeeService.findById(id);
    }

    @PostMapping                         // ⑥ POST /api/employees
    @ResponseStatus(HttpStatus.CREATED)  //    成功したら 201
    public EmployeeResponse create(@Valid @RequestBody EmployeeForm form) {   // 本文の JSON を EmployeeForm に変換して受け取る
        return employeeService.create(form);
    }
}
```

| アノテーション | 意味 |
|---|---|
| `@GetMapping` / `@PostMapping` | どのメソッドの HTTP を受け持つか |
| `@PathVariable` | URL の一部（`/{id}`）を引数で受け取る |
| `@RequestBody` | リクエストの本文（JSON）を、Java のオブジェクトに変換して受け取る |
| `@ResponseStatus` | 成功したときのステータスコード（書かなければ 200） |

戻り値の `EmployeeResponse` や `List<EmployeeResponse>` は、Spring が **自動で JSON に変換** して返します。Ch4 で見た JSON の項目名（`employeeCode` など）は、`EmployeeResponse` の getter の名前から作られています。

### 演習 3-1（10分）

1. Ch4 で、社員を PUT で更新しようとすると 405 になりました。なぜか、`EmployeeController` を見て説明してください
2. `GET /api/employees/abc` を送ると、どうなると思いますか？ 予想してから、ブラウザで確かめてください（ヒント：`Long id`）

## 4. Service と Repository を眺める

`service/EmployeeService.java` の `findById` を見てください。

```java
public EmployeeResponse findById(Long id) {
    return employeeRepository.findWithDepartmentById(id)          // ① DB から社員を探す（見つからないかもしれない）
            .map(EmployeeResponse::from)                          // ② 見つかったら、返す形（Response）に変える
            .orElseThrow(() -> new ResourceNotFoundException(     // ③ 見つからなければ、例外を投げる
                    "社員（ID: " + id + "）が見つかりません"));
}
```

Ch2 で学んだ `Optional` と、メソッド参照（`EmployeeResponse::from`）が使われています。③ の例外は、最終的に Ch4 で見た `404`・`社員（ID: 99）が見つかりません` になります（どうやって 404 になるかは 05 で読みます）。

`repository/EmployeeRepository.java` は **interface** で、中身（実装）がありません。

```java
public interface EmployeeRepository extends JpaRepository<Employee, Long> {
    @EntityGraph(attributePaths = "department")
    Optional<Employee> findWithDepartmentById(Long id);
    ...
}
```

それでも動くのは、**Spring Data JPA が、メソッドの名前から SQL を作って、実装を自動で用意する** からです。詳しくは 03 で読みます。

## 5. Debugger で処理を追う（90分）

コードを上から読むだけでは、実際にどの順番で動いているかが分かりにくいものです。Ch2 で使った Debugger で、リクエストが届いてから返るまでを追いかけます。

### 手順

1. アプリが起動していたら、■ Stop で止める
2. ブレークポイントを置く（行番号の右をクリックして、赤い丸を付ける）

   | ファイル | 行 |
   |---|---|
   | `EmployeeController` | `detail` の `return employeeService.findById(id);` |
   | `EmployeeService` | `findById` の `return employeeRepository...` |

3. `ShinseiApplication` の `main` の左の ▶ → **Debug 'ShinseiApplication.main()'**（虫のアイコン）
4. ブラウザで http://localhost:8080/api/employees/3 を開く
5. IntelliJ が前に出てきて、`EmployeeController` の行で止まる（ブラウザは読み込み中のまま）

### 止まったら見るところ

| 操作 | キー | すること |
|---|---|---|
| Variables の欄 | — | `id` の値が `3` になっているか見る |
| Step Into | `F7` | 呼んでいるメソッドの中に入る |
| Step Over | `F8` | 次の行に進む（メソッドの中には入らない） |
| Step Out | `Shift + F8` | 今のメソッドを最後まで実行して、呼び出し元に戻る |
| Resume | `F9` | 次のブレークポイントまで進む |

6. `F9` で `EmployeeService` の行まで進む
7. `F8` で1行進めると、Variables に戻り値が出る。中身を開いて、`employeeCode`・`name`・`departmentName` を確かめる
8. `F9` で最後まで進めると、ブラウザに JSON が表示される

### 演習 5-1（20分）

1. 画面の左下の **Frames**（呼び出しの履歴）を見てください。`EmployeeController.detail` の下に、どんな名前が並んでいますか？ 自分で書いていないクラス（`DispatcherServlet` など）は、何をしていると思いますか？
2. http://localhost:8080/api/employees/99 で同じことをして、`orElseThrow` のところで何が起きるかを `F8` で追ってください。ブラウザには何が返りますか？
3. 社員の一覧の画面（`employees.html`）を開くと、どのブレークポイントで止まりますか？ 止まらないなら、どこにブレークポイントを置けば止まりますか？

> 調べ終わったら、ブレークポイントを外して（赤い丸をクリック）、■ Stop で止めておきます。ブレークポイントを付けたままだと、画面が止まったままに見えます。

---

課題：[assignments.md](assignments.md) の **ch05-01** に取り組みましょう。

次へ：[03 DI・Entity・DTO・JPA](03-di-entity-dto-jpa.md)
