# 申請管理システム 仕様書（申請・承認の部分の抜粋）

Ch10 で作る、申請と承認の機能の仕様です。**この仕様書のとおりに作ってください**。画面（`my-approval-requests.html` など）は、この仕様どおりの API を呼ぶように、すでに作られています。

仕様に書いていないことで迷ったら、①社員・部署の機能と同じにする、②それでも決められなければ講師に質問する、の順で決めます。

---

## 1. テーブル（schema.sql にすでにある）

### approval_requests（申請）

| カラム | 型 | 制約 | 説明 |
|---|---|---|---|
| id | BIGINT | PK、AUTO_INCREMENT | |
| applicant_id | BIGINT | NOT NULL、FK → employees.id | 申請者 |
| request_type_id | BIGINT | NOT NULL、FK → request_types.id | 申請種別 |
| title | VARCHAR(100) | NOT NULL | 件名 |
| content | VARCHAR(1000) | NULL | 内容・理由 |
| amount | INT | NULL | 金額（円）。種別が金額を必要とするときだけ入る |
| start_date / end_date | DATE | NULL | 期間。種別が期間を必要とするときだけ入る |
| status | VARCHAR(20) | NOT NULL | `APPLIED` / `APPROVED` / `REJECTED` / `WITHDRAWN` |
| applied_at | DATETIME | NOT NULL | 申請日時 |
| approver_id | BIGINT | NULL、FK → employees.id | 承認・却下した人 |
| decided_at | DATETIME | NULL | 承認・却下した日時 |
| decision_comment | VARCHAR(500) | NULL | 承認・却下のコメント |
| created_at / updated_at | DATETIME | NOT NULL | DB が自動で入れる |

### approval_histories（承認履歴・発展）

| カラム | 型 | 制約 | 説明 |
|---|---|---|---|
| id | BIGINT | PK、AUTO_INCREMENT | |
| approval_request_id | BIGINT | NOT NULL、FK → approval_requests.id | |
| actor_id | BIGINT | NOT NULL、FK → employees.id | 操作した人 |
| action | VARCHAR(20) | NOT NULL | `APPLY` / `APPROVE` / `REJECT` / `WITHDRAW` |
| comment | VARCHAR(500) | NULL | |
| acted_at | DATETIME | NOT NULL | |
| created_at / updated_at | DATETIME | NOT NULL | |

- 状態（status）と操作（action）は、Java では **enum** にし、`@Enumerated(EnumType.STRING)` で文字列として保存する（`Employee` の `role` と同じ）
- 申請者・承認者・申請種別は、`@ManyToOne` で Entity を持つ（Ch6 の 04）

## 2. API

| メソッド | パス | 内容 | 権限 | 成功 | Issue |
|---|---|---|---|---|---|
| POST | `/api/approval-requests` | 申請する | ログイン済み | 201 | F12 |
| GET | `/api/approval-requests/mine` | 自分の申請の一覧（**申請日時の新しい順**）。`?status=APPLIED`（任意）、`?page=&size=` | ログイン済み | 200 | F12 |
| GET | `/api/approval-requests/{id}` | 詳細 | R-50 | 200 | F12 |
| POST | `/api/approval-requests/{id}/approve` | 承認する | R-20・R-21 | 200 | F13 |
| POST | `/api/approval-requests/{id}/reject` | 却下する | R-20・R-21 | 200 | F13 |
| GET | `/api/approval-requests/pending` | 自分が承認できる申請の一覧。`?requestTypeCode=EXPENSE`（任意）、`?page=&size=` | MANAGER・ADMIN | 200 | F15 |
| POST | `/api/approval-requests/{id}/withdraw` | 取り下げる | 申請者本人 | 200 | F16 |
| GET | `/api/approval-requests/{id}/histories` | 承認履歴（古い順） | R-50 | 200 | F18 |
| GET | `/api/reports/monthly-expenses` | 部署別の経費の合計。`?month=2026-12`（必須） | ADMIN | 200 | F19 |

