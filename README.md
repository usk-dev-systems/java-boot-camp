# java-boot-camp（制作・講師用）

超短期Javaバックエンドプログラマー養成プログラム（2026-10-15〜2026-12-31）の、教材制作と講師用のリポジトリです。
**学習者には公開しません。** 学習者用のリポジトリは別に作ります。

## 資料

| ファイル | 内容 |
|---|---|
| [boot_camp_structure.md](boot_camp_structure.md) | 要件書（原本） |
| [docs/plan/00_overall-design.md](docs/plan/00_overall-design.md) | 制作計画・全体設計（要件書 §21 の22項目） |
| [docs/plan/01_weekly-curriculum.md](docs/plan/01_weekly-curriculum.md) | 週次・日次カリキュラム |
| [docs/plan/02_gantt-learning.md](docs/plan/02_gantt-learning.md) | 学習期間のガントチャート |
| [docs/plan/03_gantt-production.md](docs/plan/03_gantt-production.md) | 教材制作のガントチャート |

## 今後このリポジトリに追加するもの

全体設計の §18 で示した構成で、次のものを順に追加します。

- `docs/materials/`：教材の正本（学習者用リポジトリの `docs/` に配付する）
- `docs/instructor/`：講師ガイド、レビュー観点、よくある誤答
- `app-complete/`：統合演習アプリ（申請管理システム）の完成版
- `practice-complete/`：Ch1〜Ch4 の練習用プロジェクトの正本
- `answers/`：章ごとの模範解答
- `bugs/`：Ch9 の不具合シナリオ
- `tools/`：完成版から学習者用の版を作るスクリプト
