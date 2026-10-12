# 04 LEFT JOIN・サブクエリ・テーブルの関係（11/12）

## このテーマの目標

- LEFT JOIN で、つなぐ相手がいない行も含めて取り出せる
- INNER JOIN と LEFT JOIN の違いを説明できる
- 簡単なサブクエリを読める
- 1対多・多対多の関係と、ER 図の読み方が分かる

---

## 1. LEFT JOIN

「部署ごとの社員数」を、03 の INNER JOIN で出すと、3つの部署しか出ません。

```sql
SELECT d.name, COUNT(*) AS employee_count
FROM employees e
INNER JOIN departments d ON e.department_id = d.id
GROUP BY d.name;
```

経理部（D04）には社員が1人もいないので、つなぐ相手がおらず、結果から消えてしまいます。
**「社員が0人の部署も、0人として出したい」** ときは、LEFT JOIN を使います。

### サンプル 4-A

```sql
SELECT d.code, d.name, COUNT(e.id) AS employee_count
FROM departments d
LEFT JOIN employees e ON e.department_id = d.id
GROUP BY d.id, d.code, d.name
ORDER BY d.code;
```

| code | name | employee_count |
|---|---|---|
| D01 | 人事部 | 6 |
| D02 | 開発部 | 12 |
| D03 | 営業部 | 9 |
| D04 | 経理部 | 0 |

| | INNER JOIN | LEFT JOIN |
|---|---|---|
| 結果に出る行 | 両方のテーブルに、つなぐ相手がいる行だけ | **左（FROM に書いた方）のテーブルの行はすべて**。相手がいなければ、相手のカラムは NULL |
| 例 | 社員がいる部署だけ | 社員がいない部署も含めたすべての部署 |

ポイントは2つです。

1. **全部出したい方を FROM（左）に書く**。ここでは「すべての部署」を出したいので、`FROM departments`
2. 数えるときは `COUNT(*)` ではなく **`COUNT(e.id)`**。相手がいない行は `e.id` が NULL になり、NULL は数えられないので 0 になる（`COUNT(*)` だと 1 になってしまう）

### 演習 4-1（15分）

1. サンプル 4-A の `COUNT(e.id)` を `COUNT(*)` に変えて実行し、経理部の数がどうなるか確かめる
2. サンプル 4-A の `LEFT JOIN` を `INNER JOIN` に変えて実行し、結果を比べる
3. 申請種別ごとの申請件数を、申請が1件もない種別も 0 で表示されるように書く（今のデータでは全種別に申請がありますが、02 の演習で TRAINING を追加してから実行すると違いが分かります）

### LEFT JOIN で「相手がいない行」だけを探す

```sql
SELECT e.employee_code, e.name
FROM employees e
LEFT JOIN approval_requests r ON r.applicant_id = e.id
WHERE r.id IS NULL;
```

「申請が1件もない社員」が出ます。LEFT JOIN でつないで、相手（申請）が NULL の行だけを残しています。

## 2. サブクエリ

SQL の中に、別の SELECT を書くことができます。これを **サブクエリ** といいます。

### サンプル 4-B：値として使う

```sql
SELECT id, title, amount
FROM approval_requests
WHERE amount > (SELECT AVG(amount) FROM approval_requests);
```

`( )` の中の SELECT が先に実行され、金額の平均（約 27,642円）が求まります。その値より金額が大きい申請を出しています。

### サンプル 4-C：一覧として使う（IN）

```sql
SELECT employee_code, name
FROM employees
WHERE department_id IN (SELECT id FROM departments WHERE code IN ('D01', 'D03'));
```

### サンプル 4-D：存在するかどうか（EXISTS）

```sql
SELECT e.employee_code, e.name
FROM employees e
WHERE NOT EXISTS (SELECT 1 FROM approval_requests r WHERE r.applicant_id = e.id);
```

「その社員の申請が存在しない」社員を出しています。1 で示した LEFT JOIN と同じ結果になります。

> サブクエリは、最初は **読める** ことが目標です。読むときは「内側の `( )` が何を返すか」を先に考え、次に外側を読みます。

### 演習 4-2（15分）

1. サンプル 4-B〜4-D を実行し、内側の SELECT だけを選んで実行（`Ctrl + Enter` ではなく、範囲を選んで ⚡）すると何が返るかも確かめる
2. 一番新しく入社した社員の社員番号・氏名を、サブクエリ（`MAX(hired_on)`）を使って表示する

## 3. テーブルの関係

### 1対多

| 関係 | 例 | 表し方 |
|---|---|---|
| 1対多 | 1つの部署に、多くの社員 | 「多」の側（employees）に、「1」の側の id（department_id）を持たせる |
| 1対多 | 1人の社員が、多くの申請を出す | approval_requests に applicant_id を持たせる |

### 多対多

「社員」と「資格」のように、1人の社員が複数の資格を持ち、1つの資格を複数の社員が持つ関係を **多対多** といいます。
多対多は、間に **中間テーブル** を置いて、1対多を2つに分けて表します（このアプリには多対多はありません）。

```
employees ──< employee_qualifications >── qualifications
```

| テーブル | 中身 |
|---|---|
| employees | 社員 |
| employee_qualifications | 中間テーブル。「社員の id と資格の id の組」を1行ずつ持つ |
| qualifications | 資格 |

### ER 図を読む

テーブルの関係を図にしたものを **ER 図** といいます。申請管理システムの ER 図（主なカラムだけ）です。

```mermaid
erDiagram
    departments ||--o{ employees : "所属する"
    employees ||--o{ approval_requests : "申請する"
    request_types ||--o{ approval_requests : "種別"
    approval_requests ||--o{ approval_histories : "履歴"
```

| 線の端の記号 | 意味 |
|---|---|
| `||` | ちょうど1つ |
| `o{` | 0個以上（多） |
| `|{` | 1個以上 |

「departments `||--o{` employees」は、「1つの部署に、0人以上の社員が所属する」と読みます。

> GitHub の画面では、上の図が絵として表示されます。現場では、新しいプロジェクトに入ったら最初に ER 図を探して読むと、全体の構造をつかみやすくなります。

## 4. 練習問題

1. 申請が1件もない社員を、部署名と一緒に表示してください（社員番号順）
2. 次の SQL の結果が、なぜ1行だけになるのか説明してください

   ```sql
   SELECT e.employee_code, e.name
   FROM employees e
   WHERE e.role = 'MANAGER'
     AND e.department_id = (SELECT department_id FROM employees WHERE employee_code = 'E003');
   ```

3. 「部署ごとの、承認済みの申請の金額の合計」を、申請がない部署も 0 で出したいとき、どのテーブルを FROM に書き、何を LEFT JOIN すればよいか考えてください（SQL を書くのは発展）

---

課題：[assignments.md](assignments.md) の **ch03-05** と、余裕があれば **ch03-06**（推奨）に取り組みましょう。

次へ：[05 インデックス・トランザクション・既存 SQL を読む](05-index-transaction-reading.md)
