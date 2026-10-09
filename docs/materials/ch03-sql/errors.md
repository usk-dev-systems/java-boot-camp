# Ch3 よくあるエラーと調べ方

Workbench では、エラーは画面下の Output に赤い × と一緒に表示されます。`Error Code: 1064` のような **番号** と、英語の **メッセージ** を読みます。番号でこのページを検索（`Ctrl + F`）してください。

## 書き方のエラー

| 番号 | メッセージ（抜粋） | 意味 | よくある原因 | 直し方 |
|---|---|---|---|---|
| 1064 | `You have an error in your SQL syntax ... near '...'` | SQL の書き方が間違っている | つづりの間違い（`SELCT`）、カンマの過不足、`'` の閉じ忘れ、`;` の抜け | `near '...'` に書かれた **場所の直前** を見る |
| 1054 | `Unknown column 'nmae' in 'field list'` ／ `Unknown column 'ADMIN' in 'where clause'` | そのカラムはない | カラム名のつづり間違い。文字列を `'` で囲み忘れた（`role = ADMIN`） | テーブルのカラム名を確かめる（左の Schemas → テーブル → Columns）。文字列は `'` で囲む |
| 1146 | `Table 'shinsei.xxx' doesn't exist` | そのテーブルはない | テーブル名のつづり間違い、`schema.sql` を実行していない | テーブル名を確かめる。[01 の手順3](01-select.md#手順3テーブルを作りデータを入れる) を行う |
| 1046 | `No database selected` | どのデータベースを使うか決まっていない | 接続の Default Schema を設定していない | Schemas の `shinsei` をダブルクリック（太字になる）、または `USE shinsei;` を実行する |
| 1052 | `Column 'name' in field list is ambiguous` | どのテーブルのカラムか分からない | JOIN した両方のテーブルに同じ名前のカラムがある | `e.name` のように、別名を付けて書く |
| 1055 | `... is not in GROUP BY clause and contains nonaggregated column ...` | GROUP BY と SELECT が合っていない | GROUP BY に書いていないカラムを SELECT に書いた | SELECT のカラムを GROUP BY にも書くか、集計関数で囲む |
| 1111 | `Invalid use of group function` | 集計関数を使えない場所で使った | WHERE に `COUNT(*)` を書いた | 集計した結果の条件は HAVING に書く |

## 制約のエラー

| 番号 | メッセージ（抜粋） | 意味 | 直し方 |
|---|---|---|---|
| 1062 | `Duplicate entry 'D01' for key 'departments.uk_departments_code'` | UNIQUE（または主キー）の値が重複している | 別の値にする。すでにあるデータを SELECT で確かめる |
| 1048 | `Column 'name' cannot be null` | NOT NULL のカラムに NULL を入れようとした | 値を入れる |
| 1364 | `Field 'name' doesn't have a default value` | NOT NULL のカラムを INSERT で省略した | カラムと値を書き足す |
| 1452 | `Cannot add or update a child row: a foreign key constraint fails` | 外部キーの参照先（親）が存在しない | 存在する id を使う（例：部署 id を SELECT で調べる） |
| 1451 | `Cannot delete or update a parent row: a foreign key constraint fails` | 子のデータが残っている親を、削除しようとした | 子のデータ（例：その部署の社員）を先に削除するか、別の親に付け替える |
| 1406 | `Data too long for column 'code'` | 文字数がカラムの上限を超えた | `VARCHAR(10)` なら10文字以内にする |
| 1292 | `Incorrect date value: '2026-11-31' for column 'hired_on'` | 日付として正しくない（11月31日は存在しない、など） | 存在する日付を `'2026-11-30'` の形で書く。なお MySQL は `'2026/11/30'` のような区切りも受け付けるが、この教材では `-` に統一する |

## Workbench 特有のエラー

| 番号 | メッセージ（抜粋） | 意味 | 直し方 |
|---|---|---|---|
| 1175 | `You are using safe update mode and you tried to update a table without a WHERE that uses a KEY column` | 安全装置（Safe Updates）が、危ない UPDATE・DELETE を止めた | WHERE を書き忘れていないか確かめる。WHERE には主キーや UNIQUE のカラム（id、部署コード、社員番号など）を使う。**安全装置は外さないこと** |
| — | `Error Code: 2013. Lost connection to MySQL server during query` | 接続が切れた | MySQL のサービスが動いているか確かめる（Ch0 の errors.md） |
| 1045 | `Access denied for user 'bootcamp'@'localhost'` | パスワードが違う | パスワードを確かめる。忘れた場合は講師に連絡する（root で設定し直す） |

## エラーは出ないのに結果が違う

| 症状 | よくある原因 | 直し方 |
|---|---|---|
| 件数が多すぎる（同じ行が何度も出る） | JOIN の ON の条件が間違っている、または ON を書き忘れた | ON が「子の ○○_id ＝ 親の id」になっているか確かめる |
| 件数が少ない（出るはずの行が出ない） | INNER JOIN で、相手がいない行が消えた | 相手がいない行も出したいなら LEFT JOIN |
| `= NULL` で探しても0件 | NULL は `=` では探せない | `IS NULL` を使う |
| LEFT JOIN したのに、相手がいない行の件数が 1 になる | `COUNT(*)` を使った | `COUNT(相手のテーブルの id)` を使う |
| LEFT JOIN したのに、相手がいない行が消えた | 相手のテーブルの条件を WHERE に書いた（NULL の行が条件で消える） | 相手のテーブルの条件は ON に書く（発展） |
| 並び順が毎回違う、期待した順にならない | ORDER BY を書いていない | ORDER BY を書く |
| 平均に小数点以下がたくさん付く | AVG は小数で返る | 気になるなら `ROUND(AVG(amount))` で丸める |
