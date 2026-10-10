# Ch10 模範解答（講師用）

学習者には見せない資料です。

## コード

[app/](app/) に、Ch10 で学習者が書くファイルを置いています。Ch8 を終えた時点の標準の版（`dist/learner-app/CH8`）に重ねると、**完成版（`app-complete`）と同じもの** になります（違うのは、テストの細部と、コメントだけ）。

| ファイル | Issue | 備考 |
|---|---|---|
| `entity/RequestStatus.java`・`ApprovalRequest.java`、`repository/ApprovalRequestRepository.java` | #1 | |
| `dto/ApprovalRequestForm.java`・`ApprovalRequestResponse.java`、`service/ApprovalRequestService.java`、`controller/ApprovalRequestController.java` | #2・#3・#6・#7 | 完成版と同じ。`ApprovalRequestService` には #6・#7・#9 の分も入っている |
| `dto/DecisionForm.java` | #3 | |
| `service/RequestTypeService.java` | #4 | R-18 を足したもの（完成版と同じ） |
| `test/…/service/ApprovalRequestServiceTest.java` | #5 | 21件（`@Nested`・`@ParameterizedTest`） |
| `test/…/service/RequestTypeServiceTest.java` | #4 | Ch8 の解答に R-18 のテストを足したもの（8件） |
| `test/…/controller/ApprovalRequestControllerTest.java` | #8 | 7件 |
| `entity/ApprovalHistory.java`・`HistoryAction.java`、`repository/ApprovalHistoryRepository.java`、`dto/ApprovalHistoryResponse.java` | #9 | |
| `dto/MonthlyExpenseResponse.java`、`service/ReportService.java`、`controller/ReportController.java` | #10 | |

SecurityConfig の `/api/approval-requests/pending`（#6）と `/api/reports/**`（#10）の決まりは、[Ch7 の解答](../ch07/app/) の SecurityConfig にすでに入っている（Ch7 の時点ではなくてよい）。

## 確かめた方法（2026-10-10）

- Ch8 を終えた時点の標準の版に重ねてテスト：**67件すべて成功**
- 起動して、spec.md の各ルールを curl で確かめた

| 確かめたこと | 結果 |
|---|---|
| 鈴木：経費精算・金額 3200 で申請 | 201。`appliedAt` は秒まで（`2026-10-10T11:10:27`） |
| 金額なし／休暇に金額／終了日が開始日より前／種別 99／件名と種別が空 | 400（amount）／400（amount）／400（endDate）／404／400（title・requestTypeId） |
| 田中（営業部）が鈴木の申請の詳細 | 403・`この申請を表示する権限がありません` |
| 鈴木（本人）・田中が承認 | どちらも 403・`この申請を承認する権限がありません` |
| 佐藤が理由なしで却下 | 400・comment |
| 佐藤が承認 → もう一度承認 | 200 → 409・`この申請はすでに処理されています` |
| 佐藤が鈴木の申請を取り下げ | 403・`この申請を取り下げる権限がありません` |
| 自分の申請（新しい順）、`?status=APPLIED` | 新しい順、絞り込みが効く |
| 承認待ち：佐藤 2件（開発部・古い順）、山田 6件（全部署）、鈴木 403、`?requestTypeCode=LEAVE` は休暇だけ | そのとおり |
| 承認履歴 | 申請・承認の2行（古い順） |
| 経費集計 `?month=2026-11`：山田 | 営業部 1件 25000、開発部 2件 13800（合計の多い順）。佐藤は 403 |
| `DELETE /api/request-types/1` | 409・`この申請種別を使った申請があるため削除できません` |

## 別解として認めてよいもの

| Issue | 別解 | 判断 |
|---|---|---|
| #1 | 状態を `String` で持つ | `[want]`。enum にすると、ありえない値が入らない（仕様書の 1 の注） |
| #2 | 一覧を、状態があるときとないときで、Repository のメソッドを2つに分ける | 可 |
| #2 | R-33・R-34 を、自作のアノテーション（クラスに付ける検証）で書く | 可（発展的）。Service で書く方法も説明できればよい |
| #2 | `LocalDateTime.now()` をそのまま使う | 動作は可。テストで日時を固定できない点を `[ask]` |
| #3 | 権限の確認を、Controller で行う | `[want]`。Service にまとめると、承認待ち一覧や、ほかの呼び出し元でも同じ判定が使える |
| #3 | 状態の確認（409）を、権限の確認（403）より先にする | `[want]`。仕様（権限が先）を読ませる |
| #5 | canDecide のテストを、`@ParameterizedTest` を使わずに6つ書く | 可。お手本の書き方も紹介する |
| #6 | Service で全件を取ってから、Java で絞り込む | `[want]`。Ch5 の ch05-03 と同じ指摘（絞り込みは DB にさせる） |
| #10 | 集計を Java の Stream で行う | `[want]`。R-71（GROUP BY）の意図を伝える |
