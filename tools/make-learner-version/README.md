# make-learner-version：学習者版のアプリを作る

完成版（`app-complete/`）から、学習者に配付する版を作ります。考え方と段階は [仕様書 06 §8](../../docs/app-spec/06-architecture.md#8-学習者版の作り方段階) を参照。

```bash
python3 tools/make-learner-version/make.py
```

| 出力 | 中身 | 配付のしかた |
|---|---|---|
| `dist/learner-app/S5/` | Ch5 の開始時点のアプリ一式（社員の機能だけ完成。部署の Entity と Repository あり） | **Ch4** の配付 PR で、学習者のリポジトリの `app/` として追加する（Ch4 で外から観察し、Ch5 から中身を読む） |
| `dist/learner-app/S7-delta/` | Ch7 で追加する分（pom.xml と認証の部品3つ） | Ch7 の配付 PR で、学習者の `app/` に上書き・追加する |
| `dist/learner-app/CH8/` | Ch8 を終えた時点の標準の版（S5 に Ch5〜Ch8 の模範解答と S7-delta を重ねたもの。テスト 38件） | そのままは配付しない。Ch9 の不具合のブランチの土台（`deliver.py bugs` が使う） |

`dist/` は Git に記録しません（いつでも作り直せるため）。

## 作り方

1. 完成版をコピーする（`target/`、講師用の README、`application-local.yml` は除く）
2. `make.py` の `S5_REMOVE` にあるファイルを取り除く（学習者がまだ作っていない機能）
3. `overrides/S5/` のファイルで差し替える（一部だけ学習者が作る機能。例：社員の一覧から名前検索とページングを抜いた版）
4. テーブルと初期データは、Ch3 と同じ `learner-template/practice/sql/` のものを使う（内線番号のカラムは Ch6 の F07 で学習者が足す）
5. 学習者向けの README（`learner-files/README.md`）を入れる

TODO のコメントは残しません。作る対象のファイルは丸ごと無い状態で配付します。

## 完成版を直したとき

- 取り除く対象のファイルが見つからないと、`make.py` はエラーで止まります（完成版の構成が変わったことに気づけるように）
- `overrides/S5/` のファイルは完成版のコピーを元に作っているので、**完成版の社員まわりを直したら、こちらも同じように直す**
- 作り直したら、S5 と「S5 ＋ S7-delta」の両方で `mvn test` が通ることを確かめる（2026-10-10：どちらも13件成功）

## 確かめた動き（2026-10-09）

| 段階 | 動き |
|---|---|
| S5 | 社員の API は動く（一覧は配列で27人）。`/api/me`・部署・申請種別・申請は 404（画面は「まだ実装されていません」）。社員番号・メールの形式チェックはない |
| S5 ＋ S7-delta | 画面は Spring Security の標準のログイン画面に移り、API は 401。SecurityConfig を学習者がまだ書いていないため。**これが Ch7 の出発点**（自分で SecurityConfig を書いて、開ける URL を決めていく） |
