# Chapter 6：Spring Boot CRUD

## 学習目的

Ch5 で読んだ社員の機能を **お手本** にして、部署と申請種別の機能を自分で作ります。

CRUD は、データの基本の4つの操作の頭文字です。

| | 意味 | HTTP | このアプリの例 |
|---|---|---|---|
| **C**reate | 登録 | POST | `POST /api/departments` |
| **R**ead | 読む（一覧・詳細） | GET | `GET /api/departments`、`GET /api/departments/1` |
| **U**pdate | 更新 | POST（このアプリの決まり） | `POST /api/departments/1/update` |
| **D**elete | 削除 | DELETE | `DELETE /api/departments/1` |

現場の新人の最初の仕事は、「既存の機能を参考にして、似た機能を作る」ことがほとんどです。この Chapter は、その練習です。後半では、**仕様書を読んで、既存の機能に項目を足す改修** も行います。

## 到達目標

- [ ] お手本の機能を読んで、同じ形で新しい機能（Entity〜Controller）を作れる
- [ ] 一覧・詳細・登録・更新・削除の API を作れる
- [ ] 更新で、Entity の値を変えるだけで UPDATE が実行される理由を説明できる
- [ ] 「ほかのデータから使われていたら削除できない」ルールを実装できる
- [ ] conflict を解消できる
- [ ] 多対一（`@ManyToOne`）の関係を説明できる
- [ ] ページングを実装できる（推奨）
- [ ] N+1 問題が何かを説明できる
- [ ] 仕様書を読んで、項目の追加（テーブル → Entity → DTO → 入力チェック）ができる

## 前提知識

- Ch5 を終えていること。特に ch05-03（名前検索）の PR がマージされていること

## 想定学習時間：40時間（11/26〜12/2）

| 日 | テーマ | 課題 |
|---|---|---|
| 11/26（木） | [01 部署の一覧・詳細・登録](01-department-list-create.md)、[02 conflict を解消する](02-conflict.md) | ch06-01、ch06-02 |
| 11/27（金） | [03 部署の更新・削除](03-department-update-delete.md)。**週次レビュー** | ch06-03 |
| 11/30（月） | [04 申請種別を作る](04-request-type.md) | ch06-04 |
| 12/1（火） | [05 ページングと N+1 問題](05-paging-and-n-plus-1.md) | ch06-05 |
| 12/2（水） | [06 改修：部署に内線番号を足す](06-add-extension.md) | ch06-06 |

12/3 からは Ch7 に進みます。

## Git

Ch5 と同じく、課題ごとに Issue を立て、`feature/{番号}-{概要}` のブランチで作業し、PR を出します。

```powershell
git switch develop
git pull
git switch -c feature/{番号}-{概要}
```

> ⚠️ **前の課題の PR がマージされてから、次の課題のブランチを作ってください。** マージ前に作ると、前の課題の変更が入っていない状態から始まってしまいます。待っている間は、次の課題の教材を読んで、Issue を立てておきましょう。

## 仕様書

この Chapter の課題は、「仕様書を読んで、そのとおりに作る」形です。必要な仕様は、各テーマの本文に表で載せています。**仕様に書いていないことで迷ったら、社員の機能と同じにしてください。** それでも決められなければ、講師に質問します（それも現場で大事な仕事です）。

## 困ったとき

- [errors.md](errors.md)：この Chapter でよく出るエラー
- [hints.md](hints.md)：課題のヒント
- [Ch5 の errors.md](../ch05-spring-boot/errors.md)：コンパイルエラー・起動のエラー・テストの失敗
- [30分ルール](../rules/self-investigation.md#30分ルール)
