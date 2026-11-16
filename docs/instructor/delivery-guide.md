# 講師ガイド：教材を学習者に届ける（配付）

学習者には見せない資料です。

## 1. 全体の仕組み

リポジトリは2つあります。

| リポジトリ | 持ち主 | 中身 |
|---|---|---|
| `java-boot-camp`（このリポジトリ） | オーナー（非公開） | 教材の正本、模範解答、完成版アプリ、講師ガイド。**学習者は見ない** |
| `java-bootcamp-learner` | 学習者（非公開） | 学習者が clone して使う。講師は collaborator として招待されている |

講師は、このリポジトリで作った教材を、学習者のリポジトリに届けます。届け方は2通りです。

```
このリポジトリ（java-boot-camp）            学習者のリポジトリ（java-bootcamp-learner）
 learner-template/ ┐
 docs/materials/   ┼─ 初回（10/14）：develop と main に直接 push ──────▶ develop・main
 dist/learner-app/ ┘
                     2回目以降（章ごと）：
                       ① delivery/chXX ブランチを作って教材をコピー（スクリプト）
                       ② develop に向けて「教材 ChXX 配付」の PR を出す
                       ③ 講師がマージする ────────────────────────────▶ develop
                                                                        ↓
                                                         ④ 学習者が develop を pull して受け取る
```

- 学習者のリポジトリでは、**develop が「教材が届く場所」**、main は最終日（12/28）のリリースでだけ更新します（全体設計 §12）
- 2回目以降を PR にするのは、学習者が Ch5 で「pull」「merge」を実地で練習するためでもあります（PR は講師が自分でマージします）

## 2. 準備（最初に1回だけ）

| # | すること |
|---|---|
| 1 | 学習者から届いた collaborator の招待を承認する（GitHub の通知、またはメール） |
| 2 | 講師の PC に、学習者のリポジトリを clone する。**学習者ごとに個人フォルダを作り、その下に `java-bootcamp-learner` という名前で clone する**（下の「clone の置き場所」） |
| 3 | その clone の Git のメールアドレスを、講師の noreply アドレスにする（`git -C "$CLONE" config user.email 299482487+usk-dev-systems@users.noreply.github.com`, `git -C "$CLONE" config user.name YusukeW`）。学習者のリポジトリの履歴に残るため |

### clone の置き場所（学習者が複数いるとき）

学習者の GitHub のリポジトリ名は `java-bootcamp-＜氏名＞`（例：`java-bootcamp-x_yyyy`）です。講師の PC では、**学習者ごとの個人フォルダの下に、`java-bootcamp-learner` というフォルダ名で clone します。**（学習者の PC のフォルダ名と同じにそろえるためです）

```
~/rts/java-bootcamp-learners/        ← 置き場所（講師の PC の好きな場所でよい）
  x_yyyy/
    java-bootcamp-learner/           ← x_yyyy さんのリポジトリの clone
  g_familyname/
    java-bootcamp-learner/
```

```bash
# 学習者を決める（氏名。リポジトリ名の java-bootcamp- の後ろと同じ）
LEARNER=x_yyyy
LEARNERS_DIR=~/rts/java-bootcamp-learners
CLONE=$LEARNERS_DIR/$LEARNER/java-bootcamp-learner

# 最初の1回だけ：clone する
mkdir -p "$LEARNERS_DIR/$LEARNER"
git clone https://github.com/＜学習者のユーザー名＞/java-bootcamp-$LEARNER.git "$CLONE"
```

以降のコマンドの `"$CLONE"` は、この変数です。別の学習者に配付するときは、`LEARNER` を書き換えます。複数人への配付の流れは、[配付コマンド一覧](delivery-commands.md) にあります。

## 3. 初回の配付（10/14）

学習者が Ch0 の事前準備で、空のリポジトリを作って講師を招待した後に行います。

```bash
# このリポジトリの一番上で
python3 tools/delivery/deliver.py init "$CLONE"
```

入るもの：

| 入るもの | 学習者のリポジトリでの場所 |
|---|---|
| 雛形（練習用プロジェクト、Ch1・Ch2 の自動チェック用テスト、Ch3 の SQL、確認スクリプト、.gitignore など） | 一番上 |
| Ch0 の手順書 | `docs/ch00-git-setup/` |
| 共通ルール | `docs/rules/` |
| Ch1 の教材 | `docs/ch01-java-basics/` |

スクリプトが表示するコマンドで送ります。**develop を先に送る** と、学習者のリポジトリの既定のブランチが develop になります。

