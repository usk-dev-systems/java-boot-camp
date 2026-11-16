# 教材の配付コマンド一覧（Ch1〜Ch10）

[配付の手順書](delivery-guide.md)の内容を、**章ごとに、上から順に実行できるコマンド**として並べたものです。配付の考え方・止まる場合・やってはいけないことは、手順書を見てください。

- 配付する日・届けるもの：手順書の §4「章ごとの配付」の表
- 長期版（週20時間・22週）で配付するときも、コマンドは同じです（日付が「第N週」に変わるだけ。[長期版の学習計画](../long-term-ver/02_study-plan.md) の §5）

## 最初に（準備）

最初に1回、学習者のリポジトリを講師の PC に clone し、Git のメールアドレスを講師の noreply アドレスにします（手順書 §2）。clone は、**学習者ごとの個人フォルダの下に、`java-bootcamp-learner` という名前で置きます。**

```
~/rts/java-bootcamp-learners/
  x_yyyy/java-bootcamp-learner/        ← x_yyyy さんのリポジトリ（GitHub 上は java-bootcamp-x_yyyy）
  g_familyname/java-bootcamp-learner/
```

以降のコマンドでは、clone の場所を変数 `CLONE` で表します。**配付する学習者に合わせて、`LEARNER` だけを書き換えます。**

```bash
# 配付する学習者を決める（氏名。リポジトリ名 java-bootcamp-＜氏名＞ の氏名と同じ）
LEARNER=x_yyyy

# 以降のコマンドは、そのまま使える
CLONE=~/rts/java-bootcamp-learners/$LEARNER/java-bootcamp-learner
```

### 学習者が複数いるとき

- **配付は、学習者ごとに実行します**（`LEARNER` を変えて、同じ手順を繰り返す）。push と PR は外部への送信なので、学習者ごとに中身（`diff --stat`）を確かめてから実行します。ループで一括実行はしません。
- 手順1（`deliver.py` でブランチを作るところまで）はローカルだけの処理なので、全員分をまとめて作ってもかまいません。

```bash
# 例：全員分の Ch2 の配付ブランチだけを、まとめて作る（push と PR は含まない）
for LEARNER in x_yyyy g_familyname; do
  python3 tools/delivery/deliver.py ch02 ~/rts/java-bootcamp-learners/$LEARNER/java-bootcamp-learner
done
```

- 学習者によって進み具合が違うときは、まとめず、1人ずつ実行します。
- PR の本文（`dist/pr-body/chNN.md`）は、学習者に関係なく同じ内容なので、全員で共通に使えます。

## 一覧

| 章 | 配付のコマンド | 学習者のリポジトリでの PR | 補足 |
|---|---|---|---|
| Ch0・共通ルール・Ch1・雛形 | `deliver.py init` | なし（develop と main を直接 push） | **Ch1 は `init` で届く**。`ch01` というコマンドはない |
| Ch2 | `deliver.py ch02` | あり | |
| Ch3 | `deliver.py ch03` | あり | |
| Ch4 | `deliver.py ch04` | あり | 学習者版のアプリ（`app/`）も届く |
| Ch5 | `deliver.py ch05` | あり | 付録A・共通ルールも届く |
| Ch6 | `deliver.py ch06` | あり | |
| Ch6 の conflict の演習 | `deliver.py ch06-conflict` | あり | 学習者が ch06-01 の PR を出した後、マージする前に配付する |
| Ch7 | `deliver.py ch07` | あり | 認証の部品・付録B〜D も届く |
| Ch8 | `deliver.py ch08` | あり | |
| Ch9 | `deliver.py ch09` | あり | |
| Ch9 の障害のブランチ | `deliver.py bugs … 01〜13` | なし（ブランチを push するだけ） | develop にはマージしない |
| Ch10 | `deliver.py ch10` | あり | マージした後に、Issue を登録する（`deliver.py issues`） |

配付物の一覧は、`python3 tools/delivery/deliver.py list` でも見られます。

## 共通の手順（Ch2〜Ch10 の教材の配付）

どの章も、次の流れです。章の部分（`chNN`・PR のタイトル）だけが変わります。

```bash
# 1. このリポジトリ（java-boot-camp）の一番上で、配付用のブランチ delivery/chNN を作る
python3 tools/delivery/deliver.py chNN "$CLONE"

# 2. 中身を確かめる（想定した教材だけが入っているか）
git -C "$CLONE" diff --stat origin/develop..HEAD

# 3. 送って、PR を作る（push と PR は外部への送信。2 で確かめてから、講師が自分で実行する）
cd "$CLONE"
git push -u origin delivery/chNN
gh pr create --base develop --head delivery/chNN \
  --title "<下の表の PR のタイトル>" \
  --body-file ~/repository/java-boot-camp/dist/pr-body/chNN.md
```

