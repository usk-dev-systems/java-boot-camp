# Ch3 課題

## 課題の一覧

| ID | 区分 | 課題 | テーマ | 所要時間 | 難易度 |
|---|---|---|---|---|---|
| ch03-01 | 必須 | SELECT の基本 | 01 | 60分 | ★ |
| ch03-02 | 必須 | データの追加・更新・削除と制約 | 02 | 60分 | ★★ |
| ch03-03 | 必須 | 集計と GROUP BY | 03 | 45分 | ★★ |
| ch03-04 | 必須 | INNER JOIN | 03 | 60分 | ★★ |
| ch03-05 | 必須 | LEFT JOIN | 04 | 45分 | ★★ |
| ch03-06 | 推奨 | HAVING とサブクエリ | 03・04 | 45分 | ★★★ |
| ch03-07 | 必須 | **実務形式：既存の SQL を読む** | 05 | 120分 | ★★★ |
| ch03-08 | 必須 | トランザクション | 05 | 45分 | ★★ |
| ch03-09 | 発展 | 経費の集計と EXPLAIN | 03・05 | 60分 | ★★★ |

## 進め方

- 課題ごとに `practice/sql/ch03/` にファイルを作り（例：`ch03-01.sql`）、問題番号をコメントで書いてから SQL を書きます

  ```sql
  -- (1) 部署をすべて、部署コード順に
  SELECT ...;
  ```

- 1問ずつ `Ctrl + Enter` で実行し、**下の「正しい結果」と同じになるか** を確かめます。行の順番も含めて同じになれば完了です
- 結果が違うときは、まず **件数** を比べ、次に WHERE・JOIN・ORDER BY のどこが違うかを考えます
- 各課題の前に、データを初期状態に戻しておくと、結果を比べやすくなります（`schema.sql` → `data.sql`）
- 課題が1つ終わるごとにコミットします（例：`ch03-01: SELECT の基本の課題を追加`）

**Definition of Done**：すべての問題で正しい結果と一致し、SQL ファイルがコミット・push されている（[共通の DoD](../rules/definition-of-done.md)）。

---

## ch03-01 SELECT の基本【必須】

| 項目 | 内容 |
|---|---|
| 所要時間・難易度 | 60分 ／ ★ |
| 使う知識 | SELECT、WHERE、ORDER BY、LIKE、IN、LIMIT |

1. 部署の id・部署コード・部署名を、部署コード順に表示する
2. 開発部（`department_id` が 2）の社員の社員番号・氏名を、社員番号順に表示する
3. 2023年1月1日以降に入社した社員の社員番号・氏名・入社日を、入社日の新しい順に表示する（同じ入社日は社員番号順）
4. 氏名に「田」を含む社員の社員番号・氏名を、社員番号順に表示する
5. 入社日の古い順に5人の社員番号・氏名・入社日を表示する（同じ入社日は社員番号順）
6. ロールが MANAGER または ADMIN の社員の社員番号・氏名・ロールを、社員番号順に表示する

**正しい結果**

(1)

| id | code | name |
|---|---|---|
| 1 | D01 | 人事部 |
| 2 | D02 | 開発部 |
| 3 | D03 | 営業部 |
| 4 | D04 | 経理部 |

(2) 12行：E002 佐藤 花子、E003 鈴木 一郎、E007 渡辺 翔、E008 小林 さくら、E011 山本 隆、E013 松本 拓也、E016 林 美穂、E017 清水 健一、E020 池田 恵、E022 阿部 優花、E025 中島 亮、E027 藤田 賢

(3)

| employee_code | name | hired_on |
|---|---|---|
| E022 | 阿部 優花 | 2025-10-01 |
| E018 | 山口 千尋 | 2025-04-01 |
| E016 | 林 美穂 | 2024-10-01 |
| E007 | 渡辺 翔 | 2024-04-01 |
| E026 | 前田 愛 | 2024-04-01 |
| E014 | 井上 陽子 | 2023-10-01 |
| E005 | 田中 健太 | 2023-04-01 |
| E020 | 池田 恵 | 2023-04-01 |

