# 06 内部構成

## 1. 技術スタック

| 項目 | 内容 |
|---|---|
| Java | 21 |
| Spring Boot | **4.1.1**（2026-10-09 時点の 4.1 系の最新。全体設計 §7） |
| 依存（starter） | `spring-boot-starter-webmvc`、`-data-jpa`、`-validation`、`-security`（**学習者版では Ch7 の配付 PR で追加**）、テスト用の `-webmvc-test`・`-security-test`。学習者版は Ch5 の時点から `spring-security-crypto`（パスワードのハッシュ化だけのライブラリ）を入れておく（社員登録でパスワードをハッシュ化するため） |
| DB ドライバ | MySQL Connector/J |
| ビルド | Maven（Maven Wrapper `mvnw` を同梱） |
| Lombok | **使わない**（初学者に getter などを見える形で読ませるため。Lombok を読む練習は Ch5 の推奨で別に行う） |

## 2. パッケージ構成

ルートパッケージは `com.example.shinsei`。**役割（層）ごと** にパッケージを分ける（全体設計 §15.4）。

```
com.example.shinsei
├── ShinseiApplication.java          # 起動クラス
├── controller/                      # HTTP の受け口。入力を受け取り、Service を呼び、結果を返す
├── service/                         # 業務ルール。トランザクションの単位
├── repository/                      # DB とのやり取り（Spring Data JPA の interface）
├── entity/                          # テーブルと対応するクラス
├── dto/                             # 画面・API とやり取りする形（Form・Response）
├── exception/                       # 独自の例外と、共通の例外処理
├── security/                        # ログイン中の社員の情報、権限の判定（Ch7）
└── config/                          # 設定（SecurityConfig など）
```

## 3. クラスの一覧（完成版）

| 機能 | controller | service | repository | entity | dto |
|---|---|---|---|---|---|
| 社員 | EmployeeController | EmployeeService | EmployeeRepository | Employee、Role（enum） | EmployeeForm、EmployeeResponse |
| 部署 | DepartmentController | DepartmentService | DepartmentRepository | Department | DepartmentForm、DepartmentResponse |
| 申請種別 | RequestTypeController | RequestTypeService | RequestTypeRepository | RequestType | RequestTypeForm、RequestTypeResponse |
| 申請 | ApprovalRequestController | ApprovalRequestService | ApprovalRequestRepository | ApprovalRequest、RequestStatus（enum） | ApprovalRequestForm、DecisionForm、ApprovalRequestResponse |
| 承認履歴（発展） | （ApprovalRequestController に含める） | （ApprovalRequestService に含める） | ApprovalHistoryRepository | ApprovalHistory、HistoryAction（enum） | ApprovalHistoryResponse |
| 経費集計（発展） | ReportController | ReportService | （ApprovalRequestRepository の `@Query`） | — | MonthlyExpenseResponse |
| 認証 | AuthController（`/api/me`） | LoginUserDetailsService | （EmployeeRepository） | — | （EmployeeResponse） |
| 共通 | — | — | — | — | PageResponse、ErrorResponse、FieldErrorResponse |

| パッケージ | クラス |
|---|---|
| exception | ResourceNotFoundException（404）、ConflictException（409）、InputValidationException（400。Service の中で見つけた入力の誤りを、入力欄の名前つきで返す。R-33・R-34・R-43 で使う）、GlobalExceptionHandler（`@RestControllerAdvice`） |
| security | LoginUser（`UserDetails` の実装。社員の ID・部署・ロールを持つ）、JsonAuthenticationHandlers（ログインの成功・失敗を JSON で返す） |
| config | SecurityConfig（URL の制限・ログイン・CSRF）、AppConfig（`PasswordEncoder` と `Clock`。Ch5 から使うので SecurityConfig とは分ける） |

### 層の分担（Ch5 で学習者に説明する内容）

| 層 | 担当 | してはいけないこと |
|---|---|---|
| Controller | URL と HTTP メソッドを受け取り、入力チェック（`@Valid`）をし、Service を呼び、DTO を返す | 業務ルールを書く。Repository を直接呼ぶ |
| Service | 業務ルール（重複チェック、権限、状態の遷移）。`@Transactional` | HTTP のこと（ステータスコードやリクエスト）を知る |
| Repository | DB の読み書き | 業務ルールを書く |
| Entity | テーブルの1行を表す。状態を変えるメソッド（`approve()` など）を持ってよい | 画面の都合（表示名の組み立てなど）を持つ |
| DTO | API の入出力の形。Entity を外に出さないための詰め替え | — |

## 4. 設定（application.yml）

