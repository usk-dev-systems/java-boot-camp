# 障害 06：アプリが起動しない（その2）（講師用）

学習者には見せない資料です。学習者向けの報告は [incidents.md](../../docs/materials/ch09-debugging/incidents.md) にあります。

| 項目 | 内容 |
|---|---|
| 区分 | 必須 |
| 仕様書の候補 | B06（当初は application-local.yml のパスワード違い。Git で配付できないため、application.yml のユーザー名に変更） |
| 差分 | [bug.patch](bug.patch)（Ch8 を終えた時点の標準の版 `dist/learner-app/CH8` に当てる） |

## 症状（2026-10-10 に再現して確かめた結果）

起動しない。ログの一番下：`java.sql.SQLException: Access denied for user 'shinsei'@'localhost' (using password: YES)`（制作環境では `@'172.18.0.3'`）

## テスト（`mvn test`）

すべて成功

## 想定する調べ方

起動のログ → Access denied → ユーザー名が `shinsei` になっている → 報告では `bootcamp` でつながる → application.yml の `username`

## 原因

application.yml の `spring.datasource.username` が `shinsei` になっている

## 模範の修正

`username: bootcamp` に戻す

## よくある誤った直し方

MySQL に `shinsei` というユーザーを作る（`[ask]`。設定の誤りを、環境で合わせることになる。チームの全員の環境を変える必要が出る）

## 再発を防ぐには（報告の例）

設定の変更も PR でレビューする。接続のエラーは、エラーに出ている値（ユーザー名・ホスト・DB 名）と設定を見比べる