(4) 6行：E001 山田 太郎、E005 田中 健太、E010 吉田 真由、E020 池田 恵、E026 前田 愛、E027 藤田 賢

(5)

| employee_code | name | hired_on |
|---|---|---|
| E002 | 佐藤 花子 | 2015-04-01 |
| E019 | 森 大樹 | 2016-04-01 |
| E006 | 伊藤 由美 | 2016-07-01 |
| E004 | 高橋 美咲 | 2017-04-01 |
| E015 | 木村 誠 | 2017-04-01 |

(6)

| employee_code | name | role |
|---|---|---|
| E001 | 山田 太郎 | ADMIN |
| E002 | 佐藤 花子 | MANAGER |
| E004 | 高橋 美咲 | MANAGER |
| E006 | 伊藤 由美 | MANAGER |

## ch03-02 データの追加・更新・削除と制約【必須】

| 項目 | 内容 |
|---|---|
| 所要時間・難易度 | 60分 ／ ★★ |
| 使う知識 | INSERT、UPDATE、DELETE、外部キー、UNIQUE、NOT NULL、IS NULL |

次を順番に行い、**それぞれの結果（成功したか、エラーならそのメッセージ）** を SQL ファイルにコメントで書いてください。エラーになる手順もあります。

1. 部署「D05 総務部」を追加し、追加されたことを SELECT で確かめる
2. 総務部に社員「E028 新井 未来」（メール `arai@example.com`、ロール `EMPLOYEE`、入社日 2026-11-10、`password_hash` は練習用に `'dummy'`）を追加する。部署 ID は、1 で追加された部署の id を調べて使う
3. 総務部の名前を「総務・法務部」に変える
4. 総務部（D05）を削除してみる
5. 存在しない部署 ID（99）で社員「E029」を登録してみる
6. 部署コード D01 の部署をもう1つ追加してみる
7. 部署名を省略して（部署コード `D06` だけで）部署を追加してみる
8. 社員 E028 を削除してから、総務部を削除する。総務部がなくなったことを確かめる
9. 承認者（`approver_id`）が NULL の申請の件数を、`= NULL` と `IS NULL` の2通りで数える

**正しい結果**

| 手順 | 結果 |
|---|---|
| 1 | 成功（id は 5） |
| 2 | 成功 |
| 3 | 成功 |
| 4 | エラー：`Cannot delete or update a parent row: a foreign key constraint fails ...` |
| 5 | エラー：`Cannot add or update a child row: a foreign key constraint fails ...` |
| 6 | エラー：`Duplicate entry 'D01' for key 'departments.uk_departments_code'` |
| 7 | エラー：`Field 'name' doesn't have a default value` |
| 8 | 成功。D05 の件数は 0 |
| 9 | `= NULL` は 0件、`IS NULL` は 7件 |

各エラーについて、「なぜエラーになったか」を自分の言葉で1行ずつコメントに書いてください。

## ch03-03 集計と GROUP BY【必須】

| 項目 | 内容 |
|---|---|
| 所要時間・難易度 | 45分 ／ ★★ |
| 使う知識 | COUNT、SUM、AVG、MAX、GROUP BY |

1. 社員の総数を表示する
2. 部署 ID ごとの社員数を、部署 ID 順に表示する
3. 状態ごとの申請件数を、件数の多い順に表示する
4. 承認済み（`'APPROVED'`）の申請について、金額の合計・平均・最大、金額が入っている件数、全件数を1行で表示する

**正しい結果**

(1) 27

(2)

| department_id | employee_count |
|---|---|
| 1 | 6 |
| 2 | 12 |
| 3 | 9 |

(3)

| status | request_count |
|---|---|
| APPROVED | 7 |
| APPLIED | 6 |
| REJECTED | 2 |
| WITHDRAWN | 1 |

