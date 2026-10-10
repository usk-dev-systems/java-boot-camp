# Ch9 の不具合シナリオ（講師用）

学習者には見せない資料です。教材は [docs/materials/ch09-debugging](../docs/materials/ch09-debugging/README.md)、講師ガイドは [docs/instructor/ch09-review.md](../docs/instructor/ch09-review.md) にあります。

## 仕組み

- 土台は、Ch8 を終えた時点の標準の版（`tools/make-learner-version/make.py` が作る `dist/learner-app/CH8`。S5 に Ch5〜Ch8 の模範解答と S7 を重ねたもの）
- 各フォルダの `bug.patch` を土台に当てると、その障害が起きる
- 学習者には、`tools/delivery/deliver.py bugs` で、`bugs/番号` のブランチとして届ける（`app/` を丸ごと入れ替える。develop にはマージしない）

| 番号 | フォルダ | 区分 | 種類 |
|---|---|---|---|
| 01 | [01-employee-department-null](01-employee-department-null/README.md) | 必須 | 500（NullPointerException） |
| 02 | [02-department-create-valid](02-department-create-valid/README.md) | 必須 | 入力チェックが働かない |
| 03 | [03-request-type-path](03-request-type-path/README.md) | 必須 | 404（URL の誤り） |
| 04 | [04-department-update-body](04-department-update-body/README.md) | 必須 | 400（`@RequestBody` がない） |
| 05 | [05-department-extension-column](05-department-extension-column/README.md) | 必須 | 起動しない（Entity とテーブル） |
| 06 | [06-datasource-username](06-datasource-username/README.md) | 必須 | 起動しない（DB の接続） |
| 07 | [07-request-type-service-bean](07-request-type-service-bean/README.md) | 必須 | 起動しない（Bean がない） |
| 08 | [08-sql-init-indent](08-sql-init-indent/README.md) | 必須 | 設定が効かない（YAML） |
| 09 | [09-repository-method-name](09-repository-method-name/README.md) | 必須 | 起動しない（メソッド名） |
| 10 | [10-department-code-compare](10-department-code-compare/README.md) | 必須 | 409（文字列の `!=`） |
| 11 | [11-department-update-transaction](11-department-update-transaction/README.md) | 推奨 | 保存されない（`@Transactional`） |
| 12 | [12-employee-date-format](12-employee-date-format/README.md) | 推奨 | 400（日付の形式） |
| 13 | [13-security-rule-order](13-security-rule-order/README.md) | 発展 | 403（Security の順番） |

## 確かめ方

土台を作り直したら（模範解答を変えたら）、すべてのパッチが当たり、症状が再現することを確かめる。

```bash
python3 tools/make-learner-version/make.py
for d in bugs/[0-9]*/; do
  rm -rf /tmp/bugcheck && cp -r dist/learner-app/CH8 /tmp/bugcheck
  (cd /tmp/bugcheck && git apply --check "$OLDPWD/$d/bug.patch") && echo "OK  $d" || echo "NG  $d"
done
```

2026-10-10 に、13本すべてについて、パッチを当てた版でテストを実行し、起動して curl で症状を再現した（各 README の「症状」と「テスト」はその結果）。
