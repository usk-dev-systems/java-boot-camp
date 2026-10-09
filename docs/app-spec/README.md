# 統合演習アプリ「申請管理システム」仕様書（講師用）

- 作成日：2026-10-08（v1）
- 位置づけ：教材制作工程 P5（[全体設計 §19](../plan/00_overall-design.md#19-教材制作そのものの作業工程)）。フロントエンド完成版（P6）・バックエンド完成版（P8）・テスト完成版（P9）・Ch3 の SQL 教材（P7）は、この仕様書をもとに作る
- 学習者には、この仕様書を直接は見せない。Ch5 以降、必要な部分を「仕様書の抜粋」や Issue の形で配付する

## ファイル

| ファイル | 内容 |
|---|---|
| [01-overview.md](01-overview.md) | 目的、利用者と権限、機能一覧、どの Chapter で誰が作るか |
| [02-database.md](02-database.md) | ER 図、テーブル定義、インデックス、サンプルデータ |
| [03-api.md](03-api.md) | API の一覧、リクエスト・レスポンスの形、エラーの形 |
| [04-business-rules.md](04-business-rules.md) | 入力チェック、承認の権限、状態の遷移などの業務ルール |
| [05-screens.md](05-screens.md) | 画面の一覧と、各画面が呼ぶ API |
| [06-architecture.md](06-architecture.md) | パッケージとクラスの構成、設定、認証、テスト、学習者版の作り方、Ch9 の不具合の候補 |

## 主な設計判断

| 判断 | 理由 |
|---|---|
| 申請を表す名前は `ApprovalRequest`（テーブル `approval_requests`、API `/api/approval-requests`） | `Request` だけだと HTTP の Request（`@RequestBody` など）とまぎらわしく、入力 DTO が `RequestRequest` のような名前になるため |
| 入力用の DTO は `〜Form`、出力用は `〜Response` | 国内の Spring の現場でよく見る命名。`Request` との混同も避けられる |
| クラス名・テーブル名・API のパスを機能ごとに対応させる（Employee ↔ employees ↔ `/api/employees`） | 学習者が既存の機能からパターンを見つけやすくするため |
| 更新も POST、削除は DELETE | 全体設計 §15.4（オーナー決定） |
| 認証はセッション＋フォームログイン。CSRF は `csrf.spa()` で有効のまま | セキュリティを優先する。Spring Security 7.0 の公式の方法（Cookie `XSRF-TOKEN` → ヘッダー `X-XSRF-TOKEN`） |
| テーブルは `schema.sql` で作り、JPA には作らせない（`ddl-auto: validate`） | SQL（Ch3）とつながる。Entity とテーブルの食い違いが起動時に分かる（Ch9 の題材にもなる） |
| DB のパスワードは Git に入れない（`application-local.yml` に書き、`.gitignore` で除外） | 「秘密情報をコミットしない」を実際の作業で身につけさせるため |
| ページングの結果は独自の `PageResponse` で返す | Spring Data の `Page` をそのまま JSON にする形は、版によって形が変わりやすいため。形を自分で決める方が教材として分かりやすい |
| フロントエンドは最低限のデザイン・機能。色は3〜4色 | オーナー指示（2026-10-08） |
