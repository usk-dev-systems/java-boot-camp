# 01 初めての Pull Request（11/17 午後）

## このテーマの目標

- Pull Request（PR）が何のためのものかを説明できる
- 自分のブランチから develop に向けて PR を作れる
- レビューのコメントに対応できる
- develop を pull して、新しい教材を受け取れる

---

## 1. Pull Request とは

これまでの作業は、`ch01-java-basics` などの自分のブランチにだけ記録されていて、develop には入っていません。

**Pull Request（PR）** は、「このブランチの変更を、develop に取り込んでください」というお願いです。GitHub の画面で作ります。

```
ch04-http ──●──●──●
                    ╲  PR：「develop に取り込んでください」
develop ─────●───────●  ← レビューで OK になったら、講師がマージ（取り込み）する
```

現場では、**誰かが確かめてから** でないと、共有のブランチ（develop）には入りません。PR は、その「確かめる場所」です。

| 役割 | すること |
|---|---|
| PR を出す人（あなた） | 変更の説明を書く。指摘されたら直して、もう一度 push する |
| レビューする人（講師） | 変更を読み、コメントする。問題がなければ承認して、マージする |

## 2. 練習：Ch1〜Ch4 のブランチを PR にする（60分）

Ch1〜Ch4 のブランチを、1本ずつ PR にします。PR は4つです。

### 手順1：すべて push されているか確かめる

```powershell
cd C:\dev\java-bootcamp-learner
git switch ch04-http
git status
```

✅ `nothing to commit, working tree clean` と出れば OK。コミットしていない変更があれば、コミットして push します。

### 手順2：GitHub で PR を作る

1. ブラウザで、自分のリポジトリ（`https://github.com/{自分のユーザー名}/java-bootcamp-learner`）を開く
2. 上の **Pull requests** タブ → 緑の **New pull request**
3. 次のように選ぶ

   | 欄 | 選ぶもの |
   |---|---|
   | base | `develop`（取り込む先） |
   | compare | `ch01-java-basics`（取り込みたいブランチ） |

4. 下に変更の一覧が出たら、**Create pull request**
5. タイトルと説明を書く（説明欄には、ひな形が最初から入っています）

   | 欄 | 書くこと |
   |---|---|
   | タイトル | `Ch1 Java 基礎` |
   | 何をしたか | `Ch1 の演習と課題 ch01-01〜ch01-12` |
   | なぜそうしたか | `Ch1 の作業を develop に取り込むため` |
   | どう確認したか | `IntelliJ で Ch1 のテストを実行し、すべて成功した` |

6. **Create pull request** を押す

同じ手順で、`ch02-java-oop`・`ch03-sql`・`ch04-http` の PR も作ります。

> ⚠️ base を `main` にしないでください。main は最終日（12/28）にだけ使います。間違えたら、PR の画面の右上の **Edit** から base を変えられます。

### 手順3：PR の画面を見る

作った PR を開くと、タブが並んでいます。

| タブ | 中身 |
|---|---|
| Conversation | 説明と、レビューのコメントのやり取り |
| Commits | この PR に含まれるコミットの一覧 |
| Files changed | 変更したファイルと、変更の中身（`git diff` と同じ） |

**Files changed** を開いて、意図しないファイル（パスワードを書いたファイル、`.idea`、`target` など）が入っていないかを、自分でも確かめます。

### 手順4：講師に連絡する

「Ch1〜Ch4 の PR を作りました」と講師に連絡します。講師がレビューして、コメントを付けます。

## 3. レビューのコメントに対応する

