# 03 API

## 1. 共通の決まり

| 項目 | 決まり |
|---|---|
| ベースの URL | `http://localhost:8080` |
| パス | `/api/` で始める。複数形の名詞（`/api/employees`） |
| 形式 | リクエスト・レスポンスとも JSON（ログインだけはフォーム形式） |
| 文字コード | UTF-8 |
| 日付・日時 | 日付は `"2026-12-28"`、日時は `"2026-12-01T10:00:00"`（ISO 8601、タイムゾーンなし） |
| 認証 | Ch7 以降はセッション（Cookie `JSESSIONID`）。未ログインで API を呼ぶと 401 |
| CSRF | Ch7 以降、GET 以外のリクエストには、Cookie `XSRF-TOKEN` の値をヘッダー `X-XSRF-TOKEN` に入れて送る（配付のフロントエンドが自動で行う） |
| 更新 | POST `/{id}/update`（PUT は使わない） |

## 2. API の一覧

「権限」の列は Ch7 以降の制限。Ch6 までは認証がないので、誰でも呼べる。

### 認証（F08）

| メソッド | パス | 内容 | 権限 | 成功 |
|---|---|---|---|---|
| POST | `/api/login` | ログイン（フォーム形式：`username`＝メールアドレス、`password`） | 誰でも | 200 ＋ ログインした社員 |
| POST | `/api/logout` | ログアウト | ログイン済み | 204 |
| GET | `/api/me` | ログイン中の社員 | ログイン済み | 200 |

### 社員（F01〜F03・F06）

| メソッド | パス | 内容 | 権限 | 成功 |
|---|---|---|---|---|
| GET | `/api/employees` | 一覧。`?name=山`（部分一致・F02）、`?page=0&size=20`（F06） | ログイン済み | 200 |
| GET | `/api/employees/{id}` | 詳細 | ログイン済み | 200 |
| POST | `/api/employees` | 登録 | ADMIN | 201 |

> 配付時点の一覧は、検索もページングもなく全員を返す（`List<EmployeeResponse>`）。F06 でページングを入れると、戻り値が `PageResponse<EmployeeResponse>` に変わり、配付のフロントエンドはどちらの形でも表示できるように作っておく。

### 部署（F04・F07）

| メソッド | パス | 内容 | 権限 | 成功 |
|---|---|---|---|---|
| GET | `/api/departments` | 一覧（部署コード順） | ログイン済み | 200 |
| GET | `/api/departments/{id}` | 詳細 | ログイン済み | 200 |
| POST | `/api/departments` | 登録 | ADMIN | 201 |
| POST | `/api/departments/{id}/update` | 更新 | ADMIN | 200 |
| DELETE | `/api/departments/{id}` | 削除。所属する社員がいれば 409 | ADMIN | 204 |

### 申請種別（F05）

部署と同じ形。パスは `/api/request-types`。使われている申請があれば、削除は 409。

### 申請（F12〜F19）

