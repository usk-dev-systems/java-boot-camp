# 長期版（5か月・週20時間）

12週版（平日8時間）のカリキュラムを、**週20時間・22週（約5か月）**で学ぶ学習者向けに組み替えたものです。複数の学習者の進み具合を、Google スプレッドシートで一覧管理できます。

## 12週版との違い

| | 12週版 | 長期版 |
|---|---|---|
| 学習時間 | 平日8時間（約11週・408時間） | 週20時間（平日2h×5＋休日5h×2。うち週次レビュー2h）・22週（学習396時間） |
| 内容・教材・課題・模範解答・配付ツール | — | **同じ**（変えない） |
| 講師とのやり取り（配付・PR・Issue・レビュー） | — | 同じ。日付を「第N週」に置き換えるだけ |
| 日程の表し方 | 日付（10/15〜12/31） | **第N週**。開始日は学習者ごとにスプレッドシートに入れる |

教材の中の日付（「10/16（金）」など）は、12週版のままです。長期版では「第N週」で読み替えてください。

## ファイル

| ファイル | 中身 |
|---|---|
| [01_weekly-curriculum.md](01_weekly-curriculum.md) | 週次カリキュラム（22週）。週ごとの項目・区切り・配付 |
| [02_study-plan.md](02_study-plan.md) | 学習計画。時間の考え方、章ごとの時間配分、チェックポイント、遅れの判断、講師とのやり取り |
| [03_gantt-learning.md](03_gantt-learning.md) | 共有用のガントチャート（開始日を仮置きした例）と、週ごとの表 |
| [04_gantt-spreadsheet.md](04_gantt-spreadsheet.md) | **スプレッドシートの設計と使い方**（学習者の追加、入力のしかた、権限、取り込み） |
| [gantt-template.xlsx](gantt-template.xlsx) | スプレッドシートのひな形（Google スプレッドシートに取り込む） |
| [apps-script/Code.gs](apps-script/Code.gs) | 学習者の追加を自動化する Apps Script（**未検証**。手順は 04 を参照） |
| [plan-master.csv](plan-master.csv) | **元データ**（章・項目・区分・標準学習時間・備考）。ここを直して、下のスクリプトで作り直す |

## 作り直し・検証

```bash
# リポジトリの一番上で。ライブラリは使い捨てのコンテナにだけ入れる
sh tools/long-term/build.sh     # plan-master.csv から、01・03・02 の章の表・gantt-template.xlsx を作る
sh tools/long-term/verify.sh    # LibreOffice で数式を再計算し、期待値と突き合わせる（約60項目の検査）
```

- `01_weekly-curriculum.md`・`03_gantt-learning.md`・`gantt-template.xlsx` は、**plan-master.csv から作られます。直接は書き換えません。**
- 項目の時間・順番・備考を直すときは、plan-master.csv を直して `build.sh` を実行します。合計が「18時間×整数週」でないと、build.sh が止まります。
