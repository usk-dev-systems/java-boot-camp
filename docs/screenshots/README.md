# 画面のスクリーンショット：統合演習アプリ（フロントエンド）

撮影日：2026-10-09　／　撮り直し：`python3 tools/screenshots/take.py`（模擬サーバーのデータで撮影。実際のバックエンドとは別）

ファイル名は `画面_テーマ.png`。`_phone` が付いたものはスマートフォン相当の幅（500px）。

| 場面 | フォルダ | 枚数 |
|---|---|---|
| [Ch5〜Ch6：認証なし（社員の API だけ実装済み）](#ch05-ch06_no-auth) | `ch05-ch06_no-auth` | 13 |
| [Ch7 以降：ログインしていない](#ch07-on_logged-out) | `ch07-on_logged-out` | 3 |
| [Ch7 以降：管理者（山田 太郎・人事部）](#ch07-on_admin) | `ch07-on_admin` | 23 |
| [Ch7 以降：上長（佐藤 花子・開発部）](#ch07-on_manager) | `ch07-on_manager` | 9 |
| [Ch7 以降：一般社員（鈴木 一郎・開発部）](#ch07-on_employee) | `ch07-on_employee` | 10 |

<a id="ch05-ch06_no-auth"></a>

## Ch5〜Ch6：認証なし（社員の API だけ実装済み）

学習者が Ch5 で最初に見る状態。ログインがなく、部署・申請種別・申請の API はまだ無いので「この機能はまだ実装されていません（404）」と表示される。社員登録の部署は数字で入力する。

### メニュー（light）

![メニュー light](app-frontend/ch05-ch06_no-auth/index_light.png)

### メニュー（dark）

![メニュー dark](app-frontend/ch05-ch06_no-auth/index_dark.png)

### 社員一覧（light）

![社員一覧 light](app-frontend/ch05-ch06_no-auth/employees_light.png)

### 社員一覧（dark）

![社員一覧 dark](app-frontend/ch05-ch06_no-auth/employees_dark.png)

### 社員詳細（light）

![社員詳細 light](app-frontend/ch05-ch06_no-auth/employee-detail_id3_light.png)

### 社員詳細（dark）

![社員詳細 dark](app-frontend/ch05-ch06_no-auth/employee-detail_id3_dark.png)

### 社員登録（light）

![社員登録 light](app-frontend/ch05-ch06_no-auth/employee-form_light.png)

### 社員登録（dark）

![社員登録 dark](app-frontend/ch05-ch06_no-auth/employee-form_dark.png)

### 部署（light）

![部署 light](app-frontend/ch05-ch06_no-auth/departments_light.png)

### 部署（dark）

![部署 dark](app-frontend/ch05-ch06_no-auth/departments_dark.png)

### 自分の申請（light）

![自分の申請 light](app-frontend/ch05-ch06_no-auth/my-approval-requests_light.png)

### 自分の申請（dark）

![自分の申請 dark](app-frontend/ch05-ch06_no-auth/my-approval-requests_dark.png)

### 社員一覧（light・スマートフォン幅）

![社員一覧 light・スマートフォン幅](app-frontend/ch05-ch06_no-auth/employees_light_phone.png)


<a id="ch07-on_logged-out"></a>

## Ch7 以降：ログインしていない

Ch7 でログインを作った後、ログインせずに開いた状態。どの画面を開いてもログイン画面に移る。

### ログイン（light）

![ログイン light](app-frontend/ch07-on_logged-out/login_light.png)

### ログイン（dark）

![ログイン dark](app-frontend/ch07-on_logged-out/login_dark.png)

### ログイン（light・スマートフォン幅）

![ログイン light・スマートフォン幅](app-frontend/ch07-on_logged-out/login_light_phone.png)


<a id="ch07-on_admin"></a>

## Ch7 以降：管理者（山田 太郎・人事部）

すべての機能が完成した状態を、管理者で見たもの。マスタ（社員・部署・申請種別）の登録・編集・削除と、経費集計ができる。

### メニュー（light）

![メニュー light](app-frontend/ch07-on_admin/index_light.png)

### メニュー（dark）

![メニュー dark](app-frontend/ch07-on_admin/index_dark.png)

### 社員一覧（light）

![社員一覧 light](app-frontend/ch07-on_admin/employees_light.png)

### 社員一覧（dark）

![社員一覧 dark](app-frontend/ch07-on_admin/employees_dark.png)

### 社員詳細（light）

![社員詳細 light](app-frontend/ch07-on_admin/employee-detail_id3_light.png)

### 社員詳細（dark）

![社員詳細 dark](app-frontend/ch07-on_admin/employee-detail_id3_dark.png)

### 社員登録（light）

![社員登録 light](app-frontend/ch07-on_admin/employee-form_light.png)

### 社員登録（dark）

![社員登録 dark](app-frontend/ch07-on_admin/employee-form_dark.png)

### 部署（light）

![部署 light](app-frontend/ch07-on_admin/departments_light.png)

### 部署（dark）

![部署 dark](app-frontend/ch07-on_admin/departments_dark.png)

### 申請種別（light）

![申請種別 light](app-frontend/ch07-on_admin/request-types_light.png)

### 申請種別（dark）

![申請種別 dark](app-frontend/ch07-on_admin/request-types_dark.png)

### 新規申請（light）

![新規申請 light](app-frontend/ch07-on_admin/approval-request-form_light.png)

### 新規申請（dark）

![新規申請 dark](app-frontend/ch07-on_admin/approval-request-form_dark.png)

### 自分の申請（light）

![自分の申請 light](app-frontend/ch07-on_admin/my-approval-requests_light.png)

### 自分の申請（dark）

![自分の申請 dark](app-frontend/ch07-on_admin/my-approval-requests_dark.png)

### 申請詳細（却下済み）（light）

![申請詳細（却下済み） light](app-frontend/ch07-on_admin/approval-request-detail_id4_light.png)

### 申請詳細（却下済み）（dark）

![申請詳細（却下済み） dark](app-frontend/ch07-on_admin/approval-request-detail_id4_dark.png)

### 承認待ち（light）

![承認待ち light](app-frontend/ch07-on_admin/pending-approval-requests_light.png)

### 承認待ち（dark）

![承認待ち dark](app-frontend/ch07-on_admin/pending-approval-requests_dark.png)

### 経費集計（light）

![経費集計 light](app-frontend/ch07-on_admin/expense-report_light.png)

### 経費集計（dark）

![経費集計 dark](app-frontend/ch07-on_admin/expense-report_dark.png)

### 部署（light・スマートフォン幅）

![部署 light・スマートフォン幅](app-frontend/ch07-on_admin/departments_light_phone.png)


<a id="ch07-on_manager"></a>

## Ch7 以降：上長（佐藤 花子・開発部）

同じ部署（開発部）の申請を承認・却下できる。件名にスクリプトを入れた申請（ID 15）が、文字のまま表示されることも確かめている。

### メニュー（light）

![メニュー light](app-frontend/ch07-on_manager/index_light.png)

### メニュー（dark）

![メニュー dark](app-frontend/ch07-on_manager/index_dark.png)

### 承認待ち（light）

![承認待ち light](app-frontend/ch07-on_manager/pending-approval-requests_light.png)

### 承認待ち（dark）

![承認待ち dark](app-frontend/ch07-on_manager/pending-approval-requests_dark.png)

### 申請詳細（池田 恵の備品購入・申請中）（light）

![申請詳細（池田 恵の備品購入・申請中） light](app-frontend/ch07-on_manager/approval-request-detail_id15_light.png)

### 申請詳細（池田 恵の備品購入・申請中）（dark）

![申請詳細（池田 恵の備品購入・申請中） dark](app-frontend/ch07-on_manager/approval-request-detail_id15_dark.png)

### 部署（light）

![部署 light](app-frontend/ch07-on_manager/departments_light.png)

### 部署（dark）

![部署 dark](app-frontend/ch07-on_manager/departments_dark.png)

### 申請詳細（池田 恵の備品購入・申請中）（light・スマートフォン幅）

![申請詳細（池田 恵の備品購入・申請中） light・スマートフォン幅](app-frontend/ch07-on_manager/approval-request-detail_id15_light_phone.png)


<a id="ch07-on_employee"></a>

## Ch7 以降：一般社員（鈴木 一郎・開発部）

自分の申請の取り下げはできるが、承認・却下とマスタの編集はできない。承認待ちの画面は権限がないと表示される。

### メニュー（light）

![メニュー light](app-frontend/ch07-on_employee/index_light.png)

### メニュー（dark）

![メニュー dark](app-frontend/ch07-on_employee/index_dark.png)

### 自分の申請（light）

![自分の申請 light](app-frontend/ch07-on_employee/my-approval-requests_light.png)

### 自分の申請（dark）

![自分の申請 dark](app-frontend/ch07-on_employee/my-approval-requests_dark.png)

### 申請詳細（鈴木 一郎の交通費・申請中）（light）

![申請詳細（鈴木 一郎の交通費・申請中） light](app-frontend/ch07-on_employee/approval-request-detail_id1_light.png)

### 申請詳細（鈴木 一郎の交通費・申請中）（dark）

![申請詳細（鈴木 一郎の交通費・申請中） dark](app-frontend/ch07-on_employee/approval-request-detail_id1_dark.png)

### 承認待ち（light）

![承認待ち light](app-frontend/ch07-on_employee/pending-approval-requests_light.png)

### 承認待ち（dark）

![承認待ち dark](app-frontend/ch07-on_employee/pending-approval-requests_dark.png)

### 部署（light）

![部署 light](app-frontend/ch07-on_employee/departments_light.png)

### 部署（dark）

![部署 dark](app-frontend/ch07-on_employee/departments_dark.png)