(4)

| total_amount | average_amount | max_amount | amount_count | request_count |
|---|---|---|---|---|
| 58800 | 11760.0000 | 25000 | 5 | 7 |

(4) で、金額が入っている件数（5）と全件数（7）が違う理由を、コメントに書いてください。

## ch03-04 INNER JOIN【必須】

| 項目 | 内容 |
|---|---|
| 所要時間・難易度 | 60分 ／ ★★ |
| 使う知識 | INNER JOIN、テーブルの別名、GROUP BY |

1. 全社員の社員番号・氏名・部署名を、社員番号順に表示する
2. 申請の id・申請者名・申請種別名・件名・状態を、申請日時の新しい順に表示する
3. 部署名ごとの社員数を、社員数の多い順に表示する
4. 【推奨】承認済みの申請の id・件名・申請者名・承認者名を、id 順に表示する

**正しい結果**

(1) 27行。先頭の5行は次のとおり。

| employee_code | name | department_name |
|---|---|---|
| E001 | 山田 太郎 | 人事部 |
| E002 | 佐藤 花子 | 開発部 |
| E003 | 鈴木 一郎 | 開発部 |
| E004 | 高橋 美咲 | 人事部 |
| E005 | 田中 健太 | 営業部 |

(2) 16行。先頭の5行は次のとおり。

| id | applicant_name | request_type_name | title | status |
|---|---|---|---|---|
| 15 | 池田 恵 | 備品購入 | ノートPCの購入 | APPLIED |
| 14 | 高橋 美咲 | 休暇 | 年末の休暇 | APPLIED |
| 13 | 鈴木 一郎 | 経費精算 | 勉強会の参加費 | APPROVED |
| 10 | 中村 彩 | 休暇 | 夏季休暇の振替 | APPLIED |
| 5 | 佐藤 花子 | 経費精算 | 書籍代 | APPLIED |

(3)

| department_name | employee_count |
|---|---|
| 開発部 | 12 |
| 営業部 | 9 |
| 人事部 | 6 |

(4)

| id | title | applicant_name | approver_name |
|---|---|---|---|
| 2 | 年末の休暇 | 鈴木 一郎 | 佐藤 花子 |
| 6 | 研修会場までの交通費 | 小林 さくら | 佐藤 花子 |
| 7 | 接待の会食費 | 加藤 大輔 | 伊藤 由美 |
| 8 | 通院のための休暇 | 吉田 真由 | 高橋 美咲 |
| 9 | キーボードの購入 | 山本 隆 | 佐藤 花子 |
| 12 | 出張の宿泊費 | 木村 誠 | 伊藤 由美 |
| 13 | 勉強会の参加費 | 鈴木 一郎 | 佐藤 花子 |

## ch03-05 LEFT JOIN【必須】

| 項目 | 内容 |
|---|---|
| 所要時間・難易度 | 45分 ／ ★★ |
| 使う知識 | LEFT JOIN、COUNT(カラム) |

1. すべての部署の部署コード・部署名・社員数を、部署コード順に表示する（社員がいない部署も 0 で表示する）
2. 開発部の社員ごとの申請件数を表示する。申請していない社員も 0 で表示し、件数の多い順、同じ件数は社員番号順に並べる

**正しい結果**

(1)

| code | name | employee_count |
|---|---|---|
| D01 | 人事部 | 6 |
| D02 | 開発部 | 12 |
| D03 | 営業部 | 9 |
| D04 | 経理部 | 0 |

(2)

| employee_code | name | request_count |
|---|---|---|
| E003 | 鈴木 一郎 | 3 |
| E002 | 佐藤 花子 | 1 |
| E007 | 渡辺 翔 | 1 |
| E008 | 小林 さくら | 1 |
| E011 | 山本 隆 | 1 |
| E013 | 松本 拓也 | 1 |
| E020 | 池田 恵 | 1 |
| E016 | 林 美穂 | 0 |
| E017 | 清水 健一 | 0 |
| E022 | 阿部 優花 | 0 |
| E025 | 中島 亮 | 0 |
| E027 | 藤田 賢 | 0 |

