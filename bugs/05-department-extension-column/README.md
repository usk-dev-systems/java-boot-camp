# 障害 05：アプリが起動しない（その1）（講師用）

学習者には見せない資料です。学習者向けの報告は [incidents.md](../../docs/materials/ch09-debugging/incidents.md) にあります。

| 項目 | 内容 |
|---|---|
| 区分 | 必須 |
| 仕様書の候補 | B05 |
| 差分 | [bug.patch](bug.patch)（Ch8 を終えた時点の標準の版 `dist/learner-app/CH8` に当てる） |

## 症状（2026-10-10 に再現して確かめた結果）

起動しない。ログ：`Schema validation: missing column [extension_no] in table [departments]`

## テスト（`mvn test`）

すべて成功（Service・Controller のテストは DB を使わない）

## 想定する調べ方

起動のログ → 一番下の Caused by → Schema validation → `extension_no` という列名はどこから来たか → `Department` のフィールド名

## 原因

`Department` のフィールド名を `extension` から `extensionNo` に変えた。JPA はフィールド名から列名（`extension_no`）を作るので、テーブルの `extension` と合わない

## 模範の修正

フィールド名を `extension` に戻す（getter の名前は `getExtension` のままなので、ほかは変えなくてよい）

## よくある誤った直し方

schema.sql の列名を `extension_no` に変える（仕様（02-database）と違う。Ch3 の SQL とも食い違う）。`ddl-auto` を `update` にする（`[must]`。テーブルを JPA に変えさせない設定は、意図して validate にしている）

## 再発を防ぐには（報告の例）

Entity を変えたら、起動して確かめてから PR を出す。テストだけでは見つからない種類の不具合があることを知っておく
