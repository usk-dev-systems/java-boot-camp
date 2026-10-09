# 05 インデックス・トランザクション・既存 SQL を読む（11/13）

## このテーマの目標

- インデックスが何のためにあるかを説明できる
- トランザクションで、複数の変更を「全部成功」か「全部取り消し」にできる
- **既存の SQL を読んで、何をしているかを日本語で説明できる**

---

## 1. インデックス

### 何のためにあるか

本の巻末の **索引** を思い浮かべてください。「トランザクション」という言葉が載っているページを探すとき、1ページ目から全部読む代わりに、索引を見ればすぐに分かります。

データベースの **インデックス** も同じです。インデックスがないと、データベースは条件に合う行を探すために全部の行を調べます。インデックスがあれば、目的の行にすぐたどり着けます。

`schema.sql` には、次のインデックスがあります。

| テーブル | インデックス | 速くなる検索 |
|---|---|---|
| employees | `idx_employees_name (name)` | 名前での検索 |
| approval_requests | `idx_approval_requests_applicant_applied (applicant_id, applied_at)` | 「自分の申請を新しい順に」 |
| approval_requests | `idx_approval_requests_status_applied (status, applied_at)` | 「申請中のものを古い順に」（承認待ち一覧） |

主キーと UNIQUE のカラムには、自動でインデックスが作られます。

### 注意点

| 注意点 | 説明 |
|---|---|
| インデックスは、書き込みを少し遅くする | 行を追加・更新するたびに、索引も直す必要があるため。何にでも付ければよいわけではない |
| 前方一致は効くが、部分一致は効きにくい | `name LIKE '山%'`（山で始まる）は索引で対象を絞り込めるが、`name LIKE '%山%'`（山を含む）は絞り込めず、全件を順に調べることになる。索引が「先頭の文字の順」に並んでいるため（本の索引でも「〜太郎で終わる言葉」は探しにくいのと同じ） |
| 件数が少ないうちは差が出ない | 27人の社員なら、全部調べても一瞬。何万件にもなると差が出る |

> インデックスを自分で設計する機会は、最初のうちは少ないはずです。「検索が遅い」という問題が起きたときに、「インデックスが関係しているかも」と思い出せれば十分です。インデックスが実際に使われているかを確かめる方法（EXPLAIN）は、課題 ch03-09（発展）で扱います。

## 2. トランザクション

### なぜ必要か

申請を承認するとき、データベースでは2つの変更をします。

1. `approval_requests` の状態を「承認済み」に変える
2. `approval_histories` に「承認した」という履歴を追加する

もし1が成功した直後に障害が起きて、2が失敗したら、「承認済みなのに履歴がない」というおかしなデータが残ります。
このような **ひとまとまりの変更を、「全部成功」か「全部なかったこと」のどちらかにする仕組み** が **トランザクション** です。

| 命令 | 意味 |
|---|---|
| `START TRANSACTION;` | トランザクションを始める |
| `COMMIT;` | ここまでの変更を確定する |
| `ROLLBACK;` | ここまでの変更をすべて取り消す |

> 銀行の振り込みでよく説明されます。「A さんの口座から引く」と「B さんの口座に足す」は、両方成功するか、両方なかったことになるかのどちらかでなければいけません。

### サンプル 5-A：ROLLBACK を体験する

1行ずつ `Ctrl + Enter` で実行してください。

```sql
START TRANSACTION;

UPDATE approval_requests SET status = 'APPROVED', approver_id = 2, decided_at = '2026-12-09 10:00:00'
WHERE id = 1 AND status = 'APPLIED';

SELECT id, status, approver_id FROM approval_requests WHERE id = 1;   -- APPROVED になっている

ROLLBACK;

SELECT id, status, approver_id FROM approval_requests WHERE id = 1;   -- APPLIED に戻っている
```

`ROLLBACK` で、トランザクションを始めてからの変更がすべて取り消されました。