- 一覧（mine・pending）は、社員の一覧と同じ `PageResponse` の形で返す（`page` の初期値 0、`size` の初期値 20、上限 100）
- 承認・却下・取り下げ・詳細は、`ApprovalRequestResponse` を返す

## 3. 受け取る形・返す形

### ApprovalRequestForm（申請する）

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

### DecisionForm（承認・却下）

```json
{ "comment": "予算超過のため" }
```

承認ではコメントは任意（`{}` や `{"comment": null}` でよい）。

### ApprovalRequestResponse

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

- `departmentName` は **申請者の** 部署名
- `statusLabel`：`APPLIED`＝申請中、`APPROVED`＝承認済み、`REJECTED`＝却下、`WITHDRAWN`＝取り下げ
- 日時は秒まで（`2026-12-01T10:00:00`）

### ApprovalHistoryResponse（発展）

```json
[
  { "actedAt": "2026-11-20T09:30:00", "actorName": "鈴木 一郎", "action": "APPLY", "actionLabel": "申請", "comment": null },
  { "actedAt": "2026-11-20T17:00:00", "actorName": "佐藤 花子", "action": "APPROVE", "actionLabel": "承認", "comment": null }
]
```

`actionLabel`：APPLY＝申請、APPROVE＝承認、REJECT＝却下、WITHDRAW＝取り下げ

### MonthlyExpenseResponse（発展）

```json
[
  { "departmentName": "開発部", "count": 3, "totalAmount": 39700 },
  { "departmentName": "営業部", "count": 1, "totalAmount": 48000 }
]
```

## 4. 入力チェック

| ID | 項目 | ルール | メッセージ | どこで |
|---|---|---|---|---|
| R-30 | requestTypeId | 必須 | `申請種別を選択してください` | Form |
| | | 存在する種別（なければ 404） | `申請種別（ID: 99）が見つかりません` | Service |
| R-31 | title | 必須 | `件名を入力してください` | Form |
| | | 100文字以内 | `件名は100文字以内で入力してください` | Form |
| R-32 | content | 任意、1000文字以内 | `内容は1000文字以内で入力してください` | Form |
| R-33 | amount | 種別が金額を必要とする（`requiresAmount` が true）とき：必須 | `金額を入力してください` | Service |
| | | 同上：1〜1,000,000 | `金額は1円以上1,000,000円以下で入力してください` | Service |
| | | 種別が金額を必要としないとき：入れてはいけない | `この申請種別では金額は入力できません` | Service |
| R-34 | startDate・endDate | 種別が期間を必要とする（`requiresPeriod` が true）とき：開始日は必須 | `開始日を入力してください`（field：`startDate`） | Service |
| | | 同上：終了日は必須 | `終了日を入力してください`（field：`endDate`） | Service |
| | | 同上：終了日は開始日以降 | `終了日は開始日以降の日付にしてください`（field：`endDate`） | Service |
| | | 種別が期間を必要としないとき：入れてはいけない | `この申請種別では期間は入力できません`（field：`startDate`） | Service |
| R-43 | comment（却下） | 却下では必須 | `却下の理由を入力してください` | Service |
| | comment | 500文字以内 | `コメントは500文字以内で入力してください` | Form |

- 「どこで」が Service のルールは、**種別によって変わる**（または操作によって変わる）ので、アノテーションでは書けません。Service で確かめ、違反したら `InputValidationException`（`exception` フォルダにある）を投げます。`GlobalExceptionHandler` が、`fieldErrors` に1件入れた 400 にします
- Service のルールは、上の表の **上から順に** 確かめ、最初に違反したもの1つだけを返します

## 5. 申請の状態

```
          申請する
 [なし] ─────────▶ APPLIED（申請中）
                     │
       ┌─────────────┼─────────────┐
   承認する       却下する        取り下げる
       ▼             ▼             ▼
 APPROVED       REJECTED       WITHDRAWN
（承認済み）     （却下）       （取り下げ）
```

