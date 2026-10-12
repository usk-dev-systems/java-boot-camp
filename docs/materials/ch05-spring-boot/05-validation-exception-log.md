# 05 入力チェック・例外処理・ログ（11/24）

## このテーマの目標

- Bean Validation のアノテーションで、入力チェックを追加できる
- 入力チェックに違反したとき、どうやって 400 と `fieldErrors` が返るかを説明できる
- 共通の例外処理（`@RestControllerAdvice`）が何をしているかを説明できる
- ログのレベルを使い分けて読める

---

## 1. 入力チェック（Bean Validation）

`dto/EmployeeForm.java` には、項目ごとにアノテーションが付いています。

```java
@NotBlank(message = "氏名を入力してください")
@Size(max = 50, message = "氏名は50文字以内で入力してください")
private String name;
```

これは「氏名は空にできない、50文字まで」という決まりです。Controller の引数に `@Valid` が付いていると、Spring が **メソッドを呼ぶ前に** この決まりを確かめます。

```java
public EmployeeResponse create(@Valid @RequestBody EmployeeForm form) {
```

### よく使うアノテーション

| アノテーション | 決まり | 使う型 |
|---|---|---|
| `@NotNull` | `null` でない | 何でも |
| `@NotBlank` | `null` でも、空文字でも、空白だけでもない | 文字列 |
| `@Size(min = , max = )` | 文字数（リストなら要素の数）が範囲内 | 文字列・リスト |
| `@Pattern(regexp = "…")` | 正規表現に一致する | 文字列 |
| `@Email` | メールアドレスの形式 | 文字列 |
| `@Min` / `@Max` / `@Positive` | 数値の範囲 | 数値 |

`message` に書いた文が、そのままエラーのメッセージになります。

- **`null` は、`@NotNull`・`@NotBlank` 以外のチェックでは「合格」として扱われます。** たとえば `@Size(max = 50)` だけだと、`null` は通ります。必須の項目には `@NotNull` か `@NotBlank` を一緒に付けます
- `@Pattern` は、空文字 `""` もチェックします。`@NotBlank` と一緒に付けると、空のときにメッセージが2つ出ることがあります（ch05-04 で扱います）

### 正規表現の基本

`@Pattern` では、**正規表現**（文字の並びの決まりを表す書き方）を使います。

| 書き方 | 意味 | 例 |
|---|---|---|
| `^` / `$` | 先頭 / 末尾 | `^E` は「E で始まる」 |
| `\d` | 数字1文字 | |
| `{3}` | 直前を3回 | `\d{3}` は「数字3文字」 |
| `?` | 直前を、0回か1回（あってもなくてもよい） | |
| `( )` | まとめる | `(E\d{3})?` は「E と数字3文字」が、あってもなくてもよい |
| `[A-Za-z0-9]` | この中のどれか1文字 | |
| `+` | 直前を1回以上 | `[0-9]+` |

> Java の文字列の中では、`\` を `\\` と2つ書きます。正規表現の `^\d{4}$` は、Java では `"^\\d{4}$"` と書きます。

## 2. 違反したら、どうやって 400 になるのか

入力チェックに違反すると、Spring は Controller のメソッドを呼ばずに、**例外**（`MethodArgumentNotValidException`）を投げます。その例外を受け止めて、Ch4 で見た JSON に変えているのが、`exception/GlobalExceptionHandler.java` です。

```java
@RestControllerAdvice                       // ① すべての Controller の例外を、ここでまとめて受け止める
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)   // ② 入力チェックの違反を受け止めたら
    public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException e) {
        List<FieldErrorResponse> fieldErrors = e.getBindingResult().getFieldErrors().stream()
                .map(error -> new FieldErrorResponse(error.getField(), error.getDefaultMessage()))   // ③ 項目名とメッセージの組にする
                .toList();
        return ResponseEntity.badRequest()                                                          // ④ 400 で返す
                .body(new ErrorResponse(400, "入力内容に誤りがあります", fieldErrors));
    }
```

```
POST /api/employees（name が空）
  → Spring が EmployeeForm を確かめる（@Valid）
  → 違反があるので MethodArgumentNotValidException を投げる（create は呼ばれない）
  → GlobalExceptionHandler.handleValidation が受け止める
  → 400 {"status":400,"message":"入力内容に誤りがあります","fieldErrors":[{"field":"name","message":"氏名を入力してください"}]}