> Workbench は初期状態では「1文ごとに自動で COMMIT する」設定（オートコミット）になっています。`START TRANSACTION;` を実行すると、COMMIT か ROLLBACK をするまで、自動の確定が止まります。

> Ch5 の Spring Boot では、Java のメソッドに `@Transactional` を付けるだけで、この START TRANSACTION・COMMIT・ROLLBACK を自動で行ってくれます。メソッドの途中で例外が起きると、自動で ROLLBACK されます。

### WHERE に状態を入れる理由

サンプルの UPDATE には、`AND status = 'APPLIED'` が付いています。すでに承認済みや却下済みの申請に、もう一度この UPDATE をしても、条件に合わないので **1行も変わりません**。
「申請中のものしか承認できない」という業務ルールを、SQL でも守っています（課題 ch03-08 で確かめます）。

## 3. 既存の SQL を読む

現場では、自分で SQL を書くより先に、**すでにある SQL を読む** ことが多くあります。障害の調査で「この画面は、どんな SQL でデータを取っているか」を調べる場面などです。

### 読む手順

| 順番 | 見るところ | 考えること |
|---|---|---|
| 1 | `FROM` と `JOIN` | どのテーブルから取っているか。何と何をつないでいるか |
| 2 | `WHERE` | どんな条件で絞っているか |
| 3 | `GROUP BY`・`HAVING` | 何ごとに集計しているか |
| 4 | `SELECT` | 何のカラムを出しているか |
| 5 | `ORDER BY`・`LIMIT` | どの順に、何件出しているか |
| 6 | 全体 | 画面のどこで使われていそうか。業務の言葉で言うと何か |

**SELECT から読まずに、FROM から読む** のがコツです。SQL は書く順番と、実際に処理される順番が違うためです。

### サンプル 5-B：読んでみる

```sql
SELECT r.id, e.name AS applicant_name, r.title, r.applied_at
FROM approval_requests r
INNER JOIN employees e ON e.id = r.applicant_id
WHERE r.status = 'APPLIED'
  AND e.department_id = 2
  AND r.applicant_id <> 2
ORDER BY r.applied_at;
```

| 順番 | 読み取れること |
|---|---|
| FROM・JOIN | 申請に、申請者の社員をつないでいる |
| WHERE | 申請中のもの、かつ申請者が開発部（部署 ID 2）、かつ申請者が社員 ID 2（佐藤 花子）ではない |
| SELECT | 申請 ID、申請者名、件名、申請日時 |
| ORDER BY | 申請日時の古い順 |
| 全体 | **開発部の上長である佐藤 花子さんの「承認待ち一覧」**。自分の申請は自分で承認できないので除いている |

このように、SQL を業務の言葉に言い直せるようになることが目標です。

### 演習 5-1（20分）

課題 ch03-07 に入る前に、次の SQL を上の手順で読み、業務の言葉で1文にまとめてください。そのあと実行して確かめます。

```sql
SELECT d.name, COUNT(*) AS cnt
FROM approval_requests r
INNER JOIN employees e ON e.id = r.applicant_id
INNER JOIN departments d ON d.id = e.department_id
WHERE r.status = 'APPLIED'
GROUP BY d.name
ORDER BY cnt DESC;
```

## 4. 練習問題

1. 次のうち、インデックス `idx_employees_name` で対象を絞り込めないのはどれですか？理由も説明してください

   - A：`WHERE name = '山田 太郎'`
   - B：`WHERE name LIKE '山%'`
   - C：`WHERE name LIKE '%太郎'`

2. トランザクションを使わずに、承認の UPDATE と履歴の INSERT を別々に実行したとき、どんな問題が起きる可能性があるか説明してください

---

課題：[assignments.md](assignments.md) の **ch03-07**（既存 SQL を読む）と **ch03-08**（トランザクション）に取り組みましょう。

これで Ch3 は終わりです。[checklist.md](checklist.md) で振り返ってください。