コメントには、ラベルが付いています（[レビューの進め方](../rules/review-process.md#コメントのラベル)）。

| ラベル | 対応 |
|---|---|
| `[must]` | 直す |
| `[want]` | できれば直す。直さないなら理由を返信する |
| `[ask]` | 返信で答える |
| `[good]` | 対応は不要 |

**直すときは、そのブランチに追加でコミットして push するだけ** です。PR を作り直す必要はありません。push すると、PR に自動で追加されます。

```powershell
git switch ch02-java-oop
# （IntelliJ で直す）
git add .
git commit -m "ch02-05: レビューの指摘を受けて変数名を修正"
git push
```

直したら、コメントに「修正しました（コミットの番号）」と返信します。コミットの番号は、`git log --oneline -1` の先頭の7文字です。

講師が承認すると、講師が **Merge pull request** を押してマージします。PR の上に紫色の **Merged** が出れば完了です。

## 4. develop を pull して、Ch5 の教材を受け取る

4つの PR がすべてマージされたら、手元の develop を最新にします。

```powershell
git switch develop
git pull
```

✅ `docs\ch05-spring-boot` のフォルダができていて、`practice\java\src\main\java\bootcamp` に Ch1・Ch2 のコードが入っていれば OK。develop に、Ch1〜Ch4 の作業と、講師が配った Ch5 の教材の両方が集まりました。

マージが終わったブランチは、手元から消してかまいません（GitHub には残っています）。

```powershell
git branch -d ch01-java-basics
```

> `-d` は、develop に取り込み済みのブランチしか消しません。取り込まれていないと `not fully merged` と出て止まるので、安全です。

## 5. Ch5 からの Git の流れ

ここからは、課題ごとに次の流れで進めます。04 の名前検索の課題で、実際にやります。

| # | すること | 内容 |
|---|---|---|
| ① | Issue を立てる | GitHub の Issues タブで、「何をするか」を書く。番号（#12 など）が振られる |
| ② | ブランチを切る | develop を pull してから `git switch -c feature/12-employee-name-search` |
| ③ | 作る・コミットする | これまでと同じ。テストを実行して、すべて成功することを確かめる |
| ④ | PR を出す | 説明欄の最後に「Closes #12」と書く |
| ⑤ | レビューに対応する | 追加でコミットして push |
| ⑥ | 講師がマージする | Issue も自動で閉じる |
| ⑦ | develop を pull | 次の課題へ |

読む課題やメモの課題は、Issue を立てずに `ch05-notes` のブランチにまとめます（Ch5 の終わりに1つの PR にします）。

```powershell
git switch develop
git pull
git switch -c ch05-notes
```

詳しくは [Git の使い方のルール](../rules/git-workflow.md#ch5-からのルール) にまとめてあります。

## 6. Spring Boot のプロジェクトを眺める（残りの時間）

明日から読む `app` フォルダを、IntelliJ で開いて眺めておきます。

```
app
├── pom.xml                         使うライブラリの一覧（明日読む）
├── mvnw, mvnw.cmd                  Maven を動かすためのスクリプト
├── application-local.yml           DB のパスワード（Ch4 で自分で作った。Git に入れない）
└── src
    ├── main
    │   ├── java/com/example/shinsei
    │   │   ├── ShinseiApplication.java   アプリの入り口（main メソッド）
    │   │   ├── controller                 HTTP の受け口
    │   │   ├── service                    業務のルール
    │   │   ├── repository                 DB とのやり取り
    │   │   ├── entity                     テーブルと対応するクラス
    │   │   ├── dto                        API で受け取る形・返す形
    │   │   ├── exception                  エラーの種類と、エラーの返し方
    │   │   └── config                     設定
    │   └── resources
    │       ├── application.yml            アプリの設定
    │       ├── schema.sql, data.sql       テーブルと初期データ（Ch3 と同じもの）
    │       └── static                     画面（HTML・CSS・JavaScript。読まなくてよい）
    └── test/java/com/example/shinsei      テスト
```

### 演習 6-1（10分）

1. `controller` フォルダに、ファイルはいくつありますか？ そのファイルの名前から、何の API を受け持っていると思いますか？
2. Ch4 で、部署の API が 404 になったのはなぜか、`controller` フォルダを見て説明してください

---

次へ：[02 プロジェクトの構成と3つの層](02-project-and-layers.md)
