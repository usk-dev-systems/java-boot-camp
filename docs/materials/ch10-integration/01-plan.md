# 01 仕様を読み、計画を立てる（12/17）

## このテーマの目標

- 仕様書を読んで、作るものを洗い出せる
- Issue を作業に分け、見積もれる
- 申請の Entity と Repository を作れる

---

## 1. 仕様書を読む（90分）

[spec.md](spec.md) を、最初から最後まで読みます。読みながら、次をメモします（`notes/ch10/plan.md`）。

1. **分からない言葉・決まり** を書き出す。仕様書の中で答えが見つからなければ、講師に質問する
2. **画面を触る**：申請の画面（「自分の申請」「新規申請」「承認待ち」「経費集計」）を開いて、どの API を呼んでいるかを開発者ツールで見る（Ch4 の ch04-03 の表を見返す）
3. **データを見る**：Workbench で `approval_requests` と `approval_histories` を SELECT し、初期データがどうなっているかを見る（Ch3 で書いた SQL が使える）

> 仕様書を読む時間を惜しまないでください。現場でも、「仕様を読み違えて作り直す」のが、一番時間を失う原因です。

## 2. Issue を確かめる（30分）

講師が、Issue を GitHub に登録しています（内容は [issues/](issues/README.md) と同じ）。

| Issue | 内容 | 種類 |
|---|---|---|
| #1 | 申請の Entity と Repository | 必須 |
| #2 | 申請の登録・自分の申請の一覧・詳細（F12） | 必須 |
| #3 | 承認・却下（F13） | 必須 |
| #4 | 申請種別の削除のルール（R-18） | 必須 |
| #5 | 申請の Service のテスト（F14） | 必須 |
| #6 | 承認待ち一覧（F15） | 推奨 |
| #7 | 取り下げ（F16） | 推奨 |
| #8 | 申請の Controller のテスト（F17） | 推奨 |
| #9 | 承認履歴（F18） | 発展 |
| #10 | 部署別の経費集計（F19） | 発展 |
| #11 | リリースと最終レビュー | 必須 |

> GitHub の Issue の番号は、これまでの Issue と PR の続きの番号になります（#1 ではなく #40 など）。上の表の「#1」は、この教材の中での番号です。ブランチ名と `Closes` には、GitHub の番号を使います。

## 3. 見積もる（30分）

Issue ごとに、**何時間かかりそうか** を見積もり、`notes/ch10/plan.md` に表で書きます。

```markdown
| Issue | 作るもの（ファイル） | 見積もり | 実績 | 差の理由 |
|---|---|---|---|---|
| #1 申請の Entity と Repository | RequestStatus、ApprovalRequest、ApprovalRequestRepository | 2h | | |
| #2 申請の登録・一覧・詳細 | | | | |
…
```

- 見積もりの手がかり：Ch6 で部署の CRUD にかかった時間
- **実績は、Issue が終わるたびに書きます**。最後に見積もりと比べて、自分の見積もりの癖を知ることが目的です。外れてかまいません

> 現場では、「いつ終わりますか」と必ず聞かれます。見積もりの精度は、経験で上がります。今は「見積もって、実績と比べる」習慣を付けます。

## 4. 申請の Entity と Repository を作る（Issue #1・残りの時間）

[issues/01-entity.md](issues/01-entity.md) の内容です。

### 作るもの

| ファイル | 中身 |
|---|---|
| `entity/RequestStatus.java` | 状態の enum。`APPLIED`・`APPROVED`・`REJECTED`・`WITHDRAWN`。画面に出す表示名（申請中など）も持たせる |
| `entity/ApprovalRequest.java` | `approval_requests` テーブルの Entity |
| `repository/ApprovalRequestRepository.java` | 申請の Repository |

### 手がかり

- Entity の作りは `Employee` が一番近い（`@ManyToOne`・`@Enumerated(EnumType.STRING)`・`protected` の引数なしのコンストラクタ）
- 申請者（`applicant`）・承認者（`approver`）は、どちらも `Employee` への `@ManyToOne`。`@JoinColumn(name = "…")` で、どの列でつながっているかを書き分ける
- 状態を変える操作（承認する・却下する・取り下げる）は、setter ではなく、**操作の名前のメソッド** にする（Ch6 の 03 の `update` と同じ考え方）。今日は、申請するときのコンストラクタまででよい
- enum に表示名を持たせる書き方は、Ch2 の enum の教材を見返す

### 確かめ方

- アプリが起動する（Entity とテーブルが合っていなければ、Ch9 の障害 05 と同じエラーになる）
- 今日の時点では API がないので、画面は「まだ実装されていません」のまま
- `.\mvnw.cmd test` がすべて成功する

---

次へ：[02 申請する](02-apply.md)
