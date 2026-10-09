# 02 データベース

- DBMS：MySQL 8.4（Ch0 で導入したもの）
- データベース名：`shinsei`
- 文字コード：`utf8mb4`、照合順序：`utf8mb4_0900_ai_ci`（MySQL 8.4 の初期値）
- テーブルは `src/main/resources/schema.sql` で作り、初期データは `data.sql` で入れる。アプリを起動するたびに作り直す（学習中にデータを壊しても、再起動すれば元に戻る）

## 1. ER 図

```mermaid
erDiagram
    departments ||--o{ employees : "所属する"
    employees ||--o{ approval_requests : "申請する（applicant_id）"
    employees |o--o{ approval_requests : "承認・却下する（approver_id）"
    request_types ||--o{ approval_requests : "種別"
    approval_requests ||--o{ approval_histories : "履歴"
    employees ||--o{ approval_histories : "操作する（actor_id）"

    departments {
        BIGINT id PK
        VARCHAR code UK
        VARCHAR name
        VARCHAR extension "Ch6 の改修課題で追加"
    }
    employees {
        BIGINT id PK
        VARCHAR employee_code UK
        VARCHAR name
        VARCHAR email UK
        VARCHAR password_hash
        VARCHAR role
        BIGINT department_id FK
        DATE hired_on
    }
    request_types {
        BIGINT id PK
        VARCHAR code UK
        VARCHAR name
        BOOLEAN requires_amount
        BOOLEAN requires_period
    }
    approval_requests {
        BIGINT id PK
        BIGINT applicant_id FK
        BIGINT request_type_id FK
        VARCHAR title
        VARCHAR content
        INT amount
        DATE start_date
        DATE end_date
        VARCHAR status
        DATETIME applied_at
        BIGINT approver_id FK
        DATETIME decided_at
        VARCHAR decision_comment
    }
    approval_histories {
        BIGINT id PK
        BIGINT approval_request_id FK
        BIGINT actor_id FK
        VARCHAR action
        VARCHAR comment
        DATETIME acted_at
    }
```

すべてのテーブルに `created_at`・`updated_at`（DATETIME、NOT NULL）を持たせる（図では省略）。

## 2. テーブル定義

### departments（部署）

| カラム | 型 | 制約 | 説明 |
|---|---|---|---|
| id | BIGINT | PK、AUTO_INCREMENT | |
| code | VARCHAR(10) | NOT NULL、UNIQUE | 部署コード（例：`D01`） |
| name | VARCHAR(50) | NOT NULL | 部署名 |
| extension | VARCHAR(10) | NULL | 内線番号。**完成版にはあるが、Ch5〜Ch6 の学習者版には無い**（Ch6 の改修課題 F07 で学習者が追加する） |
| created_at / updated_at | DATETIME | NOT NULL | |

### employees（社員）

| カラム | 型 | 制約 | 説明 |
|---|---|---|---|
| id | BIGINT | PK、AUTO_INCREMENT | |
| employee_code | VARCHAR(10) | NOT NULL、UNIQUE | 社員番号（例：`E001`） |
| name | VARCHAR(50) | NOT NULL | 氏名 |
| email | VARCHAR(255) | NOT NULL、UNIQUE | ログイン ID を兼ねる |
| password_hash | VARCHAR(100) | NOT NULL | BCrypt でハッシュ化したパスワード |
| role | VARCHAR(20) | NOT NULL | `EMPLOYEE` / `MANAGER` / `ADMIN` |
| department_id | BIGINT | NOT NULL、FK → departments.id | 所属部署 |
| hired_on | DATE | NOT NULL | 入社日 |
| created_at / updated_at | DATETIME | NOT NULL | |

### request_types（申請種別）

| カラム | 型 | 制約 | 説明 |
|---|---|---|---|
| id | BIGINT | PK、AUTO_INCREMENT | |
| code | VARCHAR(20) | NOT NULL、UNIQUE | 例：`EXPENSE` |
| name | VARCHAR(50) | NOT NULL | 例：経費精算 |
| requires_amount | BOOLEAN | NOT NULL | 金額の入力が必要か |
| requires_period | BOOLEAN | NOT NULL | 期間（開始日・終了日）の入力が必要か |
| created_at / updated_at | DATETIME | NOT NULL | |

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
| created_at / updated_at | DATETIME | NOT NULL | |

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