そのあと：

1. GitHub の画面で PR の中身を確かめ、**講師が自分でマージする**
2. 学習者に連絡する（「Ch2 の教材を配付しました。develop を pull してから、ch02-java-oop のブランチを作ってください」など）
3. 講師の clone を develop に戻す：`git switch develop && git pull`

PR の本文（`dist/pr-body/chNN.md`）は、deliver.py が作ります。作った場所は、スクリプトの最後にも表示されます。

## 章ごとのコマンド

以下は、**1の `deliver.py` の行だけを、リポジトリの一番上で実行**し、2・3は上の共通の手順どおりです。コピーして実行できるように、3まで書きます。

### Ch0・共通ルール・Ch1・雛形（初回）

学習者が Ch0 の事前準備で空のリポジトリを作り、講師を招待した後に行います。Ch1 の教材は、ここで届きます。

```bash
# このリポジトリの一番上で
python3 tools/delivery/deliver.py init "$CLONE"

# 送る：develop を先に送ると、学習者のリポジトリの既定のブランチが develop になる
cd "$CLONE"
git push -u origin develop
git push -u origin main
```

送ったら、学習者のリポジトリの画面で、既定のブランチが develop になっていることを確かめます。

### Ch2

```bash
python3 tools/delivery/deliver.py ch02 "$CLONE"
git -C "$CLONE" diff --stat origin/develop..HEAD
cd "$CLONE"
git push -u origin delivery/ch02
gh pr create --base develop --head delivery/ch02 \
  --title "教材 Ch2 Java オブジェクト指向 配付" \
  --body-file ~/repository/java-boot-camp/dist/pr-body/ch02.md
```

### Ch3

```bash
python3 tools/delivery/deliver.py ch03 "$CLONE"
git -C "$CLONE" diff --stat origin/develop..HEAD
cd "$CLONE"
git push -u origin delivery/ch03
gh pr create --base develop --head delivery/ch03 \
  --title "教材 Ch3 SQL / Database 配付" \
  --body-file ~/repository/java-boot-camp/dist/pr-body/ch03.md
```

### Ch4（学習者版のアプリ `app/` も届く）

配付の前に、スクリプトが自動で `tools/make-learner-version/make.py` を実行し、最新の学習者版（S5）を作ります。

```bash
python3 tools/delivery/deliver.py ch04 "$CLONE"
git -C "$CLONE" diff --stat origin/develop..HEAD
cd "$CLONE"
git push -u origin delivery/ch04
gh pr create --base develop --head delivery/ch04 \
  --title "教材 Ch4 Web / HTTP / REST 配付" \
  --body-file ~/repository/java-boot-camp/dist/pr-body/ch04.md
```

### Ch5（付録A・共通ルールも届く）

Ch5 の教材は、学習者が「初めての PR」で Ch1〜Ch4 のブランチを develop に取り込んだ後に pull して受け取ります。それまでに、この配付の PR をマージしておきます。

```bash
python3 tools/delivery/deliver.py ch05 "$CLONE"
git -C "$CLONE" diff --stat origin/develop..HEAD
cd "$CLONE"
git push -u origin delivery/ch05
gh pr create --base develop --head delivery/ch05 \
  --title "教材 Ch5 Spring Boot 基礎 配付" \
  --body-file ~/repository/java-boot-camp/dist/pr-body/ch05.md
```

### Ch6

```bash
python3 tools/delivery/deliver.py ch06 "$CLONE"
git -C "$CLONE" diff --stat origin/develop..HEAD
cd "$CLONE"
git push -u origin delivery/ch06
gh pr create --base develop --head delivery/ch06 \
  --title "教材 Ch6 Spring Boot CRUD 配付" \
  --body-file ~/repository/java-boot-camp/dist/pr-body/ch06.md
```

### Ch6 の conflict の演習

