# Chapter 8：JUnit / Mockito

## 学習目的

Ch5 から、テストを「直す」ことは何度かしてきました。この Chapter では、テストを **自分で書きます**。

テストは、「このコードは、こう動くはず」という約束を、コードで書いたものです。

- 自分の書いたコードが、仕様どおりに動くことを、**何度でも、一瞬で** 確かめられる
- 後で誰かがコードを変えたとき、約束を破っていたら **すぐに気づける**（Ch5・Ch6 で、あなたが既存のテストを壊したときのように）

現場では、「機能を作ったら、テストも書く」が当たり前です。PR のレビューでも、テストがあるかを見られます。

## 到達目標

- [ ] 既存のテストを読み、何を確かめているかを説明できる
- [ ] JUnit 5 でテストを書き、実行して、結果を読める
- [ ] 正常系と異常系のテストを書き分けられる
- [ ] 例外が投げられることを確かめるテストを書ける
- [ ] Mockito で Repository を Mock にして、Service のテストを書ける
- [ ] `when`・`verify` を使い分けられる
- [ ] MockMvc で Controller のテストを書ける（推奨）
- [ ] `git log -p`・`git blame` で、コードの変更の履歴を調べられる

## 前提知識

- Ch7 を終えていること（部署・申請種別の機能と、ログインがある状態）

## 想定学習時間：28時間（12/7 午後〜12/10）＋ 復習日（12/11）

| 日 | テーマ | 課題 |
|---|---|---|
| 12/7（月）午前 | Ch7 の仕上げ（終わっていない課題、CSRF の復習） | — |
| 12/7（月）午後 | [01 既存のテストを読む](01-read-tests.md) | ch08-01 |
| 12/8（火） | [02 Service のテストを書く](02-service-test.md) | ch08-02 |
| 12/9（水） | [03 Mockito を使いこなす](03-mockito.md) | ch08-03 |
| 12/10（木） | [04 Controller のテスト（MockMvc）](04-controller-test.md)（推奨） | ch08-04 |
| 12/11（金） | **復習日**：Ch5〜Ch8 で弱いところの復習、終わっていない課題の仕上げ。**週次レビュー** | — |

12/14 からは Ch9 に進みます。

## Git

これまでと同じく、Issue → `feature/{番号}-{概要}` → PR で進めます。ch08-01 だけは、`ch08-notes` のブランチにメモを書きます。

この Chapter では、**テストのコードだけ** を追加します。`src/main` のコードを変える必要はありません（変えたくなったら、それは不具合を見つけたということです。講師に相談してください）。

## テストを置く場所

```
app/src/test/java/com/example/shinsei/
├── controller/
│   ├── EmployeeControllerTest.java     お手本（配付）
│   └── DepartmentControllerTest.java   ch08-04 で作る
└── service/
    ├── EmployeeServiceTest.java        お手本（配付）
    ├── DepartmentServiceTest.java      ch08-02 で作る
    └── RequestTypeServiceTest.java     ch08-03 で作る
```

テストのクラスは、**テストするクラスと同じパッケージ** に、`〇〇Test` という名前で作ります。

## 困ったとき

- [errors.md](errors.md)：この Chapter でよく出るエラー
- [hints.md](hints.md)：課題のヒント
- [30分ルール](../rules/self-investigation.md#30分ルール)
