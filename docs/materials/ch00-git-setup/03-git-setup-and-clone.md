# 03 Git の設定と clone（15分）

## 3-1. Git の初期設定（3分）

Git に「記録を残す人の名前とメールアドレス」を教えます。
ターミナル（PowerShell）で、次の4行を **自分の情報に書き換えてから** 貼り付けて Enter を押してください。

```powershell
git config --global user.name "Taro Yamada"
git config --global user.email "12345678+taro-yamada-dev@users.noreply.github.com"
git config --global core.autocrlf true
git config --global init.defaultBranch main
```

| 行 | 書き換える内容 | 意味 |
|---|---|---|
| 1行目 | 自分の名前（ローマ字） | 記録に残る名前 |
| 2行目 | [00 事前準備の 0-3](00-before-the-day.md#0-3-メールアドレスを非公開にする2分) でメモした **noreply アドレス** | 記録に残るメールアドレス。**ふだんのメールアドレスは使わない**（公開されてしまうため） |
| 3行目 | 書き換えない | Windows と他の OS の改行の違いを、Git が自動で調整する設定 |
| 4行目 | 書き換えない | 最初のブランチの名前を `main` にする設定 |

設定できたか確認します。

```powershell
git config --global --list
```

✅ 成功したら：`user.name=...`、`user.email=...@users.noreply.github.com`、`core.autocrlf=true`、`init.defaultBranch=main` が表示されます。

## 3-2. 作業フォルダを作る（1分）

学習用のファイルは `C:\dev` にまとめます。

```powershell
mkdir C:\dev
cd C:\dev
```

> 「ドキュメント」や「デスクトップ」は使わないでください。OneDrive の同期対象になっていることが多く、同期とぶつかってエラーの原因になります。また、パスに日本語や空白が入るとトラブルが起きやすくなります。

## 3-3. リポジトリを clone する（5分）

1. ブラウザで、事前準備で作った `java-bootcamp-＜自分の氏名＞` リポジトリの画面を開く
   - 画面左上のブランチの表示が **`develop`** になっていることを確かめる。`main` になっていたら、「Settings」→「General」の「Default branch」の横にある ⇄ ボタンを押し、`develop` を選んで「Update」を押す（clone したときに、最初から develop が取り出されるようにするため）
2. 緑色の **「Code」** ボタン → **「HTTPS」** タブ → URL の右のコピーボタンを押す
3. ターミナルで、`git clone ` の後ろにコピーした URL を貼り付け、**その後ろに半角スペースと `java-bootcamp-learner` を付けて** Enter

```powershell
git clone https://github.com/＜自分のユーザー名＞/java-bootcamp-＜自分の氏名＞.git java-bootcamp-learner
```

> 最後の `java-bootcamp-learner` は、PC の中に作られるフォルダの名前です。**リポジトリの名前（氏名入り）とは別に、全員この名前にそろえます。** 以降の教材の `C:\dev\java-bootcamp-learner` は、このフォルダを指します。

4. 初めての場合は、GitHub へのログインを求めるウィンドウが開きます
   - **「Sign in with your browser」** を選ぶ
   - ブラウザで GitHub の画面が開くので、「Authorize」など許可するボタンを押す
   - 「Authentication Succeeded」と表示されたら、ブラウザを閉じてターミナルに戻る

✅ 成功したら：`Cloning into 'java-bootcamp-learner'...` に続いて `done.` と表示されます。

## 3-4. ブランチを作って切り替える（3分）

clone したフォルダに移動し、今いるブランチが develop であることを確かめてから、Ch1 の練習用のブランチ（下書き）を作ります。

```powershell
cd C:\dev\java-bootcamp-learner
git branch
```

✅ `* develop` と表示されることを確かめます（`* main` と表示された場合は、`git switch develop` を実行してから次へ進みます）。

```powershell
git switch -c ch01-java-basics
git branch
```

✅ 成功したら：次のように表示され、`*` 印が `ch01-java-basics` に付いています。

```
* ch01-java-basics
  develop
```

これで、明日からのコードはすべてこの下書き（`ch01-java-basics`）に記録されます。

## 3-5. フォルダの中身を確認する（1分）

```powershell
dir
```

✅ 成功したら：`practice`、`tools`、`README.md` などが表示されます。

---

次へ：[04 MySQL の設定](04-mysql.md)
