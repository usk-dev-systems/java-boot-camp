# 04 MySQL の設定（20分）

01 でインストールした MySQL を使える状態にし、MySQL Workbench から接続できることを確かめます。
SQL の書き方は Ch3 で学ぶので、ここでは **接続できること** だけを確認します。

## 4-1. MySQL Configurator で初期設定する（10分）

1. スタートメニューで **「MySQL Configurator」** を検索して起動する
2. 次の表のとおりに進める。**表にない画面は、何も変えずに「Next」** で進めてかまいません

| 画面 | 設定する内容 |
|---|---|
| Welcome | 「Next」 |
| Data Directory | 変更しない |
| Type and Networking | Config Type：**Development Computer** ／ Port：**3306** ／ 「Open Windows Firewall port for network access」は **チェックを外す**（自分の PC からしか使わないため） |
| Accounts and Roles | MySQL の管理者（root）の **パスワード** を2回入力する。ユーザーの追加はしない |
| Windows Service | 「Configure MySQL Server as a Windows Service」に **チェック** ／ Windows Service Name：**MySQL84**（初期値のまま） ／ 「Start the MySQL Server at System Startup」に **チェック** |
| Server File Permissions | 変更しない |
| Sample Databases | 何も選ばない |
| Apply Configuration | 「Execute」を押し、すべての項目に緑のチェックが付くまで待つ |
| Configuration Complete | 「Finish」 |

> **root のパスワードの扱い**
> - パスワード管理ツールなどに保存してください
> - リポジトリのファイル、チャット、質問文には **絶対に書かない** でください。エラーについて質問するときも、パスワードは伏せて送ります

✅ 成功したら：最後の画面まで進み、エラーなく完了します。

## 4-2. MySQL Workbench で接続する（5分）

1. スタートメニューで **「MySQL Workbench」** を起動する
2. 「MySQL Connections」の下に **「Local instance MySQL84」** のような四角いボタンがあればクリックする
   - 見当たらない場合は「MySQL Connections」の右の **「＋」** を押し、次のとおり入力して「OK」 → 作成されたボタンをクリック

| 項目 | 入力する内容 |
|---|---|
| Connection Name | `local` |
| Hostname | `127.0.0.1` |
| Port | `3306` |
| Username | `root` |

3. パスワードを聞かれたら、4-1 で決めた root のパスワードを入力する（「Save password in vault」にチェックを入れると、次回から入力を省けます）
4. 画面中央の入力欄（Query 1）に、次の1行を貼り付ける

```sql
SELECT VERSION(), @@character_set_server;
```

5. 雷のマーク（⚡）のボタンを押して実行する

✅ 成功したら：画面下の結果欄に次のように表示されます。

| VERSION() | @@character_set_server |
|---|---|
| 8.4.9 | utf8mb4 |

`utf8mb4` は日本語を正しく保存するための文字コードです。違う値が表示された場合は講師に連絡してください。

## 4-3. ターミナルから MySQL を使えるようにする（5分）

Ch3 ではターミナルから MySQL を操作することもあります。そのための設定を今のうちに済ませます。

1. ターミナル（PowerShell）に次の3行をまとめて貼り付けて Enter（MySQL のコマンドの場所を、自分のアカウントの設定に追加します）

```powershell
$mysqlBin = 'C:\Program Files\MySQL\MySQL Server 8.4\bin'
$userPath = [Environment]::GetEnvironmentVariable('Path', 'User')
[Environment]::SetEnvironmentVariable('Path', "$userPath;$mysqlBin", 'User')
```

2. **ターミナルを閉じて、開き直す**
3. 次のコマンドで確認する

```powershell
mysql --version
```

✅ 成功したら：`mysql  Ver 8.4.9 for Win64 ...` と表示されます。

---

次へ：[05 IntelliJ の設定](05-intellij.md)