> 状態やロールは、数字ではなく **文字列** で保存する（JPA の `@Enumerated(EnumType.STRING)`）。SQL で直接見たときに意味が分かり、enum の並び順を変えてもデータが壊れないため。

## 3. インデックス

| テーブル | インデックス | 理由（Ch3 の Index の説明で使う） |
|---|---|---|
| employees | `department_id`（FK で自動） | 部署ごとの社員の絞り込み |
| employees | `name` | 名前検索（F02）。部分一致（`LIKE '%山%'`）では効かないことも Ch3 で扱う |
| approval_requests | `(applicant_id, applied_at)` | 自分の申請一覧（新しい順） |
| approval_requests | `(status, applied_at)` | 承認待ち一覧（状態で絞り、新しい順） |

UNIQUE 制約には自動でインデックスが作られる。

## 4. サンプルデータ（data.sql）

### 部署

| code | name | extension |
|---|---|---|
| D01 | 人事部 | 1001 |
| D02 | 開発部 | 2001 |
| D03 | 営業部 | 3001 |
| D04 | 経理部 | 4001 |

経理部には社員を所属させない（LEFT JOIN で「0人の部署」を出す練習と、部署の削除（R-14）の練習のため）。

### 社員

| employee_code | name | email | role | 部署 | hired_on |
|---|---|---|---|---|---|
| E001 | 山田 太郎 | yamada@example.com | ADMIN | 人事部 | 2019-04-01 |
| E002 | 佐藤 花子 | sato@example.com | MANAGER | 開発部 | 2015-04-01 |
| E003 | 鈴木 一郎 | suzuki@example.com | EMPLOYEE | 開発部 | 2021-10-01 |
| E004 | 高橋 美咲 | takahashi@example.com | MANAGER | 人事部 | 2017-04-01 |
| E005 | 田中 健太 | tanaka@example.com | EMPLOYEE | 営業部 | 2023-04-01 |
| E006 | 伊藤 由美 | ito@example.com | MANAGER | 営業部 | 2016-07-01 |
| E007 | 渡辺 翔 | watanabe@example.com | EMPLOYEE | 開発部 | 2024-04-01 |

- メールアドレスは、例示用に予約されたドメイン `example.com` を使う
- パスワードは全員 `password123`（**学習用のサンプルであることを教材に明記する**）。data.sql には BCrypt のハッシュ値だけを書く
- ページング（F06）の練習のため、一般社員 E008〜E027 の20人を加え、合計27人にする（人事部6・開発部12・営業部9）。一覧は [learner-template/practice/sql/data.sql](../../learner-template/practice/sql/data.sql) を参照

### 申請種別

| code | name | requires_amount | requires_period |
|---|---|---|---|
| EXPENSE | 経費精算 | true | false |
| LEAVE | 休暇 | false | true |
| PURCHASE | 備品購入 | true | false |

### 申請

一覧・承認待ち・集計の練習ができるよう、状態・部署・月をばらけさせて16件入れる（申請中6・承認済み7・却下2・取り下げ1）。全件は data.sql を参照。例：

| 申請者 | 種別 | 件名 | 金額 / 期間 | 状態 | 申請日時 |
|---|---|---|---|---|---|
| 鈴木 一郎 | 経費精算 | 客先訪問の交通費 | 3,200円 | APPLIED | 2026-12-01 10:00 |
| 鈴木 一郎 | 休暇 | 年末の休暇 | 2026-12-28〜12-30 | APPROVED（佐藤 花子） | 2026-11-20 09:30 |
| 田中 健太 | 経費精算 | 展示会の出張費 | 48,000円 | APPLIED | 2026-12-02 15:00 |
| 渡辺 翔 | 備品購入 | モニターの購入 | 32,000円 | REJECTED（佐藤 花子、「予算超過のため」） | 2026-11-25 11:00 |
| 佐藤 花子 | 経費精算 | 書籍代 | 4,500円 | APPLIED | 2026-12-03 13:00 |