```

## 3. 自分で投げる例外

入力チェックのアノテーションでは確かめられないルール（「社員番号がほかの社員と重複していない」など）は、Service で確かめて、自分で例外を投げます。

```java
// EmployeeService.create
if (employeeRepository.existsByEmployeeCode(form.getEmployeeCode())) {
    throw new ConflictException("社員番号 " + form.getEmployeeCode() + " はすでに使われています");
}
```

`exception` フォルダの例外と、`GlobalExceptionHandler` での返し方の対応は次のとおりです。

| 例外 | 投げる場面 | ステータスコード |
|---|---|---|
| `ResourceNotFoundException` | 探したデータがない | 404 |
| `ConflictException` | ほかのデータと矛盾する（重複、使われているものの削除） | 409 |
| `InputValidationException` | アノテーションで書けない入力の誤り（日付の前後など） | 400 |
| （それ以外の想定外の例外） | バグなど | 500 |

Service は、HTTP やステータスコードのことを知りません。「見つからない」「矛盾している」という **業務の言葉で例外を投げるだけ** で、それを HTTP のステータスコードに変えるのは `GlobalExceptionHandler` の仕事です（02 の「なぜ分けるのか」と同じ考え方）。

### 演習 3-1（15分）

1. `GlobalExceptionHandler` の `handleNotFound` を読み、Ch4 で見た `{"status":404,"message":"社員（ID: 99）が見つかりません","fieldErrors":[]}` が、どこで作られているかを説明してください
2. `handleUnexpected` は、何のためにありますか？ 500 のとき、画面には詳しい原因を返さず、ログにだけ出しているのはなぜだと思いますか？
3. 部署が存在しない `departmentId`（例：`99`）で社員を登録すると、何が返りますか？ 予想してから、curl で確かめてください

## 4. ログ

アプリの動きは、ログ（IntelliJ の実行結果の画面に流れる文字）で確かめます。社員を登録すると、次のログが出ます。

```
2026-11-24T10:15:30.123+09:00  INFO 12345 --- [shinsei] [nio-8080-exec-6] c.e.shinsei.service.EmployeeService : 社員を登録しました: employeeCode=E028
```

| 部分 | 意味 |
|---|---|
| `2026-11-24T10:15:30.123+09:00` | 日時 |
| `INFO` | ログのレベル（下の表） |
| `[nio-8080-exec-6]` | 処理しているスレッド（リクエストごとに違う） |
| `c.e.shinsei.service.EmployeeService` | ログを出したクラス（パッケージは頭文字に省略される） |
| `社員を登録しました: employeeCode=E028` | メッセージ |

出しているのは、`EmployeeService` のこの行です。

```java
private static final Logger log = LoggerFactory.getLogger(EmployeeService.class);
...
log.info("社員を登録しました: employeeCode={}", employee.getEmployeeCode());   // {} の部分に、後ろの値が入る
```

### ログのレベル

| レベル | 使う場面 | このアプリの例 |
|---|---|---|
| `ERROR` | 想定外のエラー。すぐに調べる必要がある | `handleUnexpected`（500） |
| `WARN` | 問題になりそうなこと | — |
| `INFO` | 業務の大事な出来事 | 登録・更新・削除をした |
| `DEBUG` | 開発中の調査のための詳しい情報 | リクエストを読み取れなかった理由 |

`application.yml` の `logging.level` で、どのレベルから出すかを決めます。このアプリのクラスは `DEBUG` 以上、それ以外（Spring など）は初期値の `INFO` 以上が出ます。

### ログに出してはいけないもの

- **パスワード、セッション ID、個人情報**。ログは多くの人が見たり、長く保存されたりするためです
- `EmployeeService` で、ログに出しているのが社員番号だけで、パスワードを出していないのはこのためです（コメントにも書いてあります）

> `System.out.println` は使いません。レベルの使い分けができず、どこから出たかも分からないためです。

## 5. 今日つくるもの：社員登録の形式チェック（F03）

今の `EmployeeForm` は、社員番号とメールアドレスが **空でないこと** しか確かめていません。そのため、`X1` や `bad` でも登録できてしまいます。仕様どおりの形式チェックを足します。

| 項目 | 仕様（R-01・R-03） | メッセージ |
|---|---|---|
| 社員番号 | `E` と数字3桁（例：`E028`）。`e028`・`E1234`・`X1` はだめ | `社員番号は「E」と数字3桁で入力してください` |
| メールアドレス | メールアドレスの形式 | `メールアドレスの形式で入力してください` |

**空のときは、これまでどおり `社員番号を入力してください` だけを出し、形式のメッセージは出さない** ことも仕様です（1つの項目にメッセージが2つ並ぶと、利用者が混乱するため）。

詳しい手順は、[assignments.md](assignments.md) の **ch05-04** にあります。04 と同じく、Issue → ブランチ → PR の流れで進めます。

---

課題：[assignments.md](assignments.md) の **ch05-04** に取り組みましょう。

次へ：[06 トランザクション・設定・Lombok](06-transaction-config-lombok.md)
