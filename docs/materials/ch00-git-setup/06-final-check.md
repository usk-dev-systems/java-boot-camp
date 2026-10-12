# 06 最終確認（5分）

ここまでの設定がすべて正しくできているかを、確認スクリプトで一度に確かめます。
このスクリプトは **確認するだけ** で、PC の設定は何も変更しません。

## 6-1. 確認スクリプトを実行する

1. ターミナル（PowerShell）を開く（管理者でなくてよい）
2. 次の2行を貼り付けて Enter

```powershell
cd C:\dev\java-bootcamp-learner
powershell -ExecutionPolicy Bypass -File .\tools\check-env.ps1
```

> `-ExecutionPolicy Bypass` は「このスクリプトを今回だけ実行してよい」という指定です。Windows は初期状態でスクリプトの実行を止めているため、この形で実行します。PC の設定は変わりません。

## 6-2. 結果を確認する

✅ 成功したら：次のような一覧が表示され、すべての「結果」が **OK** になっています。

```
項目                     結果 内容
----                     ---- ----
Git                      OK   git version 2.xx.x.windows.x
Git の名前               OK   Taro Yamada
Git のメールアドレス     OK   12345678+taro-yamada-dev@users.noreply.github.com
...
すべての項目が OK です。Ch0 は完了です。
```

| 結果 | 意味 | すること |
|---|---|---|
| OK | 問題なし | なし |
| 注意 | 動くが、推奨の設定と違う | 「内容」の説明を読み、直せるなら直す。分からなければそのままでよい |
| NG | このままでは学習に支障がある | 「内容」に書かれた手順に戻る。[errors.md](errors.md) も参照 |

NG を直したら、もう一度 6-1 を実行して確かめてください。

## 6-3. 講師に報告する

結果の一覧を **テキストでコピー** し、「Ch0 完了」と一緒に講師に送ってください。
（画面の文字を範囲選択して `Ctrl + C` でコピーできます）

---

最後に [checklist.md](checklist.md) を確認して、Ch0 は完了です。
