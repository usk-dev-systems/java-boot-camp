# 講師用の地図：何がどこにあるか

講師用リポジトリ（`java-boot-camp`）の、何がどこにあるかの一覧です。**1 で「したいこと」から探し、2 で全体の構造を見ます。**

## 1. したいこと → 見る場所

| したいこと | 見る場所 |
|---|---|
| **配付の手順**（初回・章ごと・Ch9 の不具合・Ch10 の Issue・PDF） | `docs/instructor/delivery-guide.md` |
| 配付のコマンド | `tools/delivery/deliver.py`（`init`・`ch02`〜`ch10`・`ch06-conflict`・`bugs`・`issues`・`list`） |
| 配付の PR の説明欄に貼る本文 | `dist/pr-body/<章>.md`（配付のスクリプトが作る） |
| 学習者が、その日に何をするか | `docs/plan/01_weekly-curriculum.md` |
| 全体の日程（共有用） | `docs/plan/02_gantt-learning.md`（PDF：`dist/gantt-learning.pdf`） |
| 長期版（週20時間・22週）のカリキュラム・学習計画・進捗管理スプレッドシート | `docs/long-term-ver/README.md`（元データ：`plan-master.csv`、作り直し：`tools/long-term/build.sh`） |
| 章ごとの講師の進め方・レビュー観点・よくある誤答 | `docs/instructor/ch00-guide.md`、`ch01-review.md`〜`ch10-review.md` |
| 模範解答 | `answers/chNN/README.md`（Ch1・Ch2 のコードは `answers/practice-java/`、Ch3 の SQL は `answers/ch03/sql/`、Ch5〜Ch10 のアプリのコードは `answers/chNN/app/`） |
| Ch9 の不具合の原因と直し方 | `bugs/README.md`、`bugs/NN-…/README.md` |
| 学習者が読む教材 | `docs/materials/chNN-…/` |
| 共通ルール（AI の使い方・質問の仕方・完了の定義・Git・レビュー） | `docs/materials/rules/` |
| 日報・質問・週の振り返りのテンプレート | `docs/materials/rules/templates/` |
| PR の説明欄のひな形 | `learner-template/.github/pull_request_template.md` |
| Issue・ブランチ・PR をいつ使うか | `docs/materials/rules/git-workflow.md` の「早見表」 |
| Issue の書き方の例 | `docs/materials/ch05-spring-boot/04-name-search.md` の 2、`docs/materials/rules/git-workflow.md` の「Ch5 からのルール」、Ch10 の Issue の本文 `docs/materials/ch10-integration/issues/` |
| セルフチェック（学習者が Issue に貼る） | 各章の `docs/materials/chNN-…/checklist.md` |
| 申請管理システムの仕様 | `docs/app-spec/`（学習者には見せない。Ch10 の分は `docs/materials/ch10-integration/spec.md` に抜粋） |
| 申請管理システムの完成版 | `app-complete/` |
| 学習者版のアプリ（S5・S7-delta・CH8）を作る | `tools/make-learner-version/`（出力は `dist/learner-app/`） |
| PDF を作る | 教材：`sh tools/md2pdf/run.sh all`、ガント・この地図：`sh tools/md2pdf/mermaid_pdf.sh …`（出力は `dist/`） |
| 画面の見た目 | `docs/screenshots/` |
| これまでに決めたこと（決定事項ログ） | `docs/plan/00_overall-design.md` の冒頭 |
| 制作の進み具合 | `docs/plan/03_gantt-production.md` |

## 2. フォルダの地図

◎ は学習者のリポジトリに届くもの、それ以外は講師だけが使うものです。

