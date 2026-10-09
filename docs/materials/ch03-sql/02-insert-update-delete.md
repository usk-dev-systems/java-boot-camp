# 02 追加・更新・削除と制約（11/10）

## このテーマの目標

- INSERT・UPDATE・DELETE でデータを変更できる
- 外部キー（FOREIGN KEY）で、テーブル同士がどうつながっているかを説明できる
- NOT NULL・UNIQUE・外部キーの制約に違反したときのエラーを読める
- NULL を正しく扱える（`IS NULL`）

> このテーマではデータを変更します。壊してしまったら、`schema.sql` → `data.sql` を実行し直せば元に戻ります。

---

## 1. INSERT：追加する

```sql
INSERT INTO departments (code, name) VALUES ('D05', '総務部');
```

- `( )` の中に、値を入れるカラムを書き、`VALUES ( )` に同じ順番で値を書きます
- `id` は書いていません。`AUTO_INCREMENT` なので、MySQL が自動で番号を振ります
- `created_at`・`updated_at` も書いていません。`DEFAULT CURRENT_TIMESTAMP` なので、今の日時が自動で入ります

```sql
SELECT * FROM departments;
```

で、追加されたことを確かめてください。

## 2. UPDATE：更新する

```sql
UPDATE departments SET name = '総務・法務部' WHERE code = 'D05';
```

> ⚠️ **WHERE を書き忘れると、すべての行が更新されます。** `UPDATE employees SET department_id = 4;` と書けば、全社員が経理部になります。
> UPDATE と DELETE は、**先に同じ WHERE で SELECT して、対象の行を確かめてから** 実行する習慣をつけましょう。

> Workbench には、この事故を防ぐ「Safe Updates」という安全装置があり、主キーや UNIQUE のカラムを使わない WHERE で UPDATE・DELETE をするとエラー（Error Code: 1175）で止めてくれます。この教材の課題は、この安全装置を付けたままで実行できるように作ってあります。

## 3. DELETE：削除する

```sql
DELETE FROM departments WHERE code = 'D05';
```

UPDATE と同じく、WHERE を書き忘れると全件が消えます。

### 演習 2-1（15分）

1. 申請種別に `TRAINING`（研修参加、金額が必要＝TRUE、期間が必要＝TRUE）を追加する
2. その名前を「研修・セミナー参加」に変える
3. 削除する

それぞれの後で SELECT して、結果を確かめてください。

## 4. 外部キー：テーブル同士のつながり

`employees` の `department_id` には、`departments` の `id` が入っています。

```
departments                       employees
┌────┬──────┬────────┐            ┌──────┬───────────┬───────────────┐
│ id │ code │ name   │            │ code │ name      │ department_id │
├────┼──────┼────────┤            ├──────┼───────────┼───────────────┤
│  1 │ D01  │ 人事部 │ ◀──────────│ E001 │ 山田 太郎 │             1 │
│  2 │ D02  │ 開発部 │ ◀──────────│ E002 │ 佐藤 花子 │             2 │
└────┴──────┴────────┘            └──────┴───────────┴───────────────┘
```

`schema.sql` の employees には、次の1行があります。

```sql
CONSTRAINT fk_employees_department FOREIGN KEY (department_id) REFERENCES departments (id)
```

これが **外部キー** です。「`department_id` には、`departments` に実在する `id` しか入れられない」という決まりを、データベースが守ってくれます。

| 操作 | 結果 |
|---|---|
| 存在しない部署（例：99）の社員を登録する | エラー（親が存在しない） |
| 社員がいる部署を削除する | エラー（子が残ってしまう） |

> Ch2 の Java では、`Employee` が `Department` を **フィールドとして持って** いました。データベースでは、**部署の id を持つ** ことで同じ関係を表します。Ch5 では、この2つの表し方を Spring Data JPA がつないでくれます。

### 演習 2-2（15分）：わざと制約違反を起こす

次を1つずつ実行し、エラーメッセージを読んでください。メッセージの意味は [errors.md](errors.md) で確かめます。

```sql
-- 1. 存在しない部署の社員を登録する
INSERT INTO employees (employee_code, name, email, password_hash, role, department_id, hired_on)
VALUES ('E099', '試験 太郎', 'test@example.com', 'dummy', 'EMPLOYEE', 99, '2026-11-10');

-- 2. 社員がいる部署を削除する
DELETE FROM departments WHERE code = 'D01';

-- 3. すでにある部署コードで登録する
INSERT INTO departments (code, name) VALUES ('D01', '人事二部');

-- 4. 必須の項目（name）を省略する
INSERT INTO departments (code) VALUES ('D06');
```

## 5. 制約のまとめ

`schema.sql` に書かれている制約です。

| 制約 | 意味 | 違反したときのエラー |
|---|---|---|
| `PRIMARY KEY` | 主キー。重複・NULL を許さない | `Duplicate entry '1' for key 'departments.PRIMARY'` |
| `NOT NULL` | 空を許さない | `Field '...' doesn't have a default value` / `Column '...' cannot be null` |
| `UNIQUE KEY` | 重複を許さない（部署コード、メールアドレスなど） | `Duplicate entry 'D01' for key '...'` |
| `FOREIGN KEY` | 参照先が実在しなければならない | `Cannot add or update a child row` / `Cannot delete or update a parent row` |

> 「同じ部署コードは登録できない」というルールは、Java（Ch6 の Service）でもチェックしますが、データベースの制約は **最後の砦** です。Java のチェックをすり抜けても、データベースが止めてくれます。

## 6. NULL

NULL は「値がない」ことを表す、特別な値です。`approval_requests` では、まだ承認されていない申請の `approver_id` が NULL です。

```sql
SELECT COUNT(*) FROM approval_requests WHERE approver_id = NULL;    -- 0件（正しく探せない！）
SELECT COUNT(*) FROM approval_requests WHERE approver_id IS NULL;   -- 7件
```

**NULL は `=` では探せません。** `IS NULL`・`IS NOT NULL` を使います。NULL は「分からない値」なので、「NULL = NULL」も「分からない」になり、条件に合わないためです。

> Java の `null` と似ていますが、比べ方が違います。Java では `x == null` で調べられますが、SQL では `x IS NULL` です。

### 演習 2-3（10分）

1. 金額（`amount`）が NULL の申請（休暇の申請）の件名と期間を表示する
2. 承認・却下のコメント（`decision_comment`）が入っている申請の件名とコメントを表示する

## 7. 練習問題

1. 自分を新入社員として `employees` に登録してください（社員番号は `E100`、部署は好きな部署、ロールは `EMPLOYEE`、`password_hash` は練習用に `'dummy'` とする）。その後、自分の部署を別の部署に変え、最後に削除してください
2. 次の SQL を実行すると何が起きるか、実行する **前に** 予想してください。予想したら、SELECT で対象を確かめてから実行し、最後に `data.sql` で元に戻します

   ```sql
   UPDATE approval_requests SET status = 'APPROVED' WHERE status = 'APPLIED' AND amount < 5000;
   ```

3. `DELETE FROM departments WHERE code = 'D04';`（経理部）はエラーにならずに削除できます。D01（人事部）との違いは何ですか？

---

課題：[assignments.md](assignments.md) の **ch03-02** に取り組みましょう。

次へ：[03 集計と INNER JOIN](03-aggregate-and-join.md)
