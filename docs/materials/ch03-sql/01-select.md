# 01 データベースの準備と SELECT（11/9）

## このテーマの目標

- 学習用のデータベースとユーザーを作り、テーブルとデータを用意できる
- データベース・テーブル・レコード・カラムを説明できる
- SELECT・WHERE・ORDER BY・LIMIT で、条件に合うデータを並べて取り出せる

---

## 1. 準備（30分）

### 手順1：データベースとユーザーを作る

アプリ専用のデータベース `shinsei` と、アプリ専用のユーザー `bootcamp` を作ります。
Ch0 で使った `root`（管理者）は何でもできてしまうため、アプリからは使いません。**必要な権限だけを持つユーザーを作る** のが現場の基本です。

1. MySQL Workbench を開き、Ch0 で作った root の接続（Local instance MySQL84）をクリックする
2. 次の3行を Query の欄に貼り付け、**`ここにパスワード` の部分を、自分で決めたパスワードに書き換えて** から、⚡ で実行する

```sql
CREATE DATABASE IF NOT EXISTS shinsei CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
CREATE USER IF NOT EXISTS 'bootcamp'@'localhost' IDENTIFIED BY 'ここにパスワード';
GRANT ALL PRIVILEGES ON shinsei.* TO 'bootcamp'@'localhost';
```

| 行 | 意味 |
|---|---|
| 1行目 | データベース `shinsei` を作る（日本語を扱える文字コードで） |
| 2行目 | ユーザー `bootcamp` を作る |
| 3行目 | `bootcamp` に、`shinsei` の中だけ何でもできる権限を与える |

> ⚠️ **パスワードを書いたこの SQL は、ファイルに保存しないでください。** 実行したら Query の欄を閉じ、保存するか聞かれたら「Don't Save」を選びます。パスワードはパスワード管理ツールに保存してください。Ch5 でアプリの設定に使います。

### 手順2：bootcamp ユーザーで接続する

1. Workbench のホーム画面（左上の家のアイコン）に戻り、「MySQL Connections」の **＋** を押す
2. 次のとおり入力して「OK」

| 項目 | 入力する内容 |
|---|---|
| Connection Name | `shinsei（bootcamp）` |
| Hostname | `127.0.0.1` |
| Port | `3306` |
| Username | `bootcamp` |
| Default Schema | `shinsei` |

3. 作った接続をクリックし、手順1のパスワードで接続する

これからの SQL は、すべてこの **bootcamp の接続** で実行します。

### 手順3：テーブルを作り、データを入れる

1. メニューの **File → Open SQL Script...** で、`C:\dev\java-bootcamp-learner\practice\sql\schema.sql` を開く
2. ⚡（Execute）で実行する。画面下の Output に緑のチェックが並べば成功
3. 同じように `data.sql` を開いて実行する
4. 左の「Schemas」の一覧で `shinsei` を右クリック →「Refresh All」。`Tables` の下に5つのテーブルが表示される

> データを壊したときも、この手順3をもう一度行えば、最初の状態に戻ります。

✅ 確認：次の SQL を実行して、`27` と表示されれば準備完了です。

```sql
SELECT COUNT(*) FROM employees;
```

### Workbench での SQL の実行のしかた

| 操作 | キー | 使う場面 |
|---|---|---|
| カーソルがある1文だけ実行 | `Ctrl + Enter` | **ふだんはこちら**。演習を1問ずつ実行する |
| 全部（または選んだ範囲）を実行 | `Ctrl + Shift + Enter`（⚡） | ファイルの全部を実行する |

SQL の文は `;` で区切ります。結果は画面下の「Result Grid」に表で表示されます。

## 2. データベースの言葉

`schema.sql` を開いて、`employees` の CREATE TABLE を見てください。

```sql
CREATE TABLE employees (
    id             BIGINT        NOT NULL AUTO_INCREMENT,
    employee_code  VARCHAR(10)   NOT NULL,
    name           VARCHAR(50)   NOT NULL,
    ...
    department_id  BIGINT        NOT NULL,
    hired_on       DATE          NOT NULL,
    ...
    PRIMARY KEY (id),
    ...
);
```

| 言葉 | 意味 | Excel にたとえると | Java（Ch2）にたとえると |
|---|---|---|---|
| データベース | テーブルの集まり（`shinsei`） | ブック | — |
| **テーブル** | 同じ種類のデータの表（`employees`） | シート | クラス |
| **カラム**（列） | 項目（`name`、`hired_on`） | 列見出し | フィールド |
| **レコード**（行） | 1件分のデータ（山田さんの行） | 1行 | インスタンス |
| データ型 | カラムに入れられる値の種類 | セルの書式 | フィールドの型 |
| **主キー**（PRIMARY KEY） | 1件を特定するためのカラム（`id`）。重複も空も許されない | 通し番号 | — |

