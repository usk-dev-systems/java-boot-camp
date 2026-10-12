# 01 インストール（30〜40分・ほとんど待ち時間）

必要なソフト6つを、winget でまとめてインストールします。
1つずつ公式サイトからダウンロードするより速く、選択肢を間違える心配もありません。

**インストールが動いている間に、[02 Git の基本](02-git-basics.md) を読んでおいてください。**

## インストールするもの

| ソフト | 何に使うか |
|---|---|
| Git | ファイルの変更履歴を記録し、GitHub とやり取りする |
| Eclipse Temurin（JDK 21） | Java のプログラムを動かす |
| IntelliJ IDEA | Java のコードを書く |
| Microsoft Visual C++ 再頒布可能パッケージ | MySQL を動かすために必要な部品 |
| MySQL Server 8.4 | データベース |
| MySQL Workbench | データベースの中身を見る・操作する |

## 1-1. ターミナルを「管理者として」開く

1. スタートボタンを **右クリック**
2. **「ターミナル（管理者）」** を選ぶ
3. 「このアプリがデバイスに変更を加えることを許可しますか？」と聞かれたら「はい」

✅ 成功したら：ウィンドウの上部に「管理者」と表示されたターミナルが開き、行の先頭が `PS C:\WINDOWS\system32>` のように **`PS` で始まっています**（PowerShell）。`PS` がなければコマンドプロンプトなので、タブの右の「∨」から「Windows PowerShell」を選んで開き直してください（[00 の見分け方](00-before-the-day.md#0-1-pc-の状態を確認する3分)）。

> 管理者として開くのは、ソフトを PC 全体にインストールするためです。この Chapter 以外では、管理者として開く必要はありません。

## 1-2. まとめてインストールする

次の6行を **まとめてコピーし**、ターミナル（PowerShell）に貼り付けて Enter を押してください。
6つのソフトが上から順番にインストールされます。

```powershell
winget install --id Git.Git -e --accept-package-agreements --accept-source-agreements
winget install --id EclipseAdoptium.Temurin.21.JDK -e --accept-package-agreements --accept-source-agreements
winget install --id JetBrains.IntelliJIDEA -e --accept-package-agreements --accept-source-agreements
winget install --id Microsoft.VCRedist.2015+.x64 -e --accept-package-agreements --accept-source-agreements
winget install --id Oracle.MySQL -e --version 8.4.9 --accept-package-agreements --accept-source-agreements
winget install --id Oracle.MySQLWorkbench -e --accept-package-agreements --accept-source-agreements
```

- 途中で何度か進行状況のバーが表示されます。**ウィンドウは閉じずに** 待ってください
- 別のウィンドウが開いて確認を求められたら、「はい」や「次へ」で進めてください
- 待っている間に [02 Git の基本](02-git-basics.md) を読みましょう

✅ 成功したら：6つそれぞれについて「インストールが完了しました」（英語の場合は `Successfully installed`）と表示されます。
「既にインストールされています」（`Found an existing package already installed`）と表示されたものは、すでに入っているので問題ありません。

❌ 失敗したものがあったら：[errors.md の「インストール」](errors.md#インストール) を見てください。失敗したものだけ、その1行をもう一度実行すればやり直せます。

## 1-3. ターミナルを開き直して確認する

インストールしたソフトをターミナルが認識するには、**ターミナルの開き直し** が必要です。

1. 今のターミナルを閉じる
2. スタートボタンを右クリック →「ターミナル」（今度は管理者でなくてよい）。行の先頭が `PS` で始まる PowerShell であることを確かめる
3. 次の2行を貼り付けて Enter

```powershell
git --version
java -version
```

✅ 成功したら：次のように表示されます（数字の細かい部分は違っていてかまいません）。

```
git version 2.xx.x.windows.x
openjdk version "21.0.x" ...
```

`java -version` の結果が `"21.` で始まっていることを必ず確かめてください。

❌ 「認識されません」と表示されたら：PC を再起動してから、もう一度 1-3 を試してください。

MySQL と IntelliJ の確認は、それぞれ [04](04-mysql.md) と [05](05-intellij.md) で行います。

---

次へ：[02 Git の基本](02-git-basics.md)（まだ読んでいなければ）→ [03 Git の設定と clone](03-git-setup-and-clone.md)
