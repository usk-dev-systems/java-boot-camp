# 障害 12：社員の登録ができない（講師用）

学習者には見せない資料です。学習者向けの報告は [incidents.md](../../docs/materials/ch09-debugging/incidents.md) にあります。

| 項目 | 内容 |
|---|---|
| 区分 | 推奨 |
| 仕様書の候補 | B12（当初の「申請の日付」は Ch10 の機能のため、社員の入社日に変更） |
| 差分 | [bug.patch](bug.patch)（Ch8 を終えた時点の標準の版 `dist/learner-app/CH8` に当てる） |

## 症状（2026-10-10 に再現して確かめた結果）

`POST /api/employees`（`"hiredOn":"2026-11-24"`）→ `400`・`リクエストの形式が正しくありません`・fieldErrors は空。ログ（DEBUG）：`リクエストを読み取れませんでした: JSON parse error: Cannot deserialize value of type 'java.time.LocalDate' from String "2026-11-24": …`

## テスト（`mvn test`）

失敗：`EmployeeControllerTest.create_success`（`Status expected:<201> but was:<400>`）、`create_conflict`、`create_invalid`

## 想定する調べ方

400 で fieldErrors が空 → JSON の変換の失敗 → DEBUG のログ → LocalDate の項目 → `EmployeeForm.hiredOn` の `@JsonFormat`

## 原因

`EmployeeForm.hiredOn` に `@JsonFormat(pattern = "yyyy/MM/dd")` が付いている。画面と仕様は `2026-11-24` の形で送るので、変換できない

## 模範の修正

`@JsonFormat` の行と import を消す（標準の ISO 8601（`yyyy-MM-dd`）で受け取る）

## よくある誤った直し方

画面の JavaScript で `/` 区切りに変えて送る（仕様（03-api の「日付は `"2026-12-28"`」）と違う）

## 再発を防ぐには（報告の例）

日付の形式は、仕様書（03-api の共通の決まり）にそろえる。Controller のテストを実行する
