# Ch10 課題

Ch10 の課題は、[Issue](issues/README.md) そのものです。

| 課題 | Issue | 種類 | 目安の日 |
|---|---|---|---|
| ch10-01 | [#1 申請の Entity と Repository](issues/01-entity.md) | 必須 | 12/17 |
| ch10-02 | [#2 申請の登録・自分の申請の一覧・詳細（F12）](issues/02-apply.md) | 必須 | 12/18 |
| ch10-03 | [#3 承認・却下（F13）](issues/03-approve.md) | 必須 | 12/21 |
| ch10-04 | [#4 申請種別の削除のルール（R-18）](issues/04-request-type-rule.md) | 必須 | 12/21 |
| ch10-05 | [#5 申請の Service のテスト（F14）](issues/05-service-test.md) | 必須 | 12/22 |
| ch10-06 | [#6 承認待ち一覧（F15）](issues/06-pending.md) | 推奨 | 12/23 |
| ch10-07 | [#7 取り下げ（F16）](issues/07-withdraw.md) | 推奨 | 12/23 |
| ch10-08 | [#8 申請の Controller のテスト（F17）](issues/08-controller-test.md) | 推奨 | 12/24 |
| ch10-09 | [#9 承認履歴（F18）](issues/09-histories.md) | 発展 | 12/25 |
| ch10-10 | [#10 部署別の経費集計（F19）](issues/10-report.md) | 発展 | 12/25 |
| ch10-11 | [#11 リリースと最終レビュー](issues/11-release.md) | 必須 | 12/24・12/28 |

## 進め方の決まり

- 1つの Issue に、1つのブランチと1つの PR。PR の説明欄の最後に `Closes #番号`
- **前の Issue の PR がマージされる前に、次の Issue のブランチを作らない**（Ch6 と同じ）。待っている間は、次の Issue の仕様を読み、作るものの表を作っておく
- PR を出す前に、`.\mvnw.cmd test` がすべて成功すること。画面でも動きを確かめること
- Issue が終わるたびに、`notes/ch10/plan.md` の「実績」を書く
- 必須（#1〜#5）を終わらせてから、推奨・発展に進む

## Ch10 で使うメモ

| ファイル | いつ書く | 中身 |
|---|---|---|
| `notes/ch10/plan.md` | 12/17、Issue が終わるたび | 仕様を読んだメモ、見積もりと実績 |
| `notes/ch10/pitch.md` | 12/24 | 3分の説明（[05 の 1](05-release-and-interview.md#1-面談の準備)） |
| `notes/ch10/retrospective.md` | 12/28 | 11週間の振り返り（[05 の 3](05-release-and-interview.md#3-11週間の振り返り1228)） |

メモは、それぞれの Issue のブランチに一緒にコミットしてかまいません（plan.md は #1 のブランチで作り、以後の Issue のブランチで更新する）。
