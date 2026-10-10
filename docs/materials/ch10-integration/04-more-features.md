# 04 推奨・発展の機能（12/23〜12/25）

## このテーマの目標

- 必須の機能を終えた後、残りの時間で、推奨・発展の Issue を選んで進められる

**必須（#1〜#5）が終わっていなければ、ここに進まずに、必須を終わらせてください**。推奨・発展は、どれから取り組んでもかまいません。

---

## 1. 承認待ち一覧（Issue #6・推奨）

[issues/06-pending.md](issues/06-pending.md)

| 手がかり | |
|---|---|
| 誰の何を出すか | R-23。ADMIN は全部署、MANAGER は自分の部署の、申請中の申請。**どちらも、自分の申請は除く** |
| 並び順 | 申請日時の **古い順**（先に出されたものから処理するため） |
| 絞り込み | `requestTypeCode` があれば、その種別だけ。申請種別の **コード** で絞り込む（ID ではない） |
| 書き方 | 条件が多いので、`@Query` の JPQL が向いている（Ch6 の 05）。「部署の条件があるときだけ絞り込む」は、`(:departmentId IS NULL OR e.department.id = :departmentId)` の形で書ける |
| 権限 | SecurityConfig で `/api/approval-requests/pending` を MANAGER・ADMIN に制限する（Ch7 の 03）。**`/api/**` の行より上に** |

確かめ方：佐藤（開発部の上長）で、開発部の社員の申請中のものだけが、古い順に出る。山田（ADMIN）では全部署。鈴木（一般社員）は 403。画面の「承認待ち」で、申請種別の絞り込みが効く。

## 2. 取り下げ（Issue #7・推奨）

[issues/07-withdraw.md](issues/07-withdraw.md)

- R-44：申請者本人だけ。違えば 403・`この申請を取り下げる権限がありません`
- R-41：申請中のものだけ。違えば 409
- 権限 → 状態の順に確かめる（承認と同じ）
- 本文は送られてこない（`POST /api/approval-requests/{id}/withdraw` に本文なし）

## 3. 申請の Controller のテスト（Issue #8・推奨）

[issues/08-controller-test.md](issues/08-controller-test.md)

申請の API は、ログイン中の社員（`@AuthenticationPrincipal LoginUser`）を使うので、Ch8 の `addFilters = false` の書き方では、`loginUser` が `null` になります。**Spring Security を外さずに、ログインした状態を作ってテストします**。

```java
@WebMvcTest(ApprovalRequestController.class)
@Import({SecurityConfig.class, JsonAuthenticationHandlers.class})   // 本物の SecurityConfig を使う
class ApprovalRequestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ApprovalRequestService approvalRequestService;

    @MockitoBean
    private EmployeeService employeeService;    // JsonAuthenticationHandlers が使う

    @Test
    void apply() throws Exception {
        LoginUser suzuki = new LoginUser(3L, "suzuki@example.com", "hash", "鈴木 一郎", Role.EMPLOYEE, 2L);

        mockMvc.perform(post("/api/approval-requests")
                        .with(user(suzuki))      // ① この社員でログインしていることにする
                        .with(csrf())            // ② CSRF のトークンを付ける
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("…"))
                .andExpect(status().isCreated());
    }
}
```

| 部分 | 意味 | import |
|---|---|---|
| `.with(user(…))` | 渡した `UserDetails`（`LoginUser`）で、ログインしていることにする | `org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user` |
| `.with(csrf())` | 正しい CSRF のトークンを付ける | 同じクラスの `csrf` |

確かめること（例）：ログインしていなければ 401、入力チェックで 400、Service が `AccessDeniedException` を投げたら 403（Ch7 の 03 の 4 で足した扱い）、一般社員が承認待ち一覧を呼ぶと 403（SecurityConfig）。

## 4. 承認履歴（Issue #9・発展）

[issues/09-histories.md](issues/09-histories.md)

- R-60：申請・承認・却下・取り下げのたびに、`approval_histories` に1行追加する
- R-61：**状態の変更と履歴の追加は、同じトランザクションで**。片方だけが保存されてはいけない（Ch5 の 06 の演習 1-1、Ch9 の障害 11）
- 作るもの：`HistoryAction`（enum）、`ApprovalHistory`（Entity）、`ApprovalHistoryRepository`、`ApprovalHistoryResponse`、`GET /api/approval-requests/{id}/histories`
- 見る権限は、詳細と同じ（R-50）

確かめ方：申請して承認すると、詳細の画面の下に「申請」「承認」の2行が出る。わざと、履歴の保存の後に例外を投げて、状態も履歴も保存されていないことを確かめる（Ch5 の 06 と同じ実験。確かめたら元に戻す）。

## 5. 部署別の経費集計（Issue #10・発展）

[issues/10-report.md](issues/10-report.md)

- R-70・R-71：Ch3 の課題 ch03-09（部署別の集計）の SQL を、JPQL の `@Query` で書く
- 結果は Entity ではないので、JPQL の `SELECT new com.example.shinsei.dto.MonthlyExpenseResponse(d.name, COUNT(r), SUM(r.amount)) FROM …` の形で、DTO を直接作る
- `?month=2026-12` は、`@RequestParam @DateTimeFormat(pattern = "yyyy-MM") YearMonth month` で受け取れる。その月の初日の 0:00 から、翌月の初日の 0:00 の前まで、で絞り込む
- 権限：SecurityConfig で `/api/reports/**` を ADMIN に制限する

確かめ方：山田（ADMIN）で、画面の「経費集計」に 2026-11 を入れると、部署ごとの件数と合計が出る。Ch3 の ch03-09 の SQL を Workbench で実行した結果と一致する。佐藤は 403。

---

次へ：[05 リリースと面談の準備](05-release-and-interview.md)