```bash
cd "$CLONE"
git push -u origin develop
git push -u origin main
```

送ったら、学習者のリポジトリの画面で、既定のブランチが develop になっていることを確かめます（なっていなければ、学習者が Ch0 の 03 の 3-3 で直します）。

## 4. 章ごとの配付（2回目以降）

### 時期と中身

| 章 | 配付する日 | 届けるもの | 学習者のリポジトリでの場所 |
|---|---|---|---|
| Ch2 | 10/23（金）の週次レビューの後 | 教材 | `docs/ch02-java-oop/` |
| Ch3 | 11/6（金）の週次レビューの後 | 教材 | `docs/ch03-sql/` |
| Ch4 | 11/13（金）の週次レビューの後 | 教材、**学習者版のアプリ（S5）** | `docs/ch04-http/`、`app/` |
| Ch5 | 11/16（月）〜11/17（火）午前のうち（学習者が Ch4 をしている間） | 教材、付録A、共通ルール（Ch5 からの Git のルール） | `docs/ch05-spring-boot/`、`docs/appendix/`、`docs/rules/` |
| Ch6 | 11/24（火） | 教材 | `docs/ch06-crud/` |
| Ch6 の conflict の演習（`ch06-conflict`） | 11/26（木）、学習者が ch06-01 の PR を出した後、マージする前 | `DepartmentRepository.java`（学習者と同じ場所を変えたもの） | `app/` |
| Ch7 | 12/2（水） | 教材、**認証の部品と pom.xml（S7 の追加分）**、付録B〜D | `docs/ch07-security/`、`app/`、`docs/appendix/` |
| Ch8 | 12/4（金）の週次レビューの後 | 教材 | `docs/ch08-testing/` |
| Ch9 | 12/11（金）の週次レビューの後 | 教材 | `docs/ch09-debugging/` |
| Ch9 の障害のブランチ（`bugs`） | 12/11（金）〜12/13（日）のうち（日ごとに分けてもよい） | `bugs/01`〜`bugs/13` のブランチ（`app/` を丸ごと入れ替えたもの。**develop にマージしない**） | ブランチ |
| Ch10 | 12/16（水） | 教材（仕様書の抜粋と Issue の本文を含む）。マージした後に、Issue を GitHub に登録する（`deliver.py issues`） | `docs/ch10-integration/`、Issues |

一覧は `python3 tools/delivery/deliver.py list` でも見られます（まだ作っていない章には「未作成」と表示されます）。章ごとにコピーして実行できるコマンドは、[配付コマンド一覧](delivery-commands.md) にまとめています。

### 手順

```bash
# 1. このリポジトリの一番上で、配付用のブランチを作る（例：Ch2）
python3 tools/delivery/deliver.py ch02 "$CLONE"

# 2. 中身を確かめる
git -C "$CLONE" diff --stat origin/develop..HEAD

# 3. 送って、PR を作る
cd "$CLONE"
git push -u origin delivery/ch02
gh pr create --base develop --head delivery/ch02 --title "教材 Ch2 Java オブジェクト指向 配付" --body-file <スクリプトが表示した PR の本文のファイル>
```

4. GitHub の画面で PR の中身を確かめ、**講師が自分でマージする**
5. 学習者に連絡する（例：「Ch2 の教材を配付しました。develop を pull してから、ch02-java-oop のブランチを作ってください」）
6. 講師の clone を develop に戻しておく：`git switch develop && git pull`

スクリプトは、次の場合に止まります。

| 止まる場合 | 対応 |
|---|---|
| 学習者のリポジトリの clone に、コミットしていない変更がある | 片付けてから実行する |
| 届ける教材がまだない（未作成） | 教材を作ってから実行する。ブランチは作られない |
| 届けてはいけないもの（模範解答、講師ガイド、計画書、完成版アプリ、`application-local.yml`）が含まれている | コピー元を確かめる |
| 届ける変更がない | すでに配付済みでないか確かめる |

### PR の本文

PR の説明欄に貼る本文は、**スクリプトが章ごとに作ります**（`dist/pr-body/ch02.md` など。作った場所は、スクリプトの最後に表示されます）。`gh pr create` の `--body-file` にそのファイルを指定するか、GitHub の画面で PR を作るときに、ファイルの中身を説明欄に貼り付けます。

Ch2 の場合の中身：

