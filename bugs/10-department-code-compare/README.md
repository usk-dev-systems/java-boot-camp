# 障害 10：部署名だけを変えると、更新できない（講師用）

学習者には見せない資料です。学習者向けの報告は [incidents.md](../../docs/materials/ch09-debugging/incidents.md) にあります。

| 項目 | 内容 |
|---|---|
| 区分 | 必須 |
| 仕様書の候補 | B10（当初の「申請種別のコードの比較」は Ch10 の機能のため、Ch8 の時点にある部署の更新に変更） |
| 差分 | [bug.patch](bug.patch)（Ch8 を終えた時点の標準の版 `dist/learner-app/CH8` に当てる） |

## 症状（2026-10-10 に再現して確かめた結果）

`POST /api/departments/1/update`：`{"code":"D01","name":"人事総務部"}` → `409`・`部署コード D01 はすでに使われています`。code を `D09` に変えると `200`

## テスト（`mvn test`）

失敗：`DepartmentServiceTest.update_duplicate`（例外が投げられない）、`update_success`（`UnnecessaryStubbing`：`existsByCodeAndIdNot` が呼ばれない）

## 想定する調べ方

409 → message でコードを検索 → `update` の if → 式の評価で `form.getCode() != department.getCode()` が true（中身は同じ "D01"）→ Ch1 の equals

## 原因

`DepartmentService.update` の重複の確認が、「部署コードを変えたときだけ確かめる」形に書き換えられ、比較に `!=`（参照の比較）を使っている。JSON の文字列と DB の文字列は別のオブジェクトなので、常に「変えた」と判定され、`existsByCode` が自分自身を見つけて 409 になる

## 模範の修正

`if (departmentRepository.existsByCodeAndIdNot(form.getCode(), id))` に戻す（テストが期待している形）。`!form.getCode().equals(department.getCode())` に直すだけでは、テスト2件が失敗したまま

## よくある誤った直し方

`!=` を `equals` に直して、テストのほうを書き換える（`[ask]`。テストが期待する設計（自分以外と重複していないか）に戻すほうが簡単で、Ch6 の仕様どおり。テストを書き換えるなら理由が必要）

## 再発を防ぐには（報告の例）

文字列は `equals` で比べる。テストでは同じリテラル（`"D01"`）が使い回されて `==` でも通ることがある（講師の補足：Long の -128〜127 も同じ。06-architecture §9 の注）
