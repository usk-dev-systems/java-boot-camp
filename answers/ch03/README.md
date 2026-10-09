# Ch3 模範解答（講師用）

学習者には見せない資料です。

## 課題の模範解答

[sql/](sql/) に課題ごとの SQL があります。すべて MySQL 8.4 で実行して、課題の「正しい結果」と一致することを確かめています（`assignments.md` の正しい結果は、このファイルを実行した結果をそのまま載せたものです）。

| 課題 | ファイル | 備考 |
|---|---|---|
| ch03-01 | `sql/ch03-01.sql` | |
| ch03-02 | `sql/ch03-02.sql` | エラーになる手順を含む。続けて実行するには mysql コマンドの `--force` を付ける |
| ch03-03〜06 | `sql/ch03-03.sql` 〜 `sql/ch03-06.sql` | |
| ch03-07 | `sql/ch03-07.sql` | 答えは下の表 |
| ch03-08 | `sql/ch03-08.sql` | |
| ch03-09 | `sql/ch03-09.sql` | |

### 動作確認の方法（制作環境）

```bash
# MySQL 8.4 のコンテナで、DB とユーザーを作ってから実行する（パスワードはその場で決め、ファイルに残さない）
docker run -d --name ch03-mysql -e MYSQL_ROOT_PASSWORD=<root のパスワード> \
  -v "$(pwd)/learner-template/practice/sql":/sql:ro -v "$(pwd)/answers/ch03/sql":/answers:ro mysql:8.4
# 01-select.md の手順1の3行を root で実行したあと
docker exec -it ch03-mysql sh -c "mysql -ubootcamp -p --default-character-set=utf8mb4 shinsei < /sql/schema.sql"
docker exec -it ch03-mysql sh -c "mysql -ubootcamp -p --default-character-set=utf8mb4 shinsei < /sql/data.sql"
docker exec -it ch03-mysql sh -c "mysql -t -ubootcamp -p --default-character-set=utf8mb4 shinsei < /answers/ch03-01.sql"
```

## ch03-07 の答え

| # | 何をしているか | 行数 | アプリのどこで使うか |
|---|---|---|---|
| Q1 | 氏名に「田」を含む社員を、部署名つきで社員番号順に取り出す | 6 | 社員一覧の名前検索（F02） |
| Q2 | 経理部（部署 id 4）に所属する社員の数を数える | 1（値は 0） | **部署を削除する前** のチェック（R-14）。0 なら削除できる |
| Q3 | 部署コード D01 の部署の数を数える | 1（値は 1） | **部署を登録する前** の重複チェック（R-13）。1 以上なら「すでに使われています」 |
| Q4 | 鈴木 一郎（社員 id 3）の申請を、新しい順に、1ページ目（最大20件）だけ取り出す | 3 | 自分の申請一覧（F12）のページング |
| Q5 | 鈴木 一郎の申請の総件数を数える | 1（値は 3） | 同じ画面の「全何件」の表示（PageResponse の totalElements） |
| Q6 | 開発部の申請中の申請のうち、佐藤 花子（id 2）本人の申請を除いたものを、古い順に取り出す | 2 | 佐藤 花子（開発部の上長）の承認待ち一覧（F15・R-23） |
| Q7 | 申請 15（池田 恵のノートPC）を、佐藤 花子が却下する。申請中のときだけ更新される | 1行更新 | 却下（F13・R-41〜R-43） |
| Q8 | 申請種別ごとに、使われている申請の件数を数える（0件の種別も出す） | 3（9・4・3） | **申請種別を削除する前** のチェック（R-18）、または種別一覧の表示 |
| Q9 | 鈴木 一郎と同じ部署の上長（MANAGER）を探す | 1（佐藤 花子） | 鈴木さんの申請を承認できる人（R-20）。**ADMIN も承認できるが、この SQL には出ない** ことに気づけると良い |
| Q10 | 承認済みで金額のある申請の金額を、月ごと・部署ごとに合計する | 4 | 経費集計（F19）に近い。ただし F19 は「種別が金額を必要とするか」で判定する点が違う |

## 演習・練習問題の答え

| 問題 | 答え・ポイント |
|---|---|
| 01 演習1-1 (3) | 6行（180000・48000・32000・25000・15000・12000） |
| 01 練習1 | E009 加藤 大輔（2020-04-01）、E027 藤田 賢（2020-04-01）、E017 清水 健一（2020-10-01）。`hired_on BETWEEN '2020-01-01' AND '2020-12-31'` または `hired_on >= '2020-01-01' AND hired_on < '2021-01-01'` |
| 01 練習2 | 承認済みで金額のある申請のうち、金額の大きい上位3件の件名と金額（接待の会食費 25000、出張の宿泊費 15000、キーボードの購入 12000） |
| 01 練習3 | `ADMIN` を `'` で囲んでいないため、カラム名として扱われる（1054 `Unknown column 'ADMIN' in 'where clause'`）。`role = 'ADMIN'` |
| 02 練習2 | 申請中で 5000円未満の申請（申請 1 の 3200円、申請 5 の 4500円）の2件が承認済みになる。承認者や承認日時は入らないので、データとしてはおかしな状態になる（アプリでは Service が全項目を一緒に更新する理由） |
| 02 練習3 | 経理部には所属する社員がいないため、外部キーの制約に引っかからない |
| 03 練習1 | `SELECT d.name, MIN(e.hired_on), MAX(e.hired_on) FROM employees e INNER JOIN departments d ON e.department_id = d.id GROUP BY d.name;` |
| 03 練習2 | 承認済みの申請を、申請種別ごとに件数と金額の合計で集計している。休暇は金額がないので合計が NULL になる |
| 03 練習3 | `name` が employees と departments の両方にあり、どちらか分からない（1052）。`e.name` と書く |
| 04 練習1 | `FROM employees e INNER JOIN departments d ON ... LEFT JOIN approval_requests r ON r.applicant_id = e.id WHERE r.id IS NULL ORDER BY e.employee_code;`（または NOT EXISTS） |
| 04 練習2 | 内側の SELECT で鈴木 一郎の部署（開発部）が決まり、開発部の MANAGER は佐藤 花子だけだから |
| 04 練習3 | `FROM departments d LEFT JOIN employees e ON e.department_id = d.id LEFT JOIN approval_requests r ON r.applicant_id = e.id AND r.status = 'APPROVED'`。承認済みの条件を WHERE ではなく ON に書くのがポイント（WHERE に書くと、申請のない部署が消える） |
| 05 演習5-1 | 申請中の申請を、申請者の部署ごとに数え、多い順に並べている（開発部 3、営業部 2、人事部 1）。「部署ごとの未処理の申請の数」 |
| 05 練習1 | C。後方一致（`'%太郎'`）は、索引の並び（先頭の文字の順）を使って範囲を絞れない。EXPLAIN では `type` が `index`（全件を順に調べる）になる。B は `range` |
| 05 練習2 | 承認の UPDATE だけ成功して履歴の INSERT が失敗すると、「承認済みなのに履歴がない」データが残る。逆も起こりうる |
