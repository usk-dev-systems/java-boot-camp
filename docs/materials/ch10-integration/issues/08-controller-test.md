# 申請の Controller のテスト（F17）

<!-- 種類：推奨 -->

## やること
申請の API の HTTP の約束を、Spring Security を含めてテストで確かめる。

## 完了の条件
- [ ] `ApprovalRequestControllerTest` がある。`user(…)` と `csrf()` を使っている
- [ ] 申請の登録（201）、入力チェック（400）、未ログイン（401）、Service が `AccessDeniedException` を投げたとき（403）、一般社員の承認待ち一覧（403）を確かめている
- [ ] `.\mvnw.cmd test` がすべて成功する

## 参考
- [04 の 3](../04-more-features.md#3-申請の-controller-のテストissue-8推奨)
