# 障害 09：アプリが起動しない（その4）（講師用）

学習者には見せない資料です。学習者向けの報告は [incidents.md](../../docs/materials/ch09-debugging/incidents.md) にあります。

| 項目 | 内容 |
|---|---|
| 区分 | 必須 |
| 仕様書の候補 | B09 |
| 差分 | [bug.patch](bug.patch)（Ch8 を終えた時点の標準の版 `dist/learner-app/CH8` に当てる） |

## 症状（2026-10-10 に再現して確かめた結果）

起動しない。一番上：`Error creating bean with name 'authController'`。一番下：`No property 'nmae' found for type 'Employee'; Did you mean 'name'`

## テスト（`mvn test`）

すべて成功（Repository は Mock なので、メソッド名が正しいかは確かめられない）

## 想定する調べ方

一番上の authController に惑わされず、Caused by を一番下までたどる → No property 'nmae' → EmployeeRepository のメソッド名

## 原因

`EmployeeRepository` と `EmployeeService` で、名前検索のメソッド名が `findByNmaeContaining…`（`Name` のつづり違い）

## 模範の修正

両方を `findByNameContainingOrderByEmployeeCodeAsc` に戻す（IntelliJ の Rename（`Shift + F6`）で一度に直せる）

## よくある誤った直し方

`@Query` を付けて、名前の解析をさせないようにする（動くが、原因（つづり）を直していない）

## 再発を防ぐには（報告の例）

Repository のメソッド名は、IntelliJ の補完で書く。起動して確かめる