| メソッド | パス | 内容 | 権限 | 成功 |
|---|---|---|---|---|
| POST | `/api/approval-requests` | 申請する | ログイン済み | 201 |
| GET | `/api/approval-requests/mine` | 自分の申請の一覧（新しい順）。`?status=APPLIED`、`?page=&size=` | ログイン済み | 200 |
| GET | `/api/approval-requests/{id}` | 詳細 | 申請者本人・承認できる人・ADMIN | 200 |
| POST | `/api/approval-requests/{id}/approve` | 承認する | 承認できる人（[04 R-20](04-business-rules.md#3-承認却下の権限)） | 200 |
| POST | `/api/approval-requests/{id}/reject` | 却下する（コメント必須） | 同上 | 200 |
| POST | `/api/approval-requests/{id}/withdraw` | 取り下げる（F16） | 申請者本人 | 200 |
| GET | `/api/approval-requests/pending` | 自分が承認できる申請の一覧（F15）。`?requestTypeCode=&page=&size=` | MANAGER・ADMIN | 200 |
| GET | `/api/approval-requests/{id}/histories` | 承認履歴（F18） | 詳細と同じ | 200 |
| GET | `/api/reports/monthly-expenses` | 部署別の経費の合計（F19）。`?month=2026-12` | ADMIN | 200 |

## 3. リクエストとレスポンスの形

### 社員

`EmployeeForm`（登録）

```json
{
  "employeeCode": "E008",
  "name": "小林 さくら",
  "email": "kobayashi@example.com",
  "password": "password123",
  "role": "EMPLOYEE",
  "departmentId": 2,
  "hiredOn": "2026-10-01"
}
```

`EmployeeResponse`

```json
{
  "id": 3,
  "employeeCode": "E003",
  "name": "鈴木 一郎",
  "email": "suzuki@example.com",
  "role": "EMPLOYEE",
  "departmentId": 2,
  "departmentName": "開発部",
  "hiredOn": "2021-10-01"
}
```

**パスワード（ハッシュ値も含めて）はレスポンスに絶対に含めない。** Entity をそのまま返さず DTO に詰め替える理由の1つとして、Ch5 で説明する。

### 部署

`DepartmentForm`：`{ "code": "D04", "name": "経理部" }`（F07 の後は `"extension": "4001"` が加わる）

`DepartmentResponse`：`{ "id": 1, "code": "D01", "name": "人事部" }`（F07 の後は `extension` が加わる）

### 申請種別

`RequestTypeForm`：`{ "code": "TRAINING", "name": "研修参加", "requiresAmount": true, "requiresPeriod": true }`

`RequestTypeResponse`：Form に `id` を加えた形

### 申請

`ApprovalRequestForm`（申請する）

```json
{
  "requestTypeId": 1,
  "title": "客先訪問の交通費",
  "content": "A社訪問（往復）",
  "amount": 3200,
  "startDate": null,
  "endDate": null
}
```

`DecisionForm`（承認・却下）：`{ "comment": "予算超過のため" }`

`ApprovalRequestResponse`

```json
{
  "id": 1,
  "applicantId": 3,
  "applicantName": "鈴木 一郎",
  "departmentName": "開発部",
  "requestTypeCode": "EXPENSE",
  "requestTypeName": "経費精算",
  "title": "客先訪問の交通費",
  "content": "A社訪問（往復）",
  "amount": 3200,
  "startDate": null,
  "endDate": null,
  "status": "APPLIED",
  "statusLabel": "申請中",
  "appliedAt": "2026-12-01T10:00:00",
  "approverName": null,
  "decidedAt": null,
  "decisionComment": null
}
```

### 承認履歴（ApprovalHistoryResponse・F18）

```json
[
  { "actedAt": "2026-11-20T09:30:00", "actorName": "鈴木 一郎", "action": "APPLY", "actionLabel": "申請", "comment": null },
  { "actedAt": "2026-11-20T17:00:00", "actorName": "佐藤 花子", "action": "APPROVE", "actionLabel": "承認", "comment": null }
]
```

`actionLabel`：APPLY＝申請、APPROVE＝承認、REJECT＝却下、WITHDRAW＝取り下げ

### ログイン中の社員（`GET /api/me`、ログイン成功時）

`EmployeeResponse` と同じ形。画面は `id`・`name`・`role`・`departmentName`・`employeeCode` を使う。

### ページング（PageResponse）

```json
{
  "content": [ { "...": "..." } ],
  "page": 0,
  "size": 20,
  "totalElements": 27,
  "totalPages": 2
}
```

- `page` は 0 から数える。`size` の初期値は 20、上限は 100（超えたら 100 として扱う）

### 経費集計（F19）

```json
[
  { "departmentName": "開発部", "count": 3, "totalAmount": 39700 },
  { "departmentName": "営業部", "count": 1, "totalAmount": 48000 }
]
```

## 4. エラー

### 形（ErrorResponse）

```json
{
  "status": 400,
  "message": "入力内容に誤りがあります",
  "fieldErrors": [
    { "field": "name", "message": "部署名を入力してください" },
    { "field": "code", "message": "部署コードは10文字以内で入力してください" }
  ]
}
```

`fieldErrors` は入力チェックのエラーのときだけ入る（それ以外は空の配列）。

### ステータスコード

| コード | いつ | 例のメッセージ | 作るところ |
|---|---|---|---|
| 400 Bad Request | 入力チェックの違反。JSON の形がおかしい | 入力内容に誤りがあります | `GlobalExceptionHandler`（`MethodArgumentNotValidException` など） |
| 401 Unauthorized | 未ログイン。ログインの失敗 | ログインしてください ／ メールアドレスまたはパスワードが違います | Spring Security の設定 |
| 403 Forbidden | 権限がない | この操作を行う権限がありません | Spring Security の設定、`AccessDeniedException` |
| 404 Not Found | 指定した ID のデータがない。API のパスが存在しない | 部署（ID: 99）が見つかりません | データがない：`ResourceNotFoundException`（ErrorResponse の形で返す）。パスがない：Spring Boot の既定の 404（ErrorResponse の形にしない）。**画面は、ErrorResponse の形かどうかで「データがない」と「まだ実装されていない」を見分ける** ので、`GlobalExceptionHandler` で `Exception` をまとめて 500 にするとき、パスがないときの例外（`NoResourceFoundException` など）を巻き込まないこと |
| 409 Conflict | 重複・使用中・状態の不一致 | 部署コード D01 はすでに使われています ／ この申請はすでに処理されています | `ConflictException` |
| 500 Internal Server Error | 想定外のエラー | システムエラーが発生しました | `GlobalExceptionHandler`（`Exception`）。**詳細はログにだけ出し、画面には出さない** |
