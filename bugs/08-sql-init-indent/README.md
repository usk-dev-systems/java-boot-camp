# 障害 08：起動し直しても、データが初期状態に戻らない（講師用）

学習者には見せない資料です。学習者向けの報告は [incidents.md](../../docs/materials/ch09-debugging/incidents.md) にあります。

| 項目 | 内容 |
|---|---|
| 区分 | 必須 |
| 仕様書の候補 | B08 |
| 差分 | [bug.patch](bug.patch)（Ch8 を終えた時点の標準の版 `dist/learner-app/CH8` に当てる） |

## 症状（2026-10-10 に再現して確かめた結果）

社員を登録 → 起動し直す → 登録した社員が残っている。エラーは出ない

## テスト（`mvn test`）

すべて成功

## 想定する調べ方

「初期状態に戻す」仕組み（`spring.sql.init.mode: always`）を思い出す → application.yml を読む → インデントのずれに気づく（または develop の application.yml と比べる）

## 原因

application.yml の `mode: always` のインデントが1段浅く、`spring.sql.init.mode` ではなく `spring.sql.mode`（存在しない設定）になっている。`spring.sql.init.mode` は初期値（`embedded`：組み込みの DB のときだけ実行）になり、MySQL では schema.sql・data.sql が実行されない

## 模範の修正

`mode: always` を `init:` の下に、1段深く戻す

## よくある誤った直し方

アプリの起動のたびに、手で schema.sql を実行する手順にする

## 再発を防ぐには（報告の例）

設定を変えたら、その設定が効いていることを確かめる。YAML はインデントで意味が変わる
