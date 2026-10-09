# Chapter 3：SQL / Database

## 学習目的

Ch5 から作る「申請管理システム」は、データを MySQL に保存します。この Chapter では、そのアプリと **まったく同じテーブル** を使って、SQL でデータを取り出す・追加する・更新する・削除する練習をします。

現場では、Java のコードを読むのと同じくらい、**既存の SQL を読んで「何を取り出しているか」を理解する** 場面があります。書く練習に加えて、読む練習も重視します。

## 到達目標

- [ ] テーブル・レコード・カラム・主キー・外部キーを説明できる
- [ ] SELECT・WHERE・ORDER BY で、条件に合うデータを並べて取り出せる
- [ ] INSERT・UPDATE・DELETE でデータを変更でき、制約のエラーを読める
- [ ] COUNT・SUM・GROUP BY で集計できる
- [ ] INNER JOIN・LEFT JOIN で、複数のテーブルをつないで取り出せる
- [ ] 簡単なサブクエリを読める
- [ ] インデックスとトランザクションが何のためにあるかを説明できる
- [ ] 既存の SQL を読んで、何をしているかを日本語で説明できる

## 前提知識

- Ch0 で MySQL と MySQL Workbench を導入し、接続できていること
- Ch2 までの Java の内容（この Chapter では Java は書きませんが、「社員」「部署」「申請」の関係は Ch2 と同じです）

## 想定学習時間：36時間（11/9〜11/13）

| 日 | テーマ | 課題 |
|---|---|---|
| 11/9（月） | [01 データベースの準備と SELECT](01-select.md) | ch03-01 |
| 11/10（火） | [02 追加・更新・削除と制約](02-insert-update-delete.md) | ch03-02 |
| 11/11（水） | [03 集計と INNER JOIN](03-aggregate-and-join.md) | ch03-03、ch03-04 |
| 11/12（木） | [04 LEFT JOIN・サブクエリ・テーブルの関係](04-left-join-and-subquery.md) | ch03-05、ch03-06（推奨） |
| 11/13（金） | [05 インデックス・トランザクション・既存 SQL を読む](05-index-transaction-reading.md) ／ 週次レビュー | ch03-07、ch03-08 |

## 使うテーブル

申請管理システムの5つのテーブルです。詳しくは 01 と 04 で説明します。

| テーブル | 中身 | 件数 |
|---|---|---|
| `departments` | 部署 | 4 |
| `employees` | 社員 | 27 |
| `request_types` | 申請種別（経費精算・休暇・備品購入） | 3 |
| `approval_requests` | 申請 | 16 |
| `approval_histories` | 承認の履歴 | 4 |

## Git

```powershell
cd C:\dev\java-bootcamp-learner
git switch develop
git pull
git switch -c ch03-sql
```

`git pull` で、テーブルを作る SQL（`practice/sql/schema.sql`）と初期データ（`practice/sql/data.sql`）を受け取ります。

## SQL を置く場所

課題の SQL は `practice/sql/ch03/` に、課題ごとのファイル（例：`ch03-01.sql`）で保存してコミットします。演習の SQL は保存しなくてもかまいません。

## データを壊してしまったら

練習中に、データを消したり書き換えたりしても大丈夫です。`schema.sql` → `data.sql` の順に実行し直せば、いつでも最初の状態に戻ります（[01 の手順 3](01-select.md#手順3テーブルを作りデータを入れる)）。

## 困ったとき

- [errors.md](errors.md)：この Chapter でよく出るエラー
- [hints.md](hints.md)：課題のヒント
- [30分ルール](../rules/self-investigation.md#30分ルール)
