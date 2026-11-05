# java-boot-camp（制作・講師用）

超短期Javaバックエンドプログラマー養成プログラム（2026-10-15〜2026-12-31）の、教材制作と講師用のリポジトリです。
**学習者には公開しません。** 学習者は、自分のアカウントに作ったリポジトリ（`java-bootcamp-learner`）を使い、講師がそこへ教材を配付します。

## 計画

| ファイル | 内容 |
|---|---|
| [boot_camp_structure.md](boot_camp_structure.md) | 要件書（原本） |
| [docs/plan/00_overall-design.md](docs/plan/00_overall-design.md) | 制作計画・全体設計（要件書 §21 の22項目）と、決定事項ログ |
| [docs/plan/01_weekly-curriculum.md](docs/plan/01_weekly-curriculum.md) | 週次・日次カリキュラム |
| [docs/plan/02_gantt-learning.md](docs/plan/02_gantt-learning.md) | 学習期間のガントチャート |
| [docs/plan/03_gantt-production.md](docs/plan/03_gantt-production.md) | 教材制作のガントチャートと、進み具合 |
| [docs/long-term-ver/](docs/long-term-ver/README.md) | 長期版（週20時間・22週）のカリキュラム・学習計画・ガントチャート、複数学習者の進捗管理スプレッドシート |

## 中身

| 場所 | 中身 | 学習者に届けるか |
|---|---|---|
| [docs/materials/](docs/materials/) | 教材の正本（Ch0〜Ch10、共通ルール、付録A〜D） | 届ける（学習者のリポジトリの `docs/`） |
| [learner-template/](learner-template/) | 学習者のリポジトリの雛形（練習用プロジェクト、Ch1・Ch2 の自動チェック用テスト、Ch3 の SQL、PR のひな形） | 届ける（初回） |
| [app-complete/](app-complete/) | 統合演習アプリ「申請管理システム」の完成版（Spring Boot 4.1、テスト 67件） | 届けない |
| [docs/app-spec/](docs/app-spec/README.md) | 申請管理システムの仕様書 | 届けない（必要な部分を教材に抜粋） |
| [answers/](answers/) | 章ごとの模範解答（Ch1〜Ch3 は練習用プロジェクト、Ch5〜Ch10 はアプリに重ねる差分） | 届けない |
| [bugs/](bugs/README.md) | Ch9 の不具合シナリオ13本（patch と原因・修正） | ブランチとして届ける（`bugs/NN`） |
| [docs/instructor/](docs/instructor/) | 講師ガイド（配付の手順、各章のレビュー観点・よくある誤答） | 届けない |
| [docs/screenshots/](docs/screenshots/README.md) | 画面のスクリーンショット（場面ごと） | 届けない |
| [tools/make-learner-version/](tools/make-learner-version/README.md) | 完成版から学習者版（S5・S7-delta）と、Ch9 の土台（CH8）を作る | — |
| [tools/delivery/](tools/delivery/deliver.py) | 学習者のリポジトリに配付するブランチを作る（push と PR は講師が行う） | — |
| [tools/md2pdf/](tools/md2pdf/run.sh) | 教材を PDF にする（`sh tools/md2pdf/run.sh all` → `dist/`） | — |
| [tools/screenshots/](tools/screenshots/) | スクリーンショットを撮る | — |

## 最初に読む

講師の方は、[講師用の地図](docs/instructor/map.md)（何がどこにあるか）と、[配付の手順書](docs/instructor/delivery-guide.md) から読んでください。配付の時期と中身、学習者のリポジトリの準備が書いてあります。
