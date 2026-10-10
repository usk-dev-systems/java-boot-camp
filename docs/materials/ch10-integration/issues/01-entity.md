# 申請の Entity と Repository

<!-- 種類：必須 -->

## やること
申請（`approval_requests`）を Java で扱えるようにする。API はまだ作らない。

## 仕様
- [spec.md](../spec.md) の 1（テーブル）・5（状態）
- 状態は enum `RequestStatus`（`APPLIED`・`APPROVED`・`REJECTED`・`WITHDRAWN`）。表示名（申請中・承認済み・却下・取り下げ）を持たせる
- 申請者・承認者は `Employee`、申請種別は `RequestType` への `@ManyToOne`

## 完了の条件
- [ ] `RequestStatus`・`ApprovalRequest`・`ApprovalRequestRepository` がある
- [ ] アプリが起動する（Entity とテーブルが合っている）
- [ ] `.\mvnw.cmd test` がすべて成功する

## 参考
- [01 の 4](../01-plan.md#4-申請の-entity-と-repository-を作るissue-1残りの時間)
