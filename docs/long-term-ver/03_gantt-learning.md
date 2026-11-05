# 長期版のガントチャート（共有用）

- 週20時間（平日2h×5＋休日5h×2。うち週次レビュー2h）で、**22週（約5か月）**。
- この図は、**開始日を 2026-11-16（月）と仮に置いた例**です。実際の日付は、スプレッドシート（`gantt-template.xlsx`）に開始日と学習時間を入れると自動で決まります（[04_gantt-spreadsheet.md](04_gantt-spreadsheet.md)）。
- このファイルは `plan-master.csv` から `tools/long-term/build.py` が作ります。直接は書き換えません。

## 凡例

| 表示 | 意味 |
|---|---|
| 赤いバー（crit） | 必須 |
| 明るいバー（active） | 推奨・発展 |
| 灰色のバー（done） | バッファ・復習日 |

## ガントチャート（Mermaid）

```mermaid
gantt
    title 長期版 22週（開始日を 2026-11-16 とした例）
    dateFormat YYYY-MM-DD
    axisFormat %m/%d
    todayMarker off

    section Ch0 環境構築
    必須 インストールと Git の基本 :crit, 2026-11-16, 2d
    必須 Git の設定と clone :crit, 2026-11-17, 1d
    必須 MySQL と IntelliJ の設定 :crit, 2026-11-18, 1d
    必須 最終確認とセルフチェック :crit, 2026-11-19, 1d

    section Ch1 Java 基礎
    必須 プログラムの基本構造と初めての commit :crit, 2026-11-20, 3d
    必須 変数・データ型・演算子 :crit, 2026-11-22, 3d
    必須 String と if 文 :crit, 2026-11-24, 5d
    必須 for 文 :crit, 2026-11-28, 2d
    推奨 switch・三項演算子 :active, 2026-11-29, 2d
    推奨 while・ネストした繰り返し :active, 2026-11-30, 2d
    必須 配列と Debugger :crit, 2026-12-01, 4d
    必須 メソッド・引数・戻り値 :crit, 2026-12-04, 2d
    必須 Ch1 まとめ課題 :crit, 2026-12-05, 1d

    section Ch2 Java オブジェクト指向
    必須 クラス・インスタンス・フィールド・メソッド :crit, 2026-12-05, 4d
    必須 コンストラクタ・カプセル化・static :crit, 2026-12-08, 5d
    必須 継承・オーバーライド・super :crit, 2026-12-12, 2d
    推奨 抽象クラス :active, 2026-12-13, 2d
    必須 interface・多態性 :crit, 2026-12-14, 5d
    必須 パッケージと複数クラスの演習 :crit, 2026-12-18, 2d
    必須 Collection・List・Map・enum :crit, 2026-12-19, 4d
    必須 例外・スタックトレース・null :crit, 2026-12-22, 5d
    必須 Optional・Stream を読む・日付 :crit, 2026-12-26, 2d
    推奨 Stream を書く・record :active, 2026-12-27, 2d

    section 復習・総合課題①
    必須 Java 総合課題（社員管理のコンソールアプリ）・復習日 :crit, 2026-12-28, 5d

    section Ch3 SQL
    必須 DB の基本と SELECT :crit, 2027-01-01, 2d
    必須 INSERT・UPDATE・DELETE と外部キー :crit, 2027-01-02, 4d
    必須 集計・GROUP BY・INNER JOIN :crit, 2027-01-06, 3d
    推奨 HAVING :active, 2027-01-09, 1d
    必須 LEFT JOIN・サブクエリを読む・リレーション :crit, 2027-01-09, 2d
    推奨 サブクエリを書く・ER 図 :active, 2027-01-11, 1d
    必須 Index・Transaction・既存 SQL の読解 :crit, 2027-01-11, 2d

    section Ch4 HTTP・REST
    必須 アプリの起動と HTTP の基本・開発者ツール :crit, 2027-01-12, 5d
    必須 REST と curl :crit, 2027-01-16, 1d

    section バッファ①
    バッファ 復習・遅れの吸収（Ch1〜Ch4 の弱いところ、発展課題） :done, 2027-01-17, 5d

    section Ch5 Spring Boot 基礎
    必須 初めての Pull Request とプロジェクトの構成 :crit, 2027-01-21, 3d
    必須 Maven・3つの層・Debugger :crit, 2027-01-23, 3d
    必須 DI・Entity・DTO・JPA・application.yml :crit, 2027-01-25, 5d
    必須 社員の名前検索（Issue → ブランチ → PR） :crit, 2027-01-29, 2d
    必須 入力チェック・例外処理・ログ :crit, 2027-01-30, 4d
    必須 トランザクション・設定 :crit, 2027-02-02, 4d
    推奨 プロファイル・Lombok・付録A :active, 2027-02-05, 2d

    section Ch6 Spring Boot CRUD
    必須 部署の一覧・詳細・登録と conflict の解消 :crit, 2027-02-06, 3d
    必須 部署の更新・削除 :crit, 2027-02-08, 3d
    必須 申請種別の CRUD :crit, 2027-02-10, 3d
    必須 検索・ページング・N+1 :crit, 2027-02-13, 2d
    推奨 ページングの実装・@Query :active, 2027-02-14, 1d
    必須 部署に内線番号を追加（改修） :crit, 2027-02-15, 4d

    section Ch7 Spring Security
    必須 認証の仕組みとログイン・ログアウト :crit, 2027-02-19, 3d
    必須 権限（URL 単位）・403・CSRF :crit, 2027-02-21, 2d
    必須 Ch7 の仕上げ :crit, 2027-02-23, 1d

    section バッファ②
    バッファ 復習・遅れの吸収（Ch5〜Ch7 の弱いところ、付録B） :done, 2027-02-23, 5d

    section Ch8 JUnit・Mockito
    必須 既存テストを読む・JUnit :crit, 2027-02-27, 2d
    必須 Service のテスト（正常系・異常系） :crit, 2027-02-28, 5d
    必須 Mockito（申請種別のテスト） :crit, 2027-03-04, 3d
    推奨 Controller のテスト（MockMvc） :active, 2027-03-07, 4d

    section 復習日②
    必須 復習日（Ch5〜Ch8 の弱いところ、未完了の課題の仕上げ） :crit, 2027-03-10, 4d

    section Ch9 デバッグ・障害調査
    必須 調査の8ステップ・API のエラー（障害01〜04） :crit, 2027-03-13, 4d
    必須 404・500・SQL・JPA の調査（障害10〜13） :crit, 2027-03-16, 5d
    必須 起動エラー・ログ調査（障害05〜09） :crit, 2027-03-20, 3d

    section Ch10 統合演習
    必須 仕様の読み込み・Issue の分割と見積もり・申請の Entity :crit, 2027-03-22, 3d
    必須 申請の登録・自分の申請・詳細 :crit, 2027-03-25, 2d
    必須 承認・却下 :crit, 2027-03-27, 2d
    必須 申請の Service のテスト :crit, 2027-03-29, 4d
    推奨 承認待ち一覧・取り下げ :active, 2027-04-02, 3d
    推奨 Controller のテスト・動作確認・面談対策 :active, 2027-04-04, 4d
    発展 承認履歴・経費集計 :active, 2027-04-08, 2d
    必須 最終レビュー・リリース PR・振り返り :crit, 2027-04-10, 2d
```

