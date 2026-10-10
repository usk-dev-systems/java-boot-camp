# 障害 03：申請種別の画面が使えない（講師用）

学習者には見せない資料です。学習者向けの報告は [incidents.md](../../docs/materials/ch09-debugging/incidents.md) にあります。

| 項目 | 内容 |
|---|---|
| 区分 | 必須 |
| 仕様書の候補 | B03 |
| 差分 | [bug.patch](bug.patch)（Ch8 を終えた時点の標準の版 `dist/learner-app/CH8` に当てる） |

## 症状（2026-10-10 に再現して確かめた結果）

`GET /api/request-types` → `404`・`{"status":404,"error":"Not Found"}`。`GET /api/requesttypes` だと 200（一覧が返る）

## テスト（`mvn test`）

すべて成功（申請種別の Controller のテストがないため）

## 想定する調べ方

画面の 404 → 本文の形で「API がない」方の 404 と判断 → 開発者ツールの Request URL → `RequestTypeController` の `@RequestMapping` と見比べる

## 原因

`RequestTypeController` の `@RequestMapping("/api/requesttypes")`（`-` が抜けている）

## 模範の修正

`@RequestMapping("/api/request-types")` に戻す

## よくある誤った直し方

画面の JavaScript の URL を `/api/requesttypes` に変える（仕様（03-api）と違う。ほかの画面（新規申請）も直す必要が出る）

## 再発を防ぐには（報告の例）

URL は仕様書（03-api）からコピーする。Controller のテスト（`RequestTypeControllerTest`）があれば見つかった（Ch8 の ch08-05 の発展）
