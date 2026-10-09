# 03 集計と INNER JOIN（11/11）

## このテーマの目標

- COUNT・SUM・AVG・MAX・MIN で集計できる
- GROUP BY で、グループごとに集計できる
- HAVING で、集計した結果を絞り込める（推奨）
- INNER JOIN で、2つ以上のテーブルをつないで取り出せる

---

## 1. 集計関数

| 関数 | 意味 | 例 |
|---|---|---|
| `COUNT(*)` | 行の数 | `SELECT COUNT(*) FROM employees;` → 27 |
| `COUNT(カラム)` | そのカラムが NULL でない行の数 | `SELECT COUNT(amount) FROM approval_requests;` |
| `SUM(カラム)` | 合計 | `SELECT SUM(amount) FROM approval_requests;` |
| `AVG(カラム)` | 平均 | |
| `MAX(カラム)` / `MIN(カラム)` | 最大 / 最小 | `SELECT MIN(hired_on) FROM employees;`（一番古い入社日） |

> **NULL は集計に含まれません。** `COUNT(*)` と `COUNT(amount)` で結果が違うことを確かめてください（金額のない休暇の申請は、`COUNT(amount)` では数えられません）。

### 演習 3-1（10分）

1. 申請の件数と、金額が入っている申請の件数を、1つの SELECT で表示する
2. 承認済み（`'APPROVED'`）の申請の金額の合計を表示する
3. 一番新しい入社日を表示する

## 2. GROUP BY：グループごとに集計する

```sql
SELECT department_id, COUNT(*) AS employee_count
FROM employees
GROUP BY department_id;
```

| department_id | employee_count |
|---|---|
| 1 | 6 |
| 2 | 12 |
| 3 | 9 |

`GROUP BY department_id` で「部署 ID が同じ行」を1つのグループにまとめ、グループごとに `COUNT(*)` を計算しています。

> Ch2 の ch02-06 で、Map を使って部署ごとの人数を数えました。SQL では、これが1行で書けます。

> ⚠️ GROUP BY を使うとき、SELECT に書けるのは **GROUP BY に書いたカラム** と **集計関数** だけです。`SELECT department_id, name, COUNT(*) ... GROUP BY department_id` は、「どの社員の name を出すのか」が決まらないためエラーになります。

### 演習 3-2（15分）

1. 状態（`status`）ごとの申請件数を表示する
2. 申請種別 ID（`request_type_id`）ごとの、申請件数と金額の合計を表示する
3. ロール（`role`）ごとの社員数を表示する

## 3. HAVING：集計した結果で絞り込む（推奨）

```sql
SELECT department_id, COUNT(*) AS employee_count
FROM employees
GROUP BY department_id
HAVING COUNT(*) >= 10;
```

| 使う場所 | 絞り込むもの |
|---|---|
| `WHERE` | 集計する **前** の行（例：一般社員だけを数える） |
| `HAVING` | 集計した **後** のグループ（例：10人以上の部署だけ） |

## 4. INNER JOIN：テーブルをつなぐ

社員の一覧に、部署の **ID ではなく部署名** を出したいとします。部署名は `departments` にあるので、2つのテーブルをつなぎます。

### サンプル 3-A

```sql
SELECT e.employee_code, e.name, d.name AS department_name
FROM employees e
INNER JOIN departments d ON e.department_id = d.id
ORDER BY e.employee_code;
```

| 部分 | 意味 |
|---|---|
| `FROM employees e` | employees に `e` という短い別名を付ける |
| `INNER JOIN departments d` | departments（別名 `d`）をつなぐ |
| `ON e.department_id = d.id` | **つなぐ条件**：社員の department_id と、部署の id が同じ行どうしをつなぐ |
| `e.name` / `d.name` | どちらのテーブルの name か。両方に name があるので、別名を付けて区別する |

```
employees                               departments
E001 山田 太郎  department_id = 1  ───▶  id = 1  人事部
E002 佐藤 花子  department_id = 2  ───▶  id = 2  開発部
```

`ON` の条件に合う組だけが結果に出ます。これが **INNER JOIN**（内部結合）です。

### 3つ以上のテーブルをつなぐ

```sql
SELECT r.id, e.name AS applicant_name, t.name AS request_type_name, r.title, r.status
FROM approval_requests r
INNER JOIN employees e ON r.applicant_id = e.id
INNER JOIN request_types t ON r.request_type_id = t.id
ORDER BY r.applied_at DESC;
```

申請に、申請者の名前と申請種別の名前を付けています。`INNER JOIN` を続けて書けば、いくつでもつなげます。

### JOIN と GROUP BY の組み合わせ

```sql
SELECT d.name AS department_name, COUNT(*) AS employee_count
FROM employees e
INNER JOIN departments d ON e.department_id = d.id
GROUP BY d.name;
```

部署 ID の代わりに、部署名ごとの人数が出ます。

### 演習 3-3（20分）

1. 申請の件名・金額と、申請種別の名前を表示する
2. 開発部の社員が出した申請の、申請者名・件名・状態を表示する（ヒント：部署名で絞るなら、departments もつなぐ）
3. 申請種別の名前ごとの申請件数を表示する

### 同じテーブルを2回つなぐ（推奨）

申請には、申請者（`applicant_id`）と承認者（`approver_id`）の2人の社員が関わります。両方の名前を出すには、employees を **別々の別名で2回** つなぎます。

```sql
SELECT r.title, applicant.name AS applicant_name, approver.name AS approver_name
FROM approval_requests r
INNER JOIN employees applicant ON r.applicant_id = applicant.id
INNER JOIN employees approver ON r.approver_id = approver.id;
```

> この SQL では、承認者がまだいない（approver_id が NULL の）申請は結果に出ません。INNER JOIN は「つなぐ相手がいる行だけ」を出すためです。相手がいない行も出したいときは、04 の LEFT JOIN を使います。

## 5. 練習問題

1. 部署名ごとに、社員の一番古い入社日と一番新しい入社日を表示してください
2. 次の SQL が何を取り出しているか、日本語で説明してください

   ```sql
   SELECT t.name, COUNT(*) AS cnt, SUM(r.amount) AS total
   FROM approval_requests r
   INNER JOIN request_types t ON r.request_type_id = t.id
   WHERE r.status = 'APPROVED'
   GROUP BY t.name;
   ```

3. 次の SQL はエラーになります（または意図しない結果になります）。理由を説明してください

   ```sql
   SELECT name, department_id FROM employees e
   INNER JOIN departments d ON e.department_id = d.id;
   ```

---

課題：[assignments.md](assignments.md) の **ch03-03** と **ch03-04** に取り組みましょう。

次へ：[04 LEFT JOIN・サブクエリ・テーブルの関係](04-left-join-and-subquery.md)
