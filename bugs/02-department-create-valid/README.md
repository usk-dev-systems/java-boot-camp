# 障害 02：部署名が空の部署を登録できてしまう（講師用）

学習者には見せない資料です。学習者向けの報告は [incidents.md](../../docs/materials/ch09-debugging/incidents.md) にあります。

| 項目 | 内容 |
|---|---|
| 区分 | 必須 |
| 仕様書の候補 | B02 |
| 差分 | [bug.patch](bug.patch)（Ch8 を終えた時点の標準の版 `dist/learner-app/CH8` に当てる） |

## 症状（2026-10-10 に再現して確かめた結果）

`POST /api/departments`：`{"code":"D05","name":""}` → `201`（名前のない部署ができる）。`{"code":"D06"}`（name なし）→ `500`・ログの一番下：`java.sql.SQLIntegrityConstraintViolationException: Column 'name' cannot be null`

## テスト（`mvn test`）

失敗：`DepartmentControllerTest.create_invalid`（`Status expected:<400> but was:<201>`）、`create_invalidCode`（3件）

## 想定する調べ方

再現 → Form のアノテーションは正しい → 働いていない → テストの失敗から `DepartmentController.create` に絞る → `update` の引数と見比べる

## 原因

`DepartmentController.create` の引数から `@Valid` が消えている

## 模範の修正

`create(@Valid @RequestBody DepartmentForm form)` に戻す

## よくある誤った直し方

Service で `if (form.getName().isBlank())` を足す（動くが、入力チェックの仕組みを使っていない。ほかの項目（code の形式）も漏れる）

## 再発を防ぐには（報告の例）

Controller のテストで、入力チェックの 400 を確かめる（既存の `create_invalid`）。レビューで、`@RequestBody` には必ず `@Valid` が付いているかを見る
