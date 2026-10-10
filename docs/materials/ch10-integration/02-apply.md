# 02 申請する（12/18）

## このテーマの目標

- アノテーションで書けるルールと、Service で書くルールを分けて実装できる
- ログイン中の社員を使った処理（申請者・自分の申請）を書ける
- 見る権限（R-50）を Service で確かめられる

Issue：[#2 申請の登録・自分の申請の一覧・詳細（F12）](issues/02-apply.md)

---

## 1. 作るものを決める（30分）

Ch6 の 01 と同じように、作るものの表を作ってから始めます。今回は、表も自分で作ります。

手がかり：

- API は3つ（`POST /api/approval-requests`・`GET /api/approval-requests/mine`・`GET /api/approval-requests/{id}`）
- 受け取る形（`ApprovalRequestForm`）と、返す形（`ApprovalRequestResponse`）は、仕様書の 3
- 一覧はページングする（Ch6 の 05 の `PageResponse`）

## 2. アノテーションのルールと、Service のルール

仕様書の 4 の表には、「どこで」の列があります。

| どこで | ルールの例 | 理由 |
|---|---|---|
| Form（アノテーション） | 件名は必須、100文字以内 | 申請種別に関係なく、いつも同じ |
| Service | 金額が必要かどうか | **申請種別によって変わる**。DB から種別を取り出さないと決められない |

Service のルールに違反したら、`InputValidationException` を投げます。`exception` フォルダにあるので、使い方を読んでください。

```java
throw new InputValidationException("amount", "金額を入力してください");   // 項目名とメッセージ
```

`GlobalExceptionHandler` が、これを `fieldErrors` に1件入れた 400 にします。画面は、`field` の名前の入力欄の下にメッセージを出します。

> Service のルールを確かめるメソッドは、長くなりがちです。「金額を確かめるメソッド」「期間を確かめるメソッド」のように、`private` のメソッドに分けると読みやすくなります。

## 3. ログイン中の社員を使う

申請者は「ログイン中の社員」です（R-40）。Controller の引数で、`@AuthenticationPrincipal LoginUser loginUser` を受け取り、Service に渡します（Ch7 の 02 の `/api/me`）。

```java
@PostMapping
@ResponseStatus(HttpStatus.CREATED)
public ApprovalRequestResponse apply(@Valid @RequestBody ApprovalRequestForm form,
        @AuthenticationPrincipal LoginUser loginUser) {
    ...
}
```

- Entity の `applicant` には `Employee` を入れるので、`loginUser.getId()` で社員を取り出してから使います
- 「自分の申請の一覧」は、申請者の ID で絞り込みます。状態（`status`）での絞り込みは任意なので、`status` がないときと、あるときで、検索の仕方が変わります（Ch5 の ch05-06 の発展と同じ問題。メソッド名を分けるか、`@Query` で `(:status IS NULL OR r.status = :status)` と書く方法があります）

### 「現在の日時」

申請日時（R-40）は、`LocalDateTime.now()` ではなく、`AppConfig` にある `Clock` から取ると、テストで日時を固定できます。

```java
LocalDateTime.now(clock).truncatedTo(ChronoUnit.SECONDS)   // 秒まで（仕様書の「日時は秒まで」）
```

`Clock` は、ほかの部品と同じく、Service のコンストラクタで受け取ります（DI）。

## 4. 見る権限（R-50）

申請の詳細は、誰でも見られるわけではありません。**URL は同じでも、誰がどの申請を見るかで、許すかどうかが変わる** ので、SecurityConfig ではなく Service で確かめ、だめなら `AccessDeniedException` を投げます（Ch7 の 03 の 4。そのときに `GlobalExceptionHandler` に足した 403 の扱いが、ここで初めて使われます）。

```java
throw new AccessDeniedException("この申請を表示する権限がありません");
```

## 5. 確かめる

| # | ログイン | 操作 | 結果 |
|---|---|---|---|
| 1 | 鈴木 | 画面の「新規申請」で、経費精算・金額 3200 を申請 | 「自分の申請」に出る（申請中） |
| 2 | 鈴木 | `POST`：`{"requestTypeId":1,"title":"x"}`（金額なし） | `400`・amount に `金額を入力してください` |
| 3 | 鈴木 | `POST`：`{"requestTypeId":2,"title":"休暇","amount":100}` | `400`・amount に `この申請種別では金額は入力できません` |
| 4 | 鈴木 | `POST`：休暇、`startDate` 2026-12-10・`endDate` 2026-12-09 | `400`・endDate に `終了日は開始日以降の日付にしてください` |
| 5 | 鈴木 | `POST`：`{"requestTypeId":99,"title":"x"}` | `404`・`申請種別（ID: 99）が見つかりません` |
| 6 | 鈴木 | `GET /api/approval-requests/mine` | 自分の申請だけが、申請日時の新しい順に |
| 7 | 鈴木 | `GET /api/approval-requests/mine?status=APPLIED` | 申請中のものだけ |
| 8 | 鈴木 | 1 で作った申請の詳細 | `200` |
| 9 | 佐藤（MANAGER・開発部） | 同じ申請の詳細 | `200`（同じ部署の上長） |
| 10 | 田中（営業部の一般社員） | 同じ申請の詳細 | `403`・`この申請を表示する権限がありません` |
| 11 | — | `.\mvnw.cmd test` | `BUILD SUCCESS` |

田中さんのメールアドレスは `tanaka@example.com` です（パスワードはほかの人と同じ）。

---

次へ：[03 承認・却下する](03-approve.md)
