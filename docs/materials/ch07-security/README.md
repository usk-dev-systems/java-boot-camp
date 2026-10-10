# Chapter 7：Spring Security

## 学習目的

今の申請管理システムは、**誰でも、ログインせずに、部署を削除できます**。会社のシステムとしては大問題です。

この Chapter では、Spring Security を使って、

- **ログイン**（あなたは誰か＝認証）
- **権限**（あなたはそれをしてよいか＝認可）

の仕組みを入れます。認証の部品の一部は講師が配付し、**設定（SecurityConfig）とログイン中の社員を返す API は自分で書きます**。

## 到達目標

- [ ] 認証と認可の違いを説明できる
- [ ] セッションと Cookie で「ログイン中」を覚えておく仕組みを説明できる
- [ ] パスワードをハッシュにして保存する理由を説明できる
- [ ] Spring Security が、Controller より前でリクエストを確かめていることを説明できる
- [ ] SecurityFilterChain で、ログイン・ログアウト・URL ごとの権限を設定できる
- [ ] ログイン中の社員を、Controller で受け取れる
- [ ] 401 と 403 の違いを説明できる
- [ ] CSRF とは何か、このアプリでどう防いでいるかを説明できる

## 前提知識

- Ch6 を終えていること

## 想定学習時間：16時間（12/3〜12/4）

| 日 | テーマ | 課題 |
|---|---|---|
| 12/3（木） | [01 認証の仕組みと配付物を読む](01-security-basics.md)、[02 ログインとログアウト](02-login-logout.md) | ch07-01 |
| 12/4（金） | [03 権限と CSRF](03-authorization-csrf.md)。**週次レビュー・チェックポイント2** | ch07-02、ch07-03 |

12/7 からは Ch8 に進みます。

## Git

12/2 に、講師が「教材 Ch7 配付」の PR で、教材と **認証の部品**（`pom.xml` と `security` フォルダの3つのファイル）を develop に入れます。

```powershell
git switch develop
git pull
```

> ⚠️ pull した直後から、**アプリの画面も API も、ログインしないと使えなくなります**。これは想定どおりで、ここから Ch7 が始まります（[01 の 3](01-security-basics.md#3-配付物を取り込む)）。

課題は、これまでと同じく Issue → `feature/{番号}-{概要}` → PR で進めます。

## 使うアカウント

初期データの社員は、全員パスワードが `password123` です（学習用。data.sql にはハッシュにした値が入っています）。

| メールアドレス | 氏名 | ロール |
|---|---|---|
| `yamada@example.com` | 山田 太郎 | ADMIN（管理者） |
| `sato@example.com` | 佐藤 花子 | MANAGER（上長。開発部） |
| `suzuki@example.com` | 鈴木 一郎 | EMPLOYEE（一般社員。開発部） |

## 困ったとき

- [errors.md](errors.md)：この Chapter でよく出るエラー
- [hints.md](hints.md)：課題のヒント
- [30分ルール](../rules/self-investigation.md#30分ルール)
