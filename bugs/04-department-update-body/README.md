# 障害 04：部署の更新ができない（講師用）

学習者には見せない資料です。学習者向けの報告は [incidents.md](../../docs/materials/ch09-debugging/incidents.md) にあります。

| 項目 | 内容 |
|---|---|
| 区分 | 必須 |
| 仕様書の候補 | B04 |
| 差分 | [bug.patch](bug.patch)（Ch8 を終えた時点の標準の版 `dist/learner-app/CH8` に当てる） |

## 症状（2026-10-10 に再現して確かめた結果）

`POST /api/departments/1/update`：`{"code":"D01","name":"人事総務部"}` → `400`・fieldErrors：code `部署コードを入力してください`、name `部署名を入力してください`

## テスト（`mvn test`）

失敗：`DepartmentControllerTest.update`（`Status expected:<200> but was:<400>`）

## 想定する調べ方

正しく送っているのに必須のメッセージ → Form が空なのではと仮説 → `handleValidation` にブレークポイント → Form の値が null → 登録（動く）と更新（動かない）の引数を見比べる

## 原因

`DepartmentController.update` の引数の Form に `@RequestBody` がない。Spring は Form を JSON ではなくリクエストのパラメーター（`?code=…`）から作ろうとするので、すべて null になり、`@Valid` で必須のチェックに違反する

## 模範の修正

`update(@PathVariable Long id, @Valid @RequestBody DepartmentForm form)` に戻す

## よくある誤った直し方

`@Valid` を外す（400 は消えるが、null のまま更新して 500）

## 再発を防ぐには（報告の例）

Controller のテストで、更新の正常系を確かめる（既存の `update`）