```yaml
spring:
  application:
    name: shinsei
  config:
    import: optional:file:./application-local.yml   # DB のパスワードはここに書く（Git に入れない）
  datasource:
    url: jdbc:mysql://localhost:3306/shinsei
    username: bootcamp
    # password は application-local.yml に書く
  sql:
    init:
      mode: always            # 起動のたびに schema.sql と data.sql を実行して、データを初期状態に戻す
  jpa:
    hibernate:
      ddl-auto: validate      # テーブルは作らせない。Entity とテーブルが合っているかだけ確かめる
    open-in-view: false       # Controller で遅延読み込みをさせない（Ch9 の題材にもなる）
logging:
  level:
    com.example.shinsei: DEBUG
```

`application-local.yml`（学習者が自分で作る。**pom.xml と同じフォルダ** に置く。`.gitignore` 済み）

```yaml
spring:
  datasource:
    password: （Ch3 で作った bootcamp ユーザーのパスワード）
```

- DB の作成と `bootcamp` ユーザーの作成は Ch3 の SQL 教材で行う（root は使わせない）
- 設定ファイルにパスワードを書かない理由を、Ch5 で説明する

## 5. 認証の設計（Ch7）

| 項目 | 内容 |
|---|---|
| 方式 | セッション＋フォームログイン（`formLogin`）。ログイン画面は静的な `login.html` |
| ログインの URL | `POST /api/login`（`loginProcessingUrl`）。成功時は 200 と社員の情報（JSON）、失敗時は 401（JSON）を返す（リダイレクトしない） |
| ログアウト | `POST /api/logout`。成功時は 204 |
| 未ログインで API を呼んだとき | 401 を返す（ログイン画面へのリダイレクトはしない。画面側の api.js がログイン画面に移す） |
| パスワード | BCrypt（`PasswordEncoder`） |
| CSRF | `csrf.spa()`。Cookie `XSRF-TOKEN` → ヘッダー `X-XSRF-TOKEN` |
| URL の制限 | 静的ファイルと `login.html`・`POST /api/login` は誰でも。マスタの更新（POST・DELETE の `/api/employees/**`・`/api/departments/**`・`/api/request-types/**`）は ADMIN。承認待ち一覧は MANAGER・ADMIN。それ以外の `/api/**` はログイン済み |
| 申請ごとの権限 | URL では決められない（申請者や部署で変わる）ので、Service で判定する（R-20〜R-22・R-50） |

> 細かい書き方（`csrf.spa()` の正確な使い方、`@WebMvcTest` のパッケージなど）は、Spring Boot 4.1 の公式ドキュメントで確かめてから実装する。

## 6. ログ

- Service の登録・更新・削除・承認・却下で INFO を出す（例：`部署を登録しました: code=D04`）
- 想定外の例外（500）は `GlobalExceptionHandler` で ERROR とスタックトレースを出す
- **パスワードやセッション ID はログに出さない**

## 7. テスト（P9 で作る完成版）

| テストクラス | 種類 | 学習者版での扱い |
|---|---|---|
| EmployeeServiceTest | Mockito（Repository を Mock にする） | Ch4 の配付で届ける（Ch8 で読む） |
| EmployeeControllerTest | `@WebMvcTest` ＋ MockMvc | Ch4 の配付で届ける（Ch8 で読む） |
| DepartmentServiceTest | Mockito | Ch8 で学習者が書く（F10） |
| DepartmentControllerTest | MockMvc | Ch8 で学習者が書く（F11・推奨） |
| RequestTypeServiceTest | Mockito | Ch8 で学習者が書く（F10） |
| ApprovalRequestServiceTest | Mockito。R-20〜R-23・R-33・R-34・R-41〜R-44 を網羅 | Ch10 で学習者が書く（F14） |
| ApprovalRequestControllerTest | MockMvc ＋ 認証済みユーザー | Ch10 で学習者が書く（F17・推奨） |
| SecurityConfigTest | MockMvc。未ログインで 401、権限不足で 403 | Ch7 の講師用の確認だけに使う |

- 社員・部署の Controller のテストは `@AutoConfigureMockMvc(addFilters = false)` で認証を外して書く。こうすると、認証がない Ch5〜Ch6 の学習者版でも同じテストがそのまま動く
- 申請の Controller のテストと SecurityConfigTest は、`SecurityConfig` を読み込み、`user(...)` と `csrf()` を付けて送る
- 完成版の合計：67件（2026-10-10 時点。Content-Type なしの 415 を追加）。わざと不具合を入れて、テストが失敗することも確かめている

## 8. 学習者版の作り方（段階）

完成版（`app-complete/`）から、ファイル単位で取り除いて学習者版を作る（TODO コメントは残さない。全体設計 §18.1）。

