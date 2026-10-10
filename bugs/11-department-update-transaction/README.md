# 障害 11：部署の更新が保存されない（講師用）

学習者には見せない資料です。学習者向けの報告は [incidents.md](../../docs/materials/ch09-debugging/incidents.md) にあります。

| 項目 | 内容 |
|---|---|
| 区分 | 推奨 |
| 仕様書の候補 | B11（当初の「申請の状態と履歴」は Ch10 の機能のため、部署の更新に変更） |
| 差分 | [bug.patch](bug.patch)（Ch8 を終えた時点の標準の版 `dist/learner-app/CH8` に当てる） |

## 症状（2026-10-10 に再現して確かめた結果）

`POST /api/departments/1/update` → `200`・`{"name":"人事総務部"…}`。直後の `GET /api/departments/1` → `"name":"人事部"`。SQL のログに `update departments` が出ない

## テスト（`mvn test`）

すべて成功（Service のテストは Entity の値の書き換えだけを確かめていて、トランザクションは確かめられない）

## 想定する調べ方

5つの段階（04 の 2）→ Service で Entity は変わる → SQL のログに UPDATE がない → 変更の自動検出の条件 → `update` のアノテーション

## 原因

`DepartmentService.update` の `@Transactional` が消えている。クラスの `@Transactional(readOnly = true)` が効き、読み取りだけのトランザクションでは変更の自動検出で UPDATE が実行されない。レスポンスは、Java の中で変えた Entity から作るので、新しい値に見える

## 模範の修正

`update` に `@Transactional` を戻す

## よくある誤った直し方

`departmentRepository.save(department)` を足す（readOnly のままなので、環境によっては保存されない、またはエラー。原因（トランザクションの設定）を直していない）

## 再発を防ぐには（報告の例）

書き込みをする Service のメソッドには、必ず `@Transactional` を付ける。Ch5 の 06 の演習。DB を直接見て確かめる