| ID | ルール | 違反したとき |
|---|---|---|
| R-40 | 申請すると、状態は `APPLIED`、申請者はログイン中の社員、申請日時は現在 | — |
| R-41 | 承認・却下・取り下げができるのは、状態が `APPLIED` のときだけ | 409・`この申請はすでに処理されています` |
| R-42 | 承認・却下すると、承認者（ログイン中の社員）・承認日時（現在）・コメントが入り、状態が `APPROVED` / `REJECTED` になる | — |
| R-44 | 取り下げできるのは、申請者本人だけ | 403・`この申請を取り下げる権限がありません` |

- 承認・却下・取り下げでは、**権限の確認（403）を先に、状態の確認（409）を後に** 行う。権限のない人に、申請の状態を教えないため

## 6. 権限

### 承認・却下の権限

| ID | ルール |
|---|---|
| R-20 | 承認・却下できるのは、次のどちらか。① `ADMIN` ② `MANAGER` で、申請者と **同じ部署** |
| R-21 | **申請者本人は、ロールに関係なく承認・却下できない** |
| R-22 | R-20・R-21 に当てはまらない人が承認・却下しようとすると、403・`この申請を承認する権限がありません` |

| 例 | 承認できる？ |
|---|---|
| 佐藤 花子（MANAGER・開発部）が、鈴木 一郎（開発部）の申請を | できる |
| 佐藤 花子（MANAGER・開発部）が、田中 健太（営業部）の申請を | できない（部署が違う） |
| 佐藤 花子（MANAGER・開発部）が、自分の申請を | できない（本人） |
| 山田 太郎（ADMIN・人事部）が、佐藤 花子（開発部）の申請を | できる |
| 山田 太郎（ADMIN）が、自分の申請を | できない（本人） |
| 鈴木 一郎（EMPLOYEE）が、誰かの申請を | できない |

この判定は、Service の中の1つのメソッド（たとえば `canDecide(承認する人, 申請)`）にまとめます。**上の表の例が、そのまま Service のテスト（F14）になります**。

### 見る権限

| ID | ルール |
|---|---|
| R-50 | 申請の詳細・承認履歴を見られるのは、①申請者本人 ②`ADMIN` ③申請者と同じ部署の `MANAGER`。それ以外は 403・`この申請を表示する権限がありません` |

### 承認待ち一覧（推奨・F15）

| ID | ルール |
|---|---|
| R-23 | ログイン中の社員が R-20・R-21 で承認できる `APPLIED` の申請だけを、**申請日時の古い順** に出す。`requestTypeCode` があれば、その種別だけ |
| — | `EMPLOYEE` が呼ぶと 403（SecurityConfig で、`/api/approval-requests/pending` を MANAGER・ADMIN に制限する） |

## 7. そのほかのルール

| ID | ルール | 違反したとき | Issue |
|---|---|---|---|
| R-18 | 申請種別は、使っている申請があれば削除できない | 409・`この申請種別を使った申請があるため削除できません` | Ch6 で作らなかった分 |
| R-60 | 申請・承認・却下・取り下げのたびに、`approval_histories` に1行追加する（発展） | — | F18 |
| R-61 | 状態の変更と履歴の追加は、**同じトランザクション** で行う（発展） | — | F18 |
| R-70 | 指定した月（申請日時の月）に `APPROVED` になっている、金額が必要な種別の申請を、申請者の部署ごとに、件数と金額の合計で集計する。**金額の合計の多い順**（発展） | — | F19 |
| R-71 | 集計は SQL の GROUP BY で行う（`@Query`）（発展） | — | F19 |
| — | 経費集計は ADMIN だけ（SecurityConfig で `/api/reports/**` を制限する）（発展） | 403 | F19 |

## 8. ログ

登録・承認・却下・取り下げのたびに、INFO のログを出します（パスワードや個人情報は出さない）。

```
申請を受け付けました: id=17, applicantId=3, type=EXPENSE
申請を承認しました: id=17, approverId=2
```
