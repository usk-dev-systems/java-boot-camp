# Ch6 よくあるエラー

コンパイルエラー・起動のエラー・テストの失敗の読み方は、[Ch5 の errors.md](../ch05-spring-boot/errors.md) にあります。ここでは、Ch6 で新しく出るものをまとめます。

## API の結果がおかしい

| 症状 | よくある原因 | 対処 |
|---|---|---|
| 更新・削除・登録で 500。ログに `Connection is read-only` | Service のそのメソッドに `@Transactional` を付け忘れた | `@Transactional` を付ける（[Ch5 の 06](../ch05-spring-boot/06-transaction-config-lombok.md#1-transactional)） |
| 更新が 200 なのに、DB の値が変わらない | `@Transactional` がない、または Entity の値を変えていない | Service の `update` を確かめる |
| 部署名だけ変えようとすると 409 | 重複の確認に `existsByCode` を使っている（自分自身と重複と判定される） | `existsByCodeAndIdNot` を使う |
| 削除が 200 で、本文に何か返る | `@ResponseStatus(HttpStatus.NO_CONTENT)` がない、または戻り値がある | 戻り値を `void` に |
| 社員がいる部署を削除すると 500 | R-14 の確認がない、または確認の後で削除している順番が逆 | 削除の **前に** `existsByDepartmentId` で確かめる |
| 使われている申請種別を削除すると 500 | R-18 は Ch10 で作るので、**今はこれで正しい** | — |
| `requiresAmount` を送らないのに 400 にならない | Form のフィールドが `boolean`（小文字） | `Boolean` にする |
| JSON の項目名が `requiresAmount` ではなく `isRequiresAmount` などになる | getter の名前が決まりと違う | `boolean` の getter は `isRequiresAmount()` |

## ログに出るエラー

### `Cannot delete or update a parent row: a foreign key constraint fails`

```
Caused by: java.sql.SQLIntegrityConstraintViolationException: Cannot delete or update a parent row:
  a foreign key constraint fails (`shinsei`.`approval_requests`, CONSTRAINT `fk_approval_requests_request_type`
  FOREIGN KEY (`request_type_id`) REFERENCES `request_types` (`id`))
```

ほかのテーブルから参照されている行を、削除しようとしました。この例は、「`approval_requests` の `request_type_id` が参照している申請種別」を消そうとしたものです。DB がデータを守ってくれていますが、アプリは 500 を返します。利用者に理由を伝えるには、削除の前に Service で確かめて、409 を返します（R-14・R-18）。

### `Schema validation: missing column [extension] in table [departments]`

Entity にフィールドを足したのに、テーブルに列がありません。`app/src/main/resources/schema.sql` を確かめます（`practice/sql/schema.sql` ではありません）。

### `Page index must not be less than zero` / `Page size must not be less than one`

`PageRequest.of(page, size)` に、マイナスのページ番号や 0 以下の件数を渡しました（`?page=-1` や `?size=0` を送ると起きます。API は 500 になります）。Controller で範囲をそろえてから渡します。

### `No property 'code' found for type 'Employee'`

`EmployeeRepository` に、部署のフィールド名でメソッドを書いています。社員から部署のコードをたどるなら `DepartmentCode`（`department` の `code`）のように書きます。

## Git

| 症状 | 対処 |
|---|---|
| `git merge develop` で `CONFLICT` | [02](02-conflict.md) の手順で解消する |
| conflict を解消したのに、`git commit` で `Committing is not possible because you have unmerged files` | 解消したファイルを `git add` していない |
| 解消の途中で分からなくなった | `git merge --abort` で、merge の前に戻る |
| PR の Files changed に、前の課題の変更まで出る | 前の課題の PR がマージされる前にブランチを作った。講師に相談する |
| コミットしたファイルに `<<<<<<<` が残っていた | 印を消して、もう一度コミットする |
