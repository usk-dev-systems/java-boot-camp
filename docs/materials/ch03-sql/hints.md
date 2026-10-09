# Ch3 課題のヒント

ヒント1 → ヒント2 → ヒント3 の順に、少しずつ答えに近づきます。

---

## ch03-01 SELECT の基本

<details><summary>ヒント1：考え方</summary>

「どのテーブルから（FROM）」「どの条件で（WHERE）」「何を（SELECT）」「どの順に（ORDER BY）」を、日本語の問題文から1つずつ拾い出します。

</details>

<details><summary>ヒント2：つまずきやすいところ</summary>

- (3) 「新しい順」は `DESC`。「同じ入社日は社員番号順」は、ORDER BY に2つ目として社員番号を書く
- (4) 「含む」は `LIKE '%田%'`。`'田%'` だと「田で始まる」になる
- (5) 並べてから `LIMIT 5`

</details>

<details><summary>ヒント3：SQL の一部</summary>

```sql
SELECT employee_code, name, hired_on FROM employees
WHERE hired_on >= '2023-01-01'
ORDER BY hired_on DESC, employee_code;
```

</details>

## ch03-02 データの追加・更新・削除と制約

<details><summary>ヒント1：考え方</summary>

エラーになる手順は、エラーになるのが正解です。エラーメッセージを [errors.md](errors.md) で引いて、どの制約に違反したかを確かめます。

</details>

<details><summary>ヒント2：つまずきやすいところ</summary>

- 2 の部署 ID は、`SELECT id FROM departments WHERE code = 'D05';` で調べてから、その数字を INSERT に書く
- UPDATE・DELETE の WHERE には、部署コード（`code = 'D05'`）を使う。Workbench の Safe Updates でも止められない
- 8 は「子（社員）を先に消し、親（部署）を後に消す」順番

</details>

## ch03-03 集計と GROUP BY

<details><summary>ヒント1：考え方</summary>

「〜ごとの」と書いてあったら GROUP BY です。GROUP BY に書いたカラムと、集計関数だけを SELECT に書きます。

</details>

<details><summary>ヒント2：SQL の一部</summary>

```sql
SELECT status, COUNT(*) AS request_count
FROM approval_requests
GROUP BY status
ORDER BY request_count DESC;
```

(4) の件数の違いは、休暇の申請（金額が NULL）を思い出してください。

</details>

## ch03-04 INNER JOIN

<details><summary>ヒント1：考え方</summary>

出したい項目がどのテーブルにあるかを先に書き出します。(2) なら、申請者名は employees、申請種別名は request_types、件名と状態は approval_requests にあるので、3つのテーブルをつなぎます。

</details>

<details><summary>ヒント2：つまずきやすいところ</summary>

- つなぐ条件（ON）は「子の側の ○○_id ＝ 親の側の id」
- 両方のテーブルにある `name` は、`e.name`・`t.name` のように別名を付けて区別し、`AS` で出力の名前を付ける
- (4) は employees を2回、別々の別名（`applicant`・`approver`）でつなぐ

</details>

<details><summary>ヒント3：SQL の一部</summary>

```sql
FROM approval_requests r
INNER JOIN employees e ON r.applicant_id = e.id
INNER JOIN request_types t ON r.request_type_id = t.id
```

</details>

## ch03-05 LEFT JOIN

<details><summary>ヒント1：考え方</summary>

「0 件のものも出す」と書いてあったら LEFT JOIN です。全部出したい方（(1) なら部署、(2) なら社員）を FROM に書きます。

</details>

<details><summary>ヒント2：つまずきやすいところ</summary>

- 数えるのは `COUNT(*)` ではなく、相手のテーブルのカラム（`COUNT(e.id)`・`COUNT(r.id)`）
- (2) の「開発部の社員」の条件は WHERE に書く（`e.department_id = 2`）

</details>

## ch03-06 HAVING とサブクエリ

<details><summary>ヒント1：考え方</summary>

(1) は「集計した後」の条件なので HAVING。(2) は「平均」を先に求める SELECT を、WHERE の中に `( )` で書く。(3) は 04 のサンプル 4-D の形に、人事部の条件を足す。

</details>

## ch03-07 既存の SQL を読む

<details><summary>ヒント1：読み方</summary>

[05 の「読む手順」](05-index-transaction-reading.md#読む手順) のとおり、FROM → WHERE → GROUP BY → SELECT → ORDER BY の順に読みます。数字の id（2 や 3）は、employees や departments を SELECT して「誰・どこ」かを調べてから考えると、業務の言葉にしやすくなります。

</details>

<details><summary>ヒント2：Q2・Q3・Q8 の考え方</summary>

COUNT の結果が 0 か 1以上かで、アプリが次に何をするかを考えます。例えば「この部署コードがすでにあるか」を数えるのは、どんな操作の前でしょうか。

</details>

## ch03-08 トランザクション

<details><summary>ヒント1：つまずきやすいところ</summary>

- 1行ずつ `Ctrl + Enter` で実行する（⚡ で全部を一度に実行すると、途中の結果を確かめられない）
- ROLLBACK の前に Workbench の接続を閉じたり、別のタブで実行したりしないこと（同じ接続・同じタブの中でトランザクションが続いている）

</details>