**学習者が ch06-01 の PR を出した後、その PR をマージする前に**配付します。時期を間違えると conflict が起きません（[Ch6 の講師ガイド](ch06-review.md#conflict-の演習の流れ)）。

```bash
python3 tools/delivery/deliver.py ch06-conflict "$CLONE"
git -C "$CLONE" diff --stat origin/develop..HEAD
cd "$CLONE"
git push -u origin delivery/ch06-conflict
gh pr create --base develop --head delivery/ch06-conflict \
  --title "部署の一覧の並び順をそろえる" \
  --body-file ~/repository/java-boot-camp/dist/pr-body/ch06-conflict.md
```

### Ch7（認証の部品・付録B〜D も届く）

学習者がすでに書いたコードに重ねます。上書きされるのは `pom.xml` だけです。学習者が `pom.xml` を自分で変えていたら conflict になるので、PR の画面で確かめてから学習者に伝えます。取り込んだ直後は、画面が標準のログイン画面になり、API は 401 になります（想定どおり）。

```bash
python3 tools/delivery/deliver.py ch07 "$CLONE"
git -C "$CLONE" diff --stat origin/develop..HEAD
cd "$CLONE"
git push -u origin delivery/ch07
gh pr create --base develop --head delivery/ch07 \
  --title "教材 Ch7 Spring Security 配付" \
  --body-file ~/repository/java-boot-camp/dist/pr-body/ch07.md
```

### Ch8

```bash
python3 tools/delivery/deliver.py ch08 "$CLONE"
git -C "$CLONE" diff --stat origin/develop..HEAD
cd "$CLONE"
git push -u origin delivery/ch08
gh pr create --base develop --head delivery/ch08 \
  --title "教材 Ch8 JUnit / Mockito 配付" \
  --body-file ~/repository/java-boot-camp/dist/pr-body/ch08.md
```

### Ch9

```bash
python3 tools/delivery/deliver.py ch09 "$CLONE"
git -C "$CLONE" diff --stat origin/develop..HEAD
cd "$CLONE"
git push -u origin delivery/ch09
gh pr create --base develop --head delivery/ch09 \
  --title "教材 Ch9 デバッグ・障害調査 配付" \
  --body-file ~/repository/java-boot-camp/dist/pr-body/ch09.md
```

### Ch9 の障害のブランチ（`bugs/01`〜`bugs/13`）

**PR は作りません。ブランチを push するだけで、develop には絶対にマージしません**（学習者のコードが消えるため）。日ごとに分けて配付してもかまいません（番号を分けて、同じコマンドを実行する）。

```bash
# 13 個すべて
python3 tools/delivery/deliver.py bugs "$CLONE" 01 02 03 04 05 06 07 08 09 10 11 12 13

# 送る（deliver.py が最後に表示するコマンドと同じ）
cd "$CLONE"
git push -u origin bugs/01 bugs/02 bugs/03 bugs/04 bugs/05 bugs/06 bugs/07 bugs/08 bugs/09 bugs/10 bugs/11 bugs/12 bugs/13
```

一部だけ配付するときは、番号を絞ります（例：01〜04）。すでにあるブランチを指定すると、スクリプトが止まります。

```bash
python3 tools/delivery/deliver.py bugs "$CLONE" 01 02 03 04
cd "$CLONE" && git push -u origin bugs/01 bugs/02 bugs/03 bugs/04
```

### Ch10 と Issue の登録

教材の配付は、ほかの章と同じです。

```bash
python3 tools/delivery/deliver.py ch10 "$CLONE"
git -C "$CLONE" diff --stat origin/develop..HEAD
cd "$CLONE"
git push -u origin delivery/ch10
gh pr create --base develop --head delivery/ch10 \
  --title "教材 Ch10 統合演習 配付" \
  --body-file ~/repository/java-boot-camp/dist/pr-body/ch10.md
```

**PR をマージした後に**、Issue（11件）を GitHub に登録します。Issue の本文のリンクが、マージ後の develop を指すためです。

```bash
# 本文を dist/ch10-issues/ に作り、登録のコマンドを表示する（このリポジトリの一番上で）
python3 tools/delivery/deliver.py issues "$CLONE"
```

表示された `gh issue create --repo <owner>/<repo> --title "…" --body-file …` を、**内容を確かめてから、上から順に**実行します（番号の順に登録すると、教材の #1〜#11 と同じ順になります）。手順は [Ch10 の講師ガイド](ch10-review.md#issue-の登録) にあります。

## 補足

- **`deliver.py` がするのは、clone の中でブランチを作り、教材をコピーしてコミットするところまで**です。GitHub への push と PR の作成（外部への送信）は、講師が内容を確かめてから実行します。
- スクリプトが止まる場合（clone に未コミットの変更がある、届ける教材が未作成、届けてはいけないものが含まれる、届ける変更がない）は、手順書 §4 の表を見てください。
- **学習者のリポジトリに force push しません**（学習者の履歴が消えるため）。