```
java-boot-camp/
├── README.md                     このリポジトリの説明
├── boot_camp_structure.md        要件書（原本）
├── docs/
│   ├── plan/                     計画
│   │   ├── 00_overall-design.md      全体設計（22項目）と決定事項ログ
│   │   ├── 01_weekly-curriculum.md   日ごとのカリキュラム
│   │   ├── 02_gantt-learning.md      学習期間のガント
│   │   └── 03_gantt-production.md    教材制作のガントと進み具合
│   ├── instructor/               講師ガイド
│   │   ├── map.md                    この地図
│   │   ├── delivery-guide.md         配付の手順
│   │   ├── ch00-guide.md             Ch0 の段取り
│   │   └── ch01-review.md〜ch10-review.md   章ごとのレビュー観点・よくある誤答
│   ├── materials/              ◎ 教材の正本（学習者の docs/ に届く）
│   │   ├── rules/              ◎ 共通ルールとテンプレート
│   │   ├── ch00-git-setup/〜ch10-integration/   ◎ 各章（README・本文・課題・ヒント・エラー集・checklist）
│   │   └── appendix/           ◎ 付録A〜D
│   ├── app-spec/                 申請管理システムの仕様書（01〜06）
│   └── screenshots/              画面のスクリーンショット（場面ごと）
├── learner-template/           ◎ 学習者のリポジトリの雛形（初回の配付で届く）
│   ├── .github/                ◎ PR の説明欄のひな形
│   ├── practice/java/          ◎ Ch1・Ch2 の練習用プロジェクトと自動チェック用テスト
│   ├── practice/sql/           ◎ Ch3 の SQL（テーブルと初期データ）
│   ├── notes/                  ◎ 日報などを書く場所
│   └── tools/check-env.ps1     ◎ Ch0 の確認スクリプト
├── app-complete/                 申請管理システムの完成版（Spring Boot。テスト 67件）
├── answers/                      模範解答（ch01〜ch10、practice-java）
├── bugs/                         Ch9 の不具合13本（bug.patch と、原因・直し方）
├── tools/
│   ├── delivery/                 配付のスクリプト（deliver.py）と Ch6 の conflict の演習の配付物
│   ├── make-learner-version/     完成版から学習者版のアプリを作る
│   ├── md2pdf/                   PDF を作る（教材・ガント）
│   └── screenshots/              スクリーンショットを撮る
└── dist/                         作ったもの（PDF・学習者版のアプリ）。Git には記録しない
```

## 3. 学習者のリポジトリでは、どこに届くか

| 講師用リポジトリ | 学習者のリポジトリ | いつ |
|---|---|---|
| `learner-template/` の中身 | 一番上（`practice/`・`notes/`・`tools/`・`.github/`・README など） | 初回（10/14） |
| `docs/materials/rules/` | `docs/rules/` | 初回（Ch5 で最新を届け直す） |
| `docs/materials/chNN-…/` | `docs/chNN-…/` | Ch0・Ch1 は初回、Ch2 からは章ごと |
| `docs/materials/appendix/` | `docs/appendix/` | Ch5（付録A）、Ch7（付録B〜D） |
| `dist/learner-app/S5/`（`app-complete/` から作る） | `app/` | Ch4 |
| `dist/learner-app/S7-delta/` | `app/` に追加・上書き | Ch7 |
| `tools/delivery/ch06-conflict/` | `app/…/DepartmentRepository.java` | Ch6 の conflict の演習 |
| `bugs/NN-…/bug.patch`（CH8 に当てる） | ブランチ `bugs/NN`（`app/` を丸ごと入れ替え。develop にはマージしない） | Ch9 |
| `docs/materials/ch10-integration/issues/` | GitHub の Issues（講師が登録） | Ch10 |
| `dist/*.pdf` | （Git には入れない。講師が直接渡す） | Ch0 はキックオフ、ほかは任意 |

**学習者に届けてはいけないもの**：`answers/`・`docs/instructor/`・`docs/plan/`・`docs/app-spec/`・`app-complete/`・`bugs/`（の README）。配付のスクリプトは、これらを届けようとすると止まります（`docs/app-spec/` は配付の対象に含めていないので、届くことはありません）。