### よく使うデータ型

| 型 | 中身 | 例 |
|---|---|---|
| `BIGINT` / `INT` | 整数 | id、金額 |
| `VARCHAR(n)` | n 文字までの文字列 | 氏名、部署コード |
| `DATE` | 日付 | 入社日 |
| `DATETIME` | 日付と時刻 | 申請日時 |
| `BOOLEAN` | 真偽（MySQL では 1 と 0 で保存される） | 金額が必要か |

## 3. SELECT：データを取り出す

### サンプル 1-A

```sql
SELECT * FROM departments;
```

`*` は「すべてのカラム」という意味です。取り出したいカラムだけを書くこともできます。

```sql
SELECT employee_code, name, hired_on FROM employees;
```

> 現場では `SELECT *` より、必要なカラムを書く方が好まれます。何を使っているかが読み取りやすく、テーブルにカラムが増えたときの影響も受けにくいためです。

### WHERE：条件で絞り込む

```sql
SELECT employee_code, name FROM employees WHERE department_id = 2;
```

| 書き方 | 意味 | 例 |
|---|---|---|
| `=` / `<>` | 等しい / 等しくない（`!=` も使える） | `role = 'ADMIN'` |
| `>` `>=` `<` `<=` | 大小 | `hired_on >= '2023-01-01'` |
| `AND` / `OR` / `NOT` | かつ / または / 否定 | `department_id = 2 AND role = 'EMPLOYEE'` |
| `IN (…)` | いずれかに一致 | `role IN ('MANAGER', 'ADMIN')` |
| `BETWEEN a AND b` | a 以上 b 以下 | `amount BETWEEN 1000 AND 5000` |
| `LIKE` | 文字列の部分一致。`%` は「何文字でも」 | `name LIKE '%田%'`（田を含む）、`name LIKE '山%'`（山で始まる） |

- 文字列と日付は **`'` で囲みます**（Java の `"` とは違います）
- `=` は「等しい」という意味です（Java の `==`）

### ORDER BY：並べ替える

```sql
SELECT employee_code, name, hired_on FROM employees ORDER BY hired_on DESC, employee_code;
```

- `ASC`（小さい順・初期値）/ `DESC`（大きい順）
- 複数書くと、1つ目が同じときに2つ目で並べます

> **ORDER BY を書かないと、並び順は保証されません。** たまたま id 順に見えても、それに頼ってはいけません（Ch2 の HashMap と同じ考え方です）。

### LIMIT：件数を制限する

```sql
SELECT employee_code, name, hired_on FROM employees ORDER BY hired_on LIMIT 3;
```

`LIMIT 20 OFFSET 40` と書くと「41件目から20件」になります。画面のページ送り（Ch6）は、この仕組みで作られています。

### 演習 1-1（15分）

次の SQL を書いて実行してください。

1. 申請種別（`request_types`）をすべて表示する
2. 営業部（`department_id` が 3）の社員の、社員番号・氏名・入社日を、入社日の古い順に表示する
3. 金額（`amount`）が 10000円以上の申請の、件名・金額を、金額の大きい順に表示する

### 演習 1-2（15分）：条件を変えて

1. 演習 1-1 の 2 を、「営業部 **または** 人事部（`department_id` が 1）」に変える（`IN` を使う版と `OR` を使う版の両方）
2. 状態（`status`）が `'APPLIED'`（申請中）の申請を、申請日時（`applied_at`）の古い順に表示する
3. 氏名が「山」で始まる社員を表示する

### 別名（AS）

カラムに別の名前を付けて表示できます。

```sql
SELECT employee_code AS 社員番号, name AS 氏名 FROM employees;
```

## 4. 練習問題

1. 2020年に入社した社員（2020-01-01 から 2020-12-31 まで）を、入社日順に表示してください（`BETWEEN` を使う版と、`>=` と `<` を使う版の両方）
2. 次の SQL が何を取り出しているか、日本語で説明してください

   ```sql
   SELECT title, amount FROM approval_requests
   WHERE status = 'APPROVED' AND amount IS NOT NULL
   ORDER BY amount DESC LIMIT 3;
   ```

3. 次の SQL はエラーになります。理由を考えて直してください

   ```sql
   SELECT name FROM employees WHERE role = ADMIN;
   ```

---

課題：[assignments.md](assignments.md) の **ch03-01** に取り組みましょう。

次へ：[02 追加・更新・削除と制約](02-insert-update-delete.md)