```markdown
## 配付する教材
- Ch2 Java オブジェクト指向（10/26 開始）

## 受け取り方
1. `git switch develop`
2. `git pull`
3. `git switch -c ch02-java-oop`

詳しくは docs/rules/git-workflow.md の「作業用のブランチ」を見てください。
```

Ch5 からは、3 が「教材の README の『Git』の手順で進める」になります（Issue ごとにブランチを作るため）。

## 5. 学習者のアプリ（app/）の配付で気をつけること

- **アプリ（S5）は Ch4 で届けます。** Ch4 でアプリを起動し、画面と API の通信を観察するためです（中身を読むのは Ch5 から）。Ch4 の配付の前に、スクリプトが自動で `tools/make-learner-version/make.py` を実行して、最新の学習者版（S5）を作ります
- Ch5 の教材は、学習者が 11/17 午後の「初めての PR」で Ch1〜Ch4 のブランチを develop に取り込んだ後に pull して受け取ります。それまでに配付の PR をマージしておきます
- **Ch7 の配付（S7 の追加分）は、学習者がすでに書いたコードに重ねます。** 上書きされるのは `pom.xml` だけで、認証の部品3つは新しいファイルです。学習者が `pom.xml` を自分で変えていた場合は conflict になるので、PR の画面で確かめてから学習者に伝えます
- **Ch10 の Issue** は、`python3 tools/delivery/deliver.py issues <clone>` で本文を作り、表示される `gh issue create` を講師が実行して登録します。手順は [Ch10 の講師ガイド](ch10-review.md#issue-の登録) にあります
- **Ch9 の障害のブランチ** は、`python3 tools/delivery/deliver.py bugs <clone> 01 02 …` で作ります。PR は作らず、ブランチを push するだけです。手順は [Ch9 の講師ガイド](ch09-review.md#障害のブランチの作り方) にあります
- **Ch6 の conflict の演習** は、学習者の PR と同じファイルを変えるための配付です。出す時期を間違えると conflict が起きません。手順は [Ch6 の講師ガイド](ch06-review.md#conflict-の演習の流れ) にあります
- Ch7 の配付を取り込んだ直後は、画面を開くと Spring Security の標準のログイン画面（「Please sign in」）に移り、API は 401 になります（SecurityConfig を学習者がまだ書いていないため）。これは想定どおりで、Ch7 の出発点です。学習者に「最初は全部締め出されます」と伝えておきます

## 6. やってはいけないこと

- **学習者のリポジトリに force push しない**（学習者の履歴が消えるため）
- 学習者の作業用のブランチに、講師が直接コミットしない（指摘は PR のコメントで行う）
- 模範解答（`answers/`）・講師ガイド（`docs/instructor/`）・計画書（`docs/plan/`）・完成版（`app-complete/`）を届けない（スクリプトでも止まる）

## 7. 確かめた動き（2026-10-10）

手元に GitHub の代わりの空のリポジトリを作り、初回の配付 → 学習者の clone → Ch2・Ch3 の配付 → 学習者の pull と Ch2 のブランチ作成、までを実際に流して確かめました。

- 学習者が clone すると develop が取り出され、Ch0・共通ルール・Ch1 の教材と、Ch1・Ch2 の自動チェック用テストがそろっている
- 講師用のもの（answers・docs/instructor・docs/plan）は含まれない
- まだ作っていない章を指定すると、ブランチを作らずに止まる

## 8. PDF の渡し方（Git を通さない）

PDF は、学習者のリポジトリには入れません。**必要なときに、講師がファイルを直接渡します**（チャットやメールに添付する、など）。学習者が普段読むのは、自分のリポジトリの `docs/` の Markdown（GitHub の画面や IntelliJ で読める）です。

| PDF | 渡す時期 | 理由 |
|---|---|---|
| `ch00.pdf` | 10/13 のキックオフ | 学習者のリポジトリができる前に、Ch0 の手順書が必要なため |
| `ch01.pdf`〜`ch10.pdf`・`appendix.pdf` | 学習者に頼まれたとき（任意） | 印刷して読みたい、などのとき |

作り方：

```bash
# このリポジトリの一番上で。dist/ に出力される（dist/ は Git に記録しない）
sh tools/md2pdf/run.sh ch00          # 1つ
sh tools/md2pdf/run.sh all           # 全部
```

- **教材を直したら、渡す前に作り直す**（表紙に作成日が入る）
- `curriculum.pdf` は講師用の `docs/plan/` から作るので、学習者に渡す前に中身を確かめる
- 模範解答・講師ガイドの PDF は作らない（`run.sh` の対象にもしていない）