## ch03-06 HAVING とサブクエリ【推奨】

| 項目 | 内容 |
|---|---|
| 所要時間・難易度 | 45分 ／ ★★★ |
| 使う知識 | HAVING、サブクエリ、NOT EXISTS（または LEFT JOIN） |

1. 社員数が10人以上の部署の部署名と社員数を表示する
2. 金額が、金額のある申請全体の平均より大きい申請の id・件名・金額を、金額の大きい順に表示する
3. 人事部の社員のうち、一度も申請していない社員の社員番号・氏名を、社員番号順に表示する

**正しい結果**

(1) 開発部 12

(2)

| id | title | amount |
|---|---|---|
| 15 | ノートPCの購入 | 180000 |
| 3 | 展示会の出張費 | 48000 |
| 4 | モニターの購入 | 32000 |

(3) E001 山田 太郎、E014 井上 陽子、E019 森 大樹、E024 山下 理恵

## ch03-07 実務形式：既存の SQL を読む【必須】

| 項目 | 内容 |
|---|---|
| 所要時間・難易度 | 120分 ／ ★★★ |
| 使う知識 | Ch3 のすべて、[05 の「読む手順」](05-index-transaction-reading.md#読む手順) |

次の10本は、Ch5 以降で作る申請管理システムが、実際に発行する SQL を読みやすく書き直したものです。
`practice/sql/ch03/ch03-07.md` を作り、1本ごとに次の3つを書いてください。**実行する前に** 書き、書き終えたら実行して確かめます。

1. 何をしている SQL か（業務の言葉で1〜2文。例：「開発部の上長の承認待ち一覧を、古い順に取り出している」）
2. 何行返ってくるかの予想
3. 実行した結果、予想と違ったら、その理由

```sql
-- Q1
SELECT e.id, e.employee_code, e.name, d.name AS department_name
FROM employees e
INNER JOIN departments d ON d.id = e.department_id
WHERE e.name LIKE '%田%'
ORDER BY e.employee_code;

-- Q2
SELECT COUNT(*) FROM employees WHERE department_id = 4;

-- Q3
SELECT COUNT(*) FROM departments WHERE code = 'D01';

-- Q4
SELECT r.id, r.title, r.status, r.applied_at
FROM approval_requests r
WHERE r.applicant_id = 3
ORDER BY r.applied_at DESC
LIMIT 20 OFFSET 0;

-- Q5
SELECT COUNT(*) FROM approval_requests WHERE applicant_id = 3;

-- Q6
SELECT r.id, e.name AS applicant_name, r.title, r.applied_at
FROM approval_requests r
INNER JOIN employees e ON e.id = r.applicant_id
WHERE r.status = 'APPLIED'
  AND e.department_id = 2
  AND r.applicant_id <> 2
ORDER BY r.applied_at;

-- Q7（データを変更する SQL。実行したら schema.sql と data.sql で元に戻す）
UPDATE approval_requests
SET status = 'REJECTED', approver_id = 2, decided_at = NOW(), decision_comment = '今期の予算を超えるため'
WHERE id = 15 AND status = 'APPLIED';

-- Q8
SELECT t.code, t.name, COUNT(r.id) AS used_count
FROM request_types t
LEFT JOIN approval_requests r ON r.request_type_id = t.id
GROUP BY t.id, t.code, t.name
ORDER BY t.id;

-- Q9
SELECT e.employee_code, e.name
FROM employees e
WHERE e.role = 'MANAGER'
  AND e.department_id = (SELECT department_id FROM employees WHERE employee_code = 'E003');

-- Q10
SELECT DATE_FORMAT(r.applied_at, '%Y-%m') AS month, d.name AS department_name, SUM(r.amount) AS total_amount
FROM approval_requests r
INNER JOIN employees e ON e.id = r.applicant_id
INNER JOIN departments d ON d.id = e.department_id
WHERE r.status = 'APPROVED' AND r.amount IS NOT NULL
GROUP BY DATE_FORMAT(r.applied_at, '%Y-%m'), d.name
ORDER BY month, department_name;
```

さらに、Q2・Q3・Q8 について「アプリの **どんな操作の前に** この SQL を実行していそうか」を考えて書いてください（ヒント：[04 の「データの関係」](04-left-join-and-subquery.md#3-テーブルの関係) と [02 の「制約」](02-insert-update-delete.md#5-制約のまとめ)）。

週次レビューでは、この課題の中から2〜3本を選んで説明してもらいます。

## ch03-08 トランザクション【必須】

| 項目 | 内容 |
|---|---|
| 所要時間・難易度 | 45分 ／ ★★ |
| 使う知識 | START TRANSACTION、COMMIT、ROLLBACK、`ROW_COUNT()` |

申請 1（鈴木 一郎の交通費・申請中）を、佐藤 花子（社員 id 2）が承認する操作を、トランザクションで行います。1行ずつ実行し、結果をコメントに書いてください。

1. トランザクションを始め、申請 1 の状態を `'APPROVED'`、承認者を 2、承認日時を `'2026-12-09 10:00:00'` に変える（WHERE には `id = 1 AND status = 'APPLIED'` を書く）。直後に `SELECT ROW_COUNT();` で、変わった行数を確かめる
2. 同じトランザクションの中で、`approval_histories` に承認の履歴（申請 1、操作した人 2、`'APPROVE'`、同じ日時）を追加する
3. 申請 1 の状態を SELECT で確かめてから、ROLLBACK する
4. ROLLBACK の後で、申請 1 の状態と、申請 1 の履歴の件数を確かめる
5. 1〜2 をもう一度行い、今度は COMMIT する。状態と履歴の件数を確かめる
6. 申請 1 に、もう一度「却下」の UPDATE（WHERE は `id = 1 AND status = 'APPLIED'`）を実行し、`ROW_COUNT()` を確かめる

**正しい結果**

| 手順 | 結果 |
|---|---|
| 1 | `ROW_COUNT()` は 1 |
| 3 | 状態は APPROVED、承認者は 2 |
| 4 | 状態は APPLIED、承認者は NULL、履歴は 0件（すべて取り消された） |
| 5 | 状態は APPROVED、承認者は 2、履歴は 1件 |
| 6 | `ROW_COUNT()` は 0（すでに承認済みなので、条件に合わない） |

手順 6 の結果から、「申請中のものしか承認・却下できない」というルールが SQL でどう守られているかを、コメントに書いてください。
最後に、`schema.sql` → `data.sql` でデータを元に戻します。

---

## ch03-09 経費の集計と EXPLAIN【発展】

| 項目 | 内容 |
|---|---|
| 所要時間・難易度 | 60分 ／ ★★★ |
| 使う知識 | 複数の JOIN、GROUP BY、日付の範囲、EXPLAIN |

1. 2026年11月に申請され、承認された、**金額が必要な種別**（`request_types.requires_amount` が TRUE）の申請について、申請者の部署名ごとに件数と金額の合計を、合計の大きい順に表示する
2. 次の SQL の前に `EXPLAIN` を付けて実行し、`key` の列にどのインデックスが表示されるかを確かめる。インデックスの名前から、なぜそれが選ばれたかを考えてコメントに書く

   ```sql
   SELECT id, title FROM approval_requests WHERE status = 'APPLIED' ORDER BY applied_at;
   ```

**正しい結果**

(1)

| department_name | request_count | total_amount |
|---|---|---|
| 営業部 | 1 | 25000 |
| 開発部 | 2 | 13800 |

(2) `key` は `idx_approval_requests_status_applied`

この集計は、Ch10 の発展課題（部署別・月別の経費集計）で、そのままアプリの中で使います。
