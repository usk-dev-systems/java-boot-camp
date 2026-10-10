# Chapter 5：Spring Boot 基礎

## 学習目的

Ch4 では、申請管理システムを **外から** 観察しました。この Chapter では、その中身を読みます。

> ブラウザから届いたリクエストを、Controller が受け取り、Service が業務のルールを確かめ、Repository が DB とやり取りし、結果を JSON で返す

この流れを、社員の機能（完成済みのお手本）で読み解き、**小さな改修を2つ** 自分で行います。改修は、現場と同じく Issue を立て、ブランチを切り、Pull Request（PR）を出してレビューを受けます。

## 到達目標

- [ ] Pull Request を作り、レビューの指摘に対応できる
- [ ] Spring Boot のプロジェクトの構成（pom.xml、フォルダ、application.yml）を説明できる
- [ ] Controller・Service・Repository の役割の違いを説明できる
- [ ] 社員の API の処理の流れを、Debugger で追える
- [ ] DI（コンストラクタインジェクション）が何をしているかを説明できる
- [ ] Entity と DTO（Form・Response）を分ける理由を説明できる
- [ ] Spring Data JPA のメソッド名から、どんな SQL が実行されるかを読める
- [ ] 入力チェック（Bean Validation）を追加できる
- [ ] 共通の例外処理（`@RestControllerAdvice`）が何をしているかを説明できる
- [ ] ログを読み、`@Transactional` の役割を説明できる
- [ ] Lombok を使ったコードを読める

## 前提知識

- Ch4 を終えていること（アプリを起動できる、HTTP・JSON・curl が分かる）

## 想定学習時間：44時間（11/17 午後〜11/25）

| 日 | テーマ | 課題 |
|---|---|---|
| 11/17（火）午後 | [01 初めての Pull Request](01-first-pr.md) | — |
| 11/18（水） | [02 プロジェクトの構成と3つの層](02-project-and-layers.md) | ch05-01 |
| 11/19（木） | [03 DI・Entity・DTO・JPA](03-di-entity-dto-jpa.md) | ch05-02 |
| 11/20（金） | [04 小さな改修：社員の名前検索](04-name-search.md)。**週次レビュー** | ch05-03 |
| 11/24（火） | [05 入力チェック・例外処理・ログ](05-validation-exception-log.md) | ch05-04 |
| 11/25（水） | [06 トランザクション・設定・Lombok](06-transaction-config-lombok.md) | ch05-05 |

11/26 からは Ch6 に進みます。

## Git

Ch5 から、Git の使い方が変わります。[01](01-first-pr.md) で、新しい流れを順番に練習します。

| | Ch1〜Ch4 | Ch5 から |
|---|---|---|
| ブランチの単位 | Chapter ごとに1本 | **課題（Issue）ごとに1本** |
| ブランチ名 | `ch04-http` | `feature/{Issue の番号}-{概要}`（例：`feature/12-employee-name-search`） |
| develop への取り込み | （まだしない） | **PR を出し、講師のレビューを受けて、講師がマージする** |

読む練習やメモの課題（ch05-01・ch05-02・ch05-05）は、`ch05-notes` のブランチ1本にまとめます。

## 使うもの

- `app` フォルダ（申請管理システム）。IntelliJ で開いて起動できる状態にしておく（[Ch4 の 01](../ch04-http/01-http-basics.md#1-アプリを起動する30分)）
- 仕様書：`app` の画面や API の決まりは、課題文の中に必要な分だけ書いてあります

## 困ったとき

- [errors.md](errors.md)：この Chapter でよく出るエラー
- [hints.md](hints.md)：課題のヒント
- [30分ルール](../rules/self-investigation.md#30分ルール)
