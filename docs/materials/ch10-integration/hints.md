# Ch10 Issue ごとのヒント

詰まったところだけ、1段ずつ開いてください。ヒント3は、ほぼ答えの形です。

## #1 申請の Entity と Repository

<details><summary>ヒント1：Entity のフィールド</summary>

テーブルの列を、上から順に、Java のフィールドにします。`applicant_id`・`request_type_id`・`approver_id` は、ID（`Long`）ではなく、Entity（`Employee`・`RequestType`・`Employee`）を持たせます。`created_at`・`updated_at` は要りません（Ch5 の 03）。

</details>

<details><summary>ヒント2：同じ Employee への @ManyToOne が2つ</summary>

```java
@ManyToOne(fetch = FetchType.LAZY)
@JoinColumn(name = "applicant_id")
private Employee applicant;

@ManyToOne(fetch = FetchType.LAZY)
@JoinColumn(name = "approver_id")
private Employee approver;
```

`@JoinColumn` の `name` で、どの列でつながっているかを書き分けます。

</details>

<details><summary>ヒント3：申請するときのコンストラクタ</summary>

申請するときに決まるのは、申請者・申請種別・件名・内容・金額・開始日・終了日・申請日時です。状態は、コンストラクタの中で `RequestStatus.APPLIED` にします（R-40）。承認者・承認日時・コメントは、まだ決まらないので受け取りません。

</details>

## #2 申請の登録・自分の申請の一覧・詳細

<details><summary>ヒント1：作るもの</summary>

`ApprovalRequestForm`・`ApprovalRequestResponse`・`ApprovalRequestService`・`ApprovalRequestController`。`ApprovalRequestRepository` には、一覧のためのメソッドを足します。

</details>

<details><summary>ヒント2：金額のルール（R-33）の形</summary>

```java
private void validateAmount(RequestType requestType, Integer amount) {
    if (requestType.isRequiresAmount()) {
        if (amount == null) {
            throw new InputValidationException("amount", "金額を入力してください");
        }
        // 範囲の確認
    } else if (amount != null) {
        throw new InputValidationException("amount", "この申請種別では金額は入力できません");
    }
}
```

期間（R-34）も同じ形で書けます。

</details>

<details><summary>ヒント3：自分の申請の一覧の Repository</summary>

状態で絞り込むときと、絞り込まないときを、1つの `@Query` で書けます。

```java
@EntityGraph(attributePaths = {"applicant", "applicant.department", "requestType", "approver"})
@Query("""
        SELECT r FROM ApprovalRequest r
        WHERE r.applicant.id = :applicantId
          AND (:status IS NULL OR r.status = :status)
        ORDER BY r.appliedAt DESC
        """)
Page<ApprovalRequest> findMine(@Param("applicantId") Long applicantId, @Param("status") RequestStatus status,
        Pageable pageable);
```

- `(:status IS NULL OR r.status = :status)`：`status` が `null` なら、この条件は全部 true になる
- `@EntityGraph` は `@Query` と一緒に使えます。申請者・部署・申請種別・承認者を一緒に取ってきて、N+1 を防ぎます（Ch6 の 05）
- 戻り値を `Page`、最後の引数を `Pageable` にすると、件数を数える SQL も自動で作られます

</details>

## #3 承認・却下

<details><summary>ヒント1：canDecide の中身</summary>

```java
Employee applicant = request.getApplicant();
if (approver.getId().equals(applicant.getId())) {      // 本人
    return false;
}
if (approver.isAdmin()) {
    return true;
}
return approver.isManager() && approver.getDepartmentId().equals(applicant.getDepartment().getId());
```

</details>

<details><summary>ヒント2：承認の流れ</summary>

```java
@Transactional
public ApprovalRequestResponse approve(Long id, DecisionForm form, LoginUser loginUser) {
    ApprovalRequest request = 申請を探す（なければ 404）;
    if (!canDecide(loginUser, request)) → AccessDeniedException;
    if (状態が APPLIED でない) → ConflictException;
    Employee approver = ログイン中の社員を取り出す;
    request.approve(approver, コメント, 現在の日時);
    return ApprovalRequestResponse.from(request);
}
```

</details>

<details><summary>ヒント3：コメントの空</summary>

画面は、コメントが空なら `""` を送ることがあります。承認では、空のコメントは `null` として保存すると、データがそろいます（部署の内線番号の `blankToNull` と同じ）。却下では、空なら R-43 の 400 にします。

</details>

## #5 申請の Service のテスト

<details><summary>ヒント1：申請を作る道具</summary>

テストの中で、申請者（部署付き）と申請を作る `private static` のメソッドを用意すると、テストが短くなります。ID は `ReflectionTestUtils.setField` で入れます（Ch8 の 01）。状態を APPROVED にしたい申請は、作った後に `request.approve(…)` を呼べば作れます。

</details>

<details><summary>ヒント2：canDecide のテストの引数</summary>

承認する人は `new LoginUser(id, メール, "hash", 名前, ロール, 部署の ID)` で作れます。申請者は `Employee` と `Department` で作ります。CSV の1行に、「承認する人の ID・ロール・部署の ID」と「申請者の ID・部署の ID」と「期待する結果」を並べます。

</details>

<details><summary>ヒント3：テストを @Nested で分ける</summary>

テストが多くなったら、`@Nested` で「申請する」「承認する」「却下する」のようにクラスを分けると、結果の画面で読みやすくなります。

```java
@Nested
@DisplayName("承認する")
class Approve {
    @Test
    @DisplayName("申請中の申請を承認すると、APPROVED になる")
    void success() { … }
}
```

</details>

## #6 承認待ち一覧

<details><summary>ヒント1：Service</summary>

ADMIN なら部署で絞り込まない（`null`）、MANAGER なら自分の部署の ID、で Repository を呼びます。EMPLOYEE は SecurityConfig で 403 になるので、Service まで来ません（念のため Service でも確かめてよい）。

</details>

<details><summary>ヒント2：Repository の条件</summary>

```
WHERE r.status = APPLIED
  AND e.id <> :approverId                                   ← 本人の申請を除く
  AND (:departmentId IS NULL OR d.id = :departmentId)       ← MANAGER は自分の部署だけ
  AND (:requestTypeCode IS NULL OR t.code = :requestTypeCode)
ORDER BY r.appliedAt ASC, r.id ASC
```

JPQL の中で enum を書くときは、`com.example.shinsei.entity.RequestStatus.APPLIED` のように、パッケージから書きます。

</details>

## #8 申請の Controller のテスト

<details><summary>ヒント：401 のテスト</summary>

`.with(user(…))` を付けずに送ると、ログインしていない状態になり、`handlers.unauthorized()` の 401 が返ります。

</details>

## #9 承認履歴

<details><summary>ヒント：履歴を足す場所</summary>

申請・承認・却下・取り下げの Service のメソッドの中で、状態を変えた直後に、`approvalHistoryRepository.save(new ApprovalHistory(…))` を呼びます。どのメソッドも `@Transactional` なので、同じトランザクションになります（R-61）。

</details>

## #10 部署別の経費集計

<details><summary>ヒント：月の範囲</summary>

```java
LocalDateTime from = month.atDay(1).atStartOfDay();            // 例：2026-11-01T00:00
LocalDateTime to = month.plusMonths(1).atDay(1).atStartOfDay(); // 例：2026-12-01T00:00
// WHERE r.appliedAt >= :from AND r.appliedAt < :to
```

</details>