## 週ごとの表（学習18時間＋週次レビュー2時間）

| 週 | 学習する項目（週をまたぐ項目は、両方の週に載せる） |
|---|---|
| 第1週 | CH00-01 インストールと Git の基本（必須・3h）<br>CH00-02 Git の設定と clone（必須・1h）<br>CH00-03 MySQL と IntelliJ の設定（必須・2h）<br>CH00-04 最終確認とセルフチェック（必須・2h）<br>CH01-01 プログラムの基本構造と初めての commit（必須・8h）<br>CH01-02 変数・データ型・演算子（必須・8h） |
| 第2週 | CH01-02 変数・データ型・演算子（必須・8h）<br>CH01-03 String と if 文（必須・8h）<br>CH01-04 for 文（必須・5h） |
| 第3週 | CH01-04 for 文（必須・5h）<br>CH01-05 switch・三項演算子（推奨・3h）<br>CH01-06 while・ネストした繰り返し（推奨・2h）<br>CH01-07 配列と Debugger（必須・6h）<br>CH01-08 メソッド・引数・戻り値（必須・2h）<br>CH01-09 Ch1 まとめ課題（必須・2h）<br>CH02-01 クラス・インスタンス・フィールド・メソッド（必須・8h） |
| 第4週 | CH02-01 クラス・インスタンス・フィールド・メソッド（必須・8h）<br>CH02-02 コンストラクタ・カプセル化・static（必須・8h）<br>CH02-03 継承・オーバーライド・super（必須・6h） |
| 第5週 | CH02-03 継承・オーバーライド・super（必須・6h）<br>CH02-04 抽象クラス（推奨・2h）<br>CH02-05 interface・多態性（必須・8h）<br>CH02-06 パッケージと複数クラスの演習（必須・4h）<br>CH02-07 Collection・List・Map・enum（必須・8h） |
| 第6週 | CH02-07 Collection・List・Map・enum（必須・8h）<br>CH02-08 例外・スタックトレース・null（必須・8h）<br>CH02-09 Optional・Stream を読む・日付（必須・6h） |
| 第7週 | CH02-09 Optional・Stream を読む・日付（必須・6h）<br>CH02-10 Stream を書く・record（推奨・2h）<br>RV1-01 Java 総合課題（社員管理のコンソールアプリ）・復習日（必須・8h）<br>CH03-01 DB の基本と SELECT（必須・8h） |
| 第8週 | CH03-01 DB の基本と SELECT（必須・8h）<br>CH03-02 INSERT・UPDATE・DELETE と外部キー（必須・8h）<br>CH03-03 集計・GROUP BY・INNER JOIN（必須・6h）<br>CH03-04 HAVING（推奨・2h） |
| 第9週 | CH03-05 LEFT JOIN・サブクエリを読む・リレーション（必須・6h）<br>CH03-06 サブクエリを書く・ER 図（推奨・2h）<br>CH03-07 Index・Transaction・既存 SQL の読解（必須・4h）<br>CH04-01 アプリの起動と HTTP の基本・開発者ツール（必須・8h） |
| 第10週 | CH04-01 アプリの起動と HTTP の基本・開発者ツール（必須・8h）<br>CH04-02 REST と curl（必須・4h）<br>BF1-01 復習・遅れの吸収（Ch1〜Ch4 の弱いところ、発展課題）（バッファ・10h）<br>CH05-01 初めての Pull Request とプロジェクトの構成（必須・4h） |
| 第11週 | CH05-01 初めての Pull Request とプロジェクトの構成（必須・4h）<br>CH05-02 Maven・3つの層・Debugger（必須・8h）<br>CH05-03 DI・Entity・DTO・JPA・application.yml（必須・8h） |
| 第12週 | CH05-04 社員の名前検索（Issue → ブランチ → PR）（必須・4h）<br>CH05-05 入力チェック・例外処理・ログ（必須・8h）<br>CH05-06 トランザクション・設定（必須・6h） |
| 第13週 | CH05-07 プロファイル・Lombok・付録A（推奨・2h）<br>CH06-01 部署の一覧・詳細・登録と conflict の解消（必須・8h）<br>CH06-02 部署の更新・削除（必須・4h）<br>CH06-03 申請種別の CRUD（必須・8h） |
| 第14週 | CH06-03 申請種別の CRUD（必須・8h）<br>CH06-04 検索・ページング・N+1（必須・6h）<br>CH06-05 ページングの実装・@Query（推奨・2h）<br>CH06-06 部署に内線番号を追加（改修）（必須・8h） |
| 第15週 | CH06-06 部署に内線番号を追加（改修）（必須・8h）<br>CH07-01 認証の仕組みとログイン・ログアウト（必須・8h）<br>CH07-02 権限（URL 単位）・403・CSRF（必須・4h）<br>CH07-03 Ch7 の仕上げ（必須・4h） |
| 第16週 | BF2-01 復習・遅れの吸収（Ch5〜Ch7 の弱いところ、付録B）（バッファ・10h）<br>CH08-01 既存テストを読む・JUnit（必須・4h）<br>CH08-02 Service のテスト（正常系・異常系）（必須・8h） |
| 第17週 | CH08-02 Service のテスト（正常系・異常系）（必須・8h）<br>CH08-03 Mockito（申請種別のテスト）（必須・8h）<br>CH08-04 Controller のテスト（MockMvc）（推奨・8h） |
| 第18週 | CH08-04 Controller のテスト（MockMvc）（推奨・8h）<br>RV2-01 復習日（Ch5〜Ch8 の弱いところ、未完了の課題の仕上げ）（必須・8h）<br>CH09-01 調査の8ステップ・API のエラー（障害01〜04）（必須・8h） |
| 第19週 | CH09-02 404・500・SQL・JPA の調査（障害10〜13）（必須・8h）<br>CH09-03 起動エラー・ログ調査（障害05〜09）（必須・8h）<br>CH10-01 仕様の読み込み・Issue の分割と見積もり・申請の Entity（必須・8h） |
| 第20週 | CH10-01 仕様の読み込み・Issue の分割と見積もり・申請の Entity（必須・8h）<br>CH10-02 申請の登録・自分の申請・詳細（必須・4h）<br>CH10-03 承認・却下（必須・8h） |
| 第21週 | CH10-04 申請の Service のテスト（必須・8h）<br>CH10-05 承認待ち一覧・取り下げ（推奨・8h）<br>CH10-06 Controller のテスト・動作確認・面談対策（推奨・8h） |
| 第22週 | CH10-06 Controller のテスト・動作確認・面談対策（推奨・8h）<br>CH10-07 承認履歴・経費集計（発展・4h）<br>CH10-08 最終レビュー・リリース PR・振り返り（必須・8h） |
