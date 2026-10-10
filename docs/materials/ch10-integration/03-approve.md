# 03 承認・却下する（12/21〜12/22）

## このテーマの目標

- 権限と状態のルールを、Service の中で、読みやすく実装できる
- 仕様書の例の表を、そのままテストにできる
- Ch6 で作らなかったルール（R-18）を、後から足せる

Issue：[#3 承認・却下（F13）](issues/03-approve.md)、[#4 申請種別の削除のルール（R-18）](issues/04-request-type-rule.md)、[#5 申請の Service のテスト（F14）](issues/05-service-test.md)

---

## 1. 承認・却下の流れ（Issue #3）

承認の処理は、次の順に進みます。

```
① 申請を探す。なければ 404
② この人が、この申請を承認できるか（R-20・R-21）。できなければ 403
③ 申請の状態が APPLIED か（R-41）。違えば 409
④ （却下のときだけ）理由があるか（R-43）。なければ 400
⑤ 申請の状態を変え、承認者・承認日時・コメントを入れる（R-42）
⑥ 返す
```

②と③の順番は、仕様書の 5 の注にあるとおり、**権限が先** です。

### 権限の判定は1つのメソッドに

R-20・R-21 の判定は、承認と却下の両方で使い、承認待ち一覧（#6）でも同じ考え方を使います。**1つのメソッドにまとめます**。

```java
// この人が、この申請を承認・却下できるか（R-20・R-21）
public boolean canDecide(LoginUser approver, ApprovalRequest request) {
    // ① 本人の申請なら false
    // ② ADMIN なら true
    // ③ MANAGER で、申請者と同じ部署なら true
    // ④ それ以外は false
}
```

- `LoginUser` には、ID・ロール・部署の ID が入っています（Ch7 の 01）。毎回 DB を見に行かなくても判定できます
- ID（`Long`）の比較は、`==` ではなく `equals` を使います。Ch9 の障害 10 で見たように、`==` は「同じオブジェクトか」を比べるので、値が同じでも `false` になることがあります

> `public` にしておくと、テスト（#5）で、仕様書の例の表をそのまま確かめられます。

### Entity に、状態を変えるメソッドを作る

01 で決めたとおり、状態を変える操作は Entity のメソッドにします。

```java
public void approve(Employee approver, String comment, LocalDateTime decidedAt) { … }
public void reject(Employee approver, String comment, LocalDateTime decidedAt) { … }
```

Service の `@Transactional` のメソッドの中で呼べば、Ch6 の 03 の「変更の自動検出」で、UPDATE が実行されます。

### 確かめる

| # | ログイン | 操作 | 結果 |
|---|---|---|---|
| 1 | 鈴木 | 自分の申請を `approve` | `403`・`この申請を承認する権限がありません`（本人） |
| 2 | 田中（営業部の一般社員） | 鈴木の申請を `approve` | `403` |
| 3 | 佐藤（開発部の上長） | 鈴木の申請を `reject`：`{"comment":""}` | `400`・comment に `却下の理由を入力してください` |
| 4 | 佐藤 | 鈴木の申請を `approve`：`{"comment":"OK"}` | `200`・`status` が `APPROVED`、`approverName` が佐藤 花子 |
| 5 | 佐藤 | 4 をもう一度 | `409`・`この申請はすでに処理されています` |
| 6 | 山田（ADMIN） | 佐藤の申請を `approve` | `200` |
| 7 | 佐藤 | 画面の「承認待ち」…（#6 で作る。まだ 404 でよい） | — |
| 8 | 鈴木 | 画面の申請の詳細 | 状態が「承認済み」、承認者が出る |
| 9 | — | `.\mvnw.cmd test` | `BUILD SUCCESS` |

> 承認・却下は、画面では申請の詳細（`approval-request-detail.html`）のボタンから行います。ボタンは、承認できる人にだけ出ます（画面が `/api/me` の情報で判断している。最終的な判断はサーバー）。

## 2. 申請種別の削除のルール（Issue #4）

Ch6 の 04 で、「申請の Repository ができるまで作れない」として残した R-18 を足します。

- `ApprovalRequestRepository` に、「その申請種別を使っている申請があるか」を調べるメソッドを足す（Ch6 の 03 の `existsByDepartmentId` と同じ形）
- `RequestTypeService.delete` で確かめ、使われていれば `ConflictException`
- `RequestTypeService` のコンストラクタが受け取るものが増えるので、**`RequestTypeServiceTest` にも `@Mock` を足す必要があります**（足さないと、`delete` のテストで NullPointerException になる）。R-18 のテストも1つ足します

確かめ方：`DELETE /api/request-types/1`（経費精算）→ `409`・`この申請種別を使った申請があるため削除できません`。Ch6 の演習 4-1 で 500 だったものが、理由の分かる 409 になります。

## 3. 申請の Service のテスト（Issue #5）

`ApprovalRequestServiceTest` を作ります。Ch8 で学んだことを、全部使います。

### canDecide を、仕様書の例の表で確かめる

仕様書の 6 の「承認できる？」の表の6行を、テストにします。同じ形のテストが6つ並ぶので、`@ParameterizedTest` が向いています（Ch8 の 04）。

```java
@ParameterizedTest(name = "{0}")
@CsvSource({
        "上長・同じ部署の部下の申請は承認できる,   2, MANAGER, 2,  3, 2, true",
        "上長・違う部署の申請は承認できない,       2, MANAGER, 2,  5, 3, false",
        // … 仕様書の残りの例 …
})
void canDecide(String description, long approverId, Role approverRole, long approverDepartmentId,
        long applicantId, long applicantDepartmentId, boolean expected) {
    // 準備：承認する人（LoginUser）と、申請（申請者と部署を持つ）を作る
    // 実行と確認：assertThat(service.canDecide(承認する人, 申請)).isEqualTo(expected);
}
```

`@CsvSource` は、1行が1回分のテストです。`,` で区切った値が、順に引数に入ります。`name = "{0}"` で、1つ目の値（説明）が結果の画面に出ます。

### 状態の遷移を確かめる

| 確かめること | 準備 | 確認 |
|---|---|---|
| 申請中の申請を承認すると、APPROVED になり、承認者・日時・コメントが入る | 申請中の申請、承認できる人 | 状態・承認者・日時 |
| 承認済みの申請は、承認できない（R-41） | 状態が APPROVED の申請 | `ConflictException`。状態が変わっていない |
| 権限のない人は承認できない（R-22） | 違う部署の上長 | `AccessDeniedException` |
| 却下の理由が空なら、却下できない（R-43） | | `InputValidationException` |
| 申請の金額のルール（R-33） | 金額が必要な種別、金額なし | `InputValidationException`、`save` が呼ばれない |

**日時を確かめるには**：Service が `Clock` を使っていれば、テストでは固定の日時の `Clock` を渡せます。

```java
Clock fixed = Clock.fixed(Instant.parse("2026-12-21T01:00:00Z"), ZoneId.of("Asia/Tokyo"));   // 日本時間 10:00
```

`@InjectMocks` を使わずに、テストの中で `new ApprovalRequestService(…Mock…, fixed)` と、自分で作ると渡せます。

> テストの数より、**仕様書のルール（R-20〜R-23・R-33・R-34・R-41〜R-43）の1つ1つに、テストがあるか** を大事にします。PR の説明欄に、ルールとテストの対応の表を書いてください。

---

次へ：[04 推奨・発展の機能](04-more-features.md)
