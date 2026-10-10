# Chapter 10：統合演習

## 学習目的

いよいよ最後の Chapter です。申請管理システムの中心の機能である **申請と承認** を、仕様書を読んで自分で作ります。

これまでの Chapter は、本文で手順を説明してから課題に取り組みました。Ch10 は、**現場と同じ進め方** をします。

```
仕様書を読む → Issue を受け取る → 見積もる → ブランチを切る → 作る → テストを書く → PR を出す → レビューに対応する → マージされる → 次の Issue へ
```

本文で手順を細かく説明することはしません。仕様書・Issue・これまでの教材とコードを手がかりに、自分で考えて進めます。Ch5〜Ch9 で身に付けたことを、全部使います。

## 到達目標

- [ ] 仕様書を読んで、作るもの（Entity〜Controller・テスト）を自分で決められる
- [ ] Issue から始めて、PR がマージされるまでを、自分で進められる
- [ ] 作業を見積もり、実績と比べられる
- [ ] Service で業務のルール（権限・状態の遷移）を実装し、テストで確かめられる
- [ ] 作ったアプリについて、「どう動くか」「なぜこう作ったか」を説明できる

## 前提知識

- Ch9 を終えていること

## 想定学習時間：50時間（12/17〜12/25、12/28）

| 日 | すること | Issue |
|---|---|---|
| 12/17（木） | [01 仕様を読み、計画を立てる](01-plan.md)。申請の Entity・Repository | #1 |
| 12/18（金） | [02 申請する](02-apply.md)。**週次レビュー** | #2 |
| 12/21（月） | [03 承認・却下する](03-approve.md) | #3、#4 |
| 12/22（火） | 申請の Service のテスト、レビューへの対応 | #5 |
| 12/23（水） | [04 推奨・発展の機能](04-more-features.md)：承認待ち一覧、取り下げ | #6、#7 |
| 12/24（木） | 申請の Controller のテスト、全体の動作確認、[05 面談の準備](05-release-and-interview.md#1-面談の準備) | #8 |
| 12/25（金） | 承認履歴・経費集計（余裕があれば）。**週次レビュー** | #9、#10 |
| 12/28（月） | [05 リリースと最終レビュー](05-release-and-interview.md#2-リリース1228) | #11 |

12/26〜27（土日）と 12/29〜31 は予備日です。

## 使うもの

| もの | 場所 |
|---|---|
| 仕様書（申請・承認の部分） | [spec.md](spec.md) |
| Issue の一覧 | [issues/](issues/README.md)。講師が GitHub の Issues にも登録します |
| 画面 | すでにある（`my-approval-requests.html`・`approval-request-form.html`・`approval-request-detail.html`・`pending-approval-requests.html`・`expense-report.html`） |
| テーブルと初期データ | すでにある（`schema.sql`・`data.sql` の `approval_requests`・`approval_histories`） |

## Git

Issue ごとに、`feature/{Issue の番号}-{概要}` のブランチを切り、develop に PR を出します（Ch5 からの流れと同じ）。PR の説明欄の最後に `Closes #番号` を書きます。

12/28 に、**develop から main への「リリース」の PR** を出して、11週間の成果を完成版にします。

## 困ったとき

- [hints.md](hints.md)：Issue ごとのヒント（段階的に開く）
- これまでの教材：特に [Ch6](../ch06-crud/README.md)（CRUD）、[Ch7 の 03](../ch07-security/03-authorization-csrf.md)（権限）、[Ch8](../ch08-testing/README.md)（テスト）、[Ch9](../ch09-debugging/README.md)（調べ方）
- [30分ルール](../rules/self-investigation.md#30分ルール)