| 段階 | 配付する日 | 完成版から取り除いておくもの |
|---|---|---|
| S5（Ch4 の配付で届ける。Ch4 は外から観察するだけで、中身を読むのは Ch5 から） | 11/16 | （pom.xml の Security の starter を `spring-security-crypto` に置き換える）部署の Service・Controller・DTO、申請種別のすべて、申請と承認履歴のすべて（entity・repository・service・controller・dto）、経費集計、認証（security・config の SecurityConfig・AuthController）、Security の依存、`GlobalExceptionHandler` の `AccessDeniedException` の扱い（Security のクラスを使うため。Ch7 で足す）、F02 の検索、F03 の形式チェック、F06 のページング、`departments.extension` のカラム、Employee 以外のテスト |
| S7（Ch7 の開始） | 12/3 | 配付 PR で **追加** する：Security の依存（pom.xml）、`LoginUser`・`LoginUserDetailsService`・`JsonAuthenticationHandlers`（読む部品として）。学習者は `SecurityConfig`・`AuthController`・`GlobalExceptionHandler` の 403 の扱いを書く。取り込んだ直後は画面を開くと Spring Security の標準のログイン画面に移り、API は 401 になる（SecurityConfig がまだないため） |
| S10（Ch10 の開始） | 12/17 | 配付 PR で **追加** する：Ch10 の Issue 一式（`docs/` と GitHub の Issue） |

- `schema.sql`・`data.sql` は S5 から **全テーブル分** を配付する（`extension` のカラムを除く）。Ch3 で全テーブルの SQL を練習済みなので、アプリにテーブルがあっても混乱しない
- 申請の Entity がない状態でも、`ddl-auto: validate` は「Entity があるテーブル」しか確かめないので起動できる
- フロントエンドは S5 から全画面を配付する
- 学習者版は `tools/make-learner-version/make.py` で作る（[説明](../../tools/make-learner-version/README.md)）。S5 で差し替えるファイル：`EmployeeRepository`・`EmployeeService`・`EmployeeController`（名前検索とページングなし）、`EmployeeForm`（形式チェックなし）、`Department`（内線番号なし）、`DepartmentRepository`（メソッドなし）、`GlobalExceptionHandler`（403 の扱いなし）、`pom.xml`（`spring-security-crypto`）、社員のテスト2本

## 9. Ch9 の不具合シナリオの候補（P15 で作る）

完成版（Ch8 終了時点の状態）に差分（patch）を当てて作る。必須10本、推奨・発展3本程度。

| # | 不具合 | 症状 | 調べる手がかり | 区分 |
|---|---|---|---|---|
| B01 | 部署が見つからないときに null をそのまま使う | 存在しない部署 ID で社員登録すると 500 | ログの NullPointerException、スタックトレースの自分のコードの行 | 必須 |
| B02 | Controller の引数に `@Valid` がない | 空の部署名で登録できてしまう、または DB の NOT NULL 違反で 500 | 400 になるはずが 500。ログの SQL エラー | 必須 |
| B03 | `@GetMapping` のパスの打ち間違い | 部署一覧が 404 | 画面の「まだ実装されていません」、パスの見比べ | 必須 |
| B04 | `@RequestBody` の付け忘れ | 登録した部署の値がすべて null | Debugger で Form の中身を見る | 必須 |
| B05 | Entity のカラム名と schema.sql の食い違い | 起動しない | 起動時のログの `Schema-validation: missing column` | 必須 |
| B06 | application-local.yml のパスワード違い | 起動しない | `Access denied for user 'bootcamp'` | 必須 |
| B07 | Service に `@Service` がない | 起動しない | `required a bean of type '...DepartmentService' that could not be found` | 必須 |
| B08 | application.yml のインデントのずれ | 起動しない、または設定が効かない | YAML のエラー、設定値のログ | 必須 |
| B09 | Repository のメソッド名の打ち間違い（派生クエリ） | 起動しない | `No property 'nmae' found for type 'Employee'` | 必須 |
| B10 | 文字列の比較に `==` を使う（例：申請種別のコードで金額の要否を判定する処理を、`requestType.getCode() == "EXPENSE"` と書く） | 経費の申請で、金額がなくても受け付けてしまう | テストの失敗、Debugger で比較の結果を見る（Ch1 の equals の復習） | 必須 |
| B11 | `@Transactional` がなく、状態の更新と履歴の追加の片方だけが保存される | 履歴だけ増えて状態が変わらない | DB を直接見る | 推奨 |
| B12 | JSON の日付の形式違い | 申請で 400 | レスポンスの message、ログの `JsonParseException` 系 | 推奨 |
| B13 | Security の URL 制限の順番の誤り | ADMIN なのにマスタを更新すると 403 | 403 の原因の切り分け | 発展 |

> B10 は当初「部署 ID（Long）を `==` で比べる」としていたが、Java は -128〜127 の Long を同じオブジェクトとして使い回すため、ID の小さいサンプルデータでは不具合が再現しない（2026-10-09、P9 のテストで判明）。そのため文字列の比較に差し替えた。「小さい値ではたまたま動く」こと自体は、Ch9 の講師の補足として話してよい。

> 表の「調べる手がかり」に書いたエラーメッセージは目安。Spring Boot・Hibernate・Jackson の版によって文面が変わるため、P15 で実際に再現して確定する。
