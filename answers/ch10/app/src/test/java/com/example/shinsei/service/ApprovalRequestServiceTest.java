package com.example.shinsei.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.shinsei.dto.ApprovalRequestForm;
import com.example.shinsei.dto.ApprovalRequestResponse;
import com.example.shinsei.dto.DecisionForm;
import com.example.shinsei.entity.ApprovalHistory;
import com.example.shinsei.entity.ApprovalRequest;
import com.example.shinsei.entity.Department;
import com.example.shinsei.entity.Employee;
import com.example.shinsei.entity.HistoryAction;
import com.example.shinsei.entity.RequestStatus;
import com.example.shinsei.entity.RequestType;
import com.example.shinsei.entity.Role;
import com.example.shinsei.exception.ConflictException;
import com.example.shinsei.exception.InputValidationException;
import com.example.shinsei.repository.ApprovalHistoryRepository;
import com.example.shinsei.repository.ApprovalRequestRepository;
import com.example.shinsei.repository.EmployeeRepository;
import com.example.shinsei.repository.RequestTypeRepository;
import com.example.shinsei.security.LoginUser;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.test.util.ReflectionTestUtils;

/*
 * ApprovalRequestService のテスト（Ch10 の課題 F14 の模範解答）。
 * 04-business-rules.md のルール ID をテスト名に入れて、どのルールを確かめているかが分かるようにしている。
 */
@ExtendWith(MockitoExtension.class)
class ApprovalRequestServiceTest {

    // 「今」を 2026-12-09 10:00（日本時間）に固定する
    private static final Clock FIXED_CLOCK = Clock.fixed(Instant.parse("2026-12-09T01:00:00Z"), ZoneId.of("Asia/Tokyo"));
    private static final LocalDateTime NOW = LocalDateTime.of(2026, 12, 9, 10, 0);

    // ---------- テスト用のデータ（data.sql の一部と同じ人と部署） ----------
    private static final Department HR = department(1L, "人事部");
    private static final Department DEV = department(2L, "開発部");
    private static final Department SALES = department(3L, "営業部");

    private static final Employee YAMADA = employee(1L, "山田 太郎", Role.ADMIN, HR);
    private static final Employee SATO = employee(2L, "佐藤 花子", Role.MANAGER, DEV);
    private static final Employee SUZUKI = employee(3L, "鈴木 一郎", Role.EMPLOYEE, DEV);
    private static final Employee TAKAHASHI = employee(4L, "高橋 美咲", Role.MANAGER, HR);
    private static final Employee TANAKA = employee(5L, "田中 健太", Role.EMPLOYEE, SALES);

    private static final Map<String, Employee> EMPLOYEES = Map.of(
            "山田", YAMADA, "佐藤", SATO, "鈴木", SUZUKI, "高橋", TAKAHASHI, "田中", TANAKA);

    private static final RequestType EXPENSE = requestType(1L, "EXPENSE", "経費精算", true, false);
    private static final RequestType LEAVE = requestType(2L, "LEAVE", "休暇", false, true);

    @Mock
    private ApprovalRequestRepository approvalRequestRepository;

    @Mock
    private ApprovalHistoryRepository approvalHistoryRepository;

    @Mock
    private EmployeeRepository employeeRepository;

    @Mock
    private RequestTypeRepository requestTypeRepository;

    private ApprovalRequestService service;

    // Clock は Mock ではなく「固定した本物」を渡したいので、@InjectMocks を使わずに自分で作る
    @BeforeEach
    void setUp() {
        service = new ApprovalRequestService(approvalRequestRepository, approvalHistoryRepository, employeeRepository,
                requestTypeRepository, FIXED_CLOCK);
    }

    // =====================================================================
    @Nested
    @DisplayName("承認できる人の判定（canDecide）")
    class CanDecide {

        // 04-business-rules.md R-20・R-21 の例の表と同じ組み合わせ
        @ParameterizedTest(name = "{0} が {1} の申請を → {2}")
        @CsvSource({
            "佐藤, 鈴木, true",   // 上長・同じ部署（開発部）
            "佐藤, 田中, false",  // 上長・部署が違う（開発部と営業部）
            "佐藤, 佐藤, false",  // 本人（R-21）
            "山田, 佐藤, true",   // 管理者は全部署
            "鈴木, 田中, false",  // 一般社員はできない
            "山田, 山田, false",  // 管理者でも本人の申請はできない（R-21）
        })
        @DisplayName("R-20・R-21")
        void canDecide(String approver, String applicant, boolean expected) {
            ApprovalRequest request = applied(1L, EMPLOYEES.get(applicant), EXPENSE);

            assertThat(service.canDecide(LoginUser.from(EMPLOYEES.get(approver)), request)).isEqualTo(expected);
        }
    }

    // =====================================================================
    @Nested
    @DisplayName("申請する（apply）")
    class Apply {

        @Test
        @DisplayName("R-33：金額が必要な種別で、金額がなければ 400（項目 amount）")
        void amountRequired() {
            when(requestTypeRepository.findById(1L)).thenReturn(Optional.of(EXPENSE));

            assertThatThrownBy(() -> service.apply(form(1L, null, null, null), LoginUser.from(SUZUKI)))
                    .isInstanceOf(InputValidationException.class)
                    .hasMessage("金額を入力してください")
                    .extracting("field").isEqualTo("amount");
            verify(approvalRequestRepository, never()).save(any());
        }

        @Test
        @DisplayName("R-33：金額が不要な種別（休暇）で、金額を入れたら 400")
        void amountNotAllowed() {
            when(requestTypeRepository.findById(2L)).thenReturn(Optional.of(LEAVE));

            assertThatThrownBy(() -> service.apply(form(2L, 1000, LocalDate.of(2026, 12, 24), LocalDate.of(2026, 12, 25)),
                    LoginUser.from(SUZUKI)))
                    .isInstanceOf(InputValidationException.class)
                    .hasMessage("この申請種別では金額は入力できません");
        }

        @Test
        @DisplayName("R-34：終了日が開始日より前なら 400（項目 endDate）")
        void endBeforeStart() {
            when(requestTypeRepository.findById(2L)).thenReturn(Optional.of(LEAVE));

            assertThatThrownBy(() -> service.apply(form(2L, null, LocalDate.of(2026, 12, 25), LocalDate.of(2026, 12, 24)),
                    LoginUser.from(SUZUKI)))
                    .isInstanceOf(InputValidationException.class)
                    .hasMessage("終了日は開始日以降の日付にしてください")
                    .extracting("field").isEqualTo("endDate");
        }

        @Test
        @DisplayName("R-40・R-60：申請中・申請者はログイン中の社員・申請日時は今で保存し、履歴（APPLY）を残す")
        void success() {
            when(requestTypeRepository.findById(1L)).thenReturn(Optional.of(EXPENSE));
            when(employeeRepository.findWithDepartmentById(3L)).thenReturn(Optional.of(SUZUKI));

            ApprovalRequestResponse response = service.apply(form(1L, 3200, null, null), LoginUser.from(SUZUKI));

            assertThat(response.getStatus()).isEqualTo(RequestStatus.APPLIED);
            assertThat(response.getApplicantName()).isEqualTo("鈴木 一郎");
            assertThat(response.getAppliedAt()).isEqualTo(NOW);
            verify(approvalRequestRepository).save(any(ApprovalRequest.class));
            assertThat(savedHistory().getAction()).isEqualTo(HistoryAction.APPLY);
        }
    }

    // =====================================================================
    @Nested
    @DisplayName("承認・却下・取り下げ")
    class Decide {

        @Test
        @DisplayName("R-42：承認すると、状態・承認者・日時・コメントが入り、履歴（APPROVE）を残す")
        void approve_success() {
            ApprovalRequest request = applied(1L, SUZUKI, EXPENSE);
            when(approvalRequestRepository.findWithDetailsById(1L)).thenReturn(Optional.of(request));
            when(employeeRepository.findWithDepartmentById(2L)).thenReturn(Optional.of(SATO));

            service.approve(1L, decision("了解しました"), LoginUser.from(SATO));

            assertThat(request.getStatus()).isEqualTo(RequestStatus.APPROVED);
            assertThat(request.getApprover()).isSameAs(SATO);
            assertThat(request.getDecidedAt()).isEqualTo(NOW);
            assertThat(request.getDecisionComment()).isEqualTo("了解しました");
            assertThat(savedHistory().getAction()).isEqualTo(HistoryAction.APPROVE);
        }

        @Test
        @DisplayName("R-41：すでに承認済みの申請は 409、状態は変わらない")
        void approve_alreadyDecided() {
            ApprovalRequest request = applied(1L, SUZUKI, EXPENSE);
            request.approve(SATO, null, NOW.minusDays(1));
            when(approvalRequestRepository.findWithDetailsById(1L)).thenReturn(Optional.of(request));

            assertThatThrownBy(() -> service.approve(1L, decision(null), LoginUser.from(SATO)))
                    .isInstanceOf(ConflictException.class)
                    .hasMessage("この申請はすでに処理されています");
            assertThat(request.getDecidedAt()).isEqualTo(NOW.minusDays(1));
        }

        @Test
        @DisplayName("R-22：部署が違う上長は 403、状態は変わらない")
        void approve_otherDepartmentManager() {
            ApprovalRequest request = applied(1L, SUZUKI, EXPENSE);
            when(approvalRequestRepository.findWithDetailsById(1L)).thenReturn(Optional.of(request));

            assertThatThrownBy(() -> service.approve(1L, decision(null), LoginUser.from(TAKAHASHI)))
                    .isInstanceOf(AccessDeniedException.class);
            assertThat(request.getStatus()).isEqualTo(RequestStatus.APPLIED);
            verify(approvalHistoryRepository, never()).save(any());
        }

        @Test
        @DisplayName("R-43：却下の理由が空白だけなら 400（項目 comment）")
        void reject_withoutComment() {
            ApprovalRequest request = applied(1L, SUZUKI, EXPENSE);
            when(approvalRequestRepository.findWithDetailsById(1L)).thenReturn(Optional.of(request));

            assertThatThrownBy(() -> service.reject(1L, decision("   "), LoginUser.from(SATO)))
                    .isInstanceOf(InputValidationException.class)
                    .extracting("field").isEqualTo("comment");
            assertThat(request.getStatus()).isEqualTo(RequestStatus.APPLIED);
        }

        @Test
        @DisplayName("却下すると、状態が却下になり、理由が入る")
        void reject_success() {
            ApprovalRequest request = applied(1L, SUZUKI, EXPENSE);
            when(approvalRequestRepository.findWithDetailsById(1L)).thenReturn(Optional.of(request));
            when(employeeRepository.findWithDepartmentById(2L)).thenReturn(Optional.of(SATO));

            service.reject(1L, decision("予算超過のため"), LoginUser.from(SATO));

            assertThat(request.getStatus()).isEqualTo(RequestStatus.REJECTED);
            assertThat(request.getDecisionComment()).isEqualTo("予算超過のため");
            assertThat(savedHistory().getAction()).isEqualTo(HistoryAction.REJECT);
        }

        @Test
        @DisplayName("R-44：本人以外は取り下げられない（403）")
        void withdraw_notApplicant() {
            ApprovalRequest request = applied(1L, SUZUKI, EXPENSE);
            when(approvalRequestRepository.findWithDetailsById(1L)).thenReturn(Optional.of(request));

            assertThatThrownBy(() -> service.withdraw(1L, LoginUser.from(SATO)))
                    .isInstanceOf(AccessDeniedException.class);
            assertThat(request.getStatus()).isEqualTo(RequestStatus.APPLIED);
        }

        @Test
        @DisplayName("本人は申請中のものを取り下げられる")
        void withdraw_success() {
            ApprovalRequest request = applied(1L, SUZUKI, EXPENSE);
            when(approvalRequestRepository.findWithDetailsById(1L)).thenReturn(Optional.of(request));

            service.withdraw(1L, LoginUser.from(SUZUKI));

            assertThat(request.getStatus()).isEqualTo(RequestStatus.WITHDRAWN);
            assertThat(savedHistory().getAction()).isEqualTo(HistoryAction.WITHDRAW);
        }
    }

    // =====================================================================
    @Nested
    @DisplayName("見る（承認待ち・詳細）")
    class View {

        private final Pageable pageable = PageRequest.of(0, 20);

        @Test
        @DisplayName("R-23：上長の承認待ちは、自分の部署だけで探す")
        void pending_manager() {
            when(approvalRequestRepository.findPending(eq(2L), eq(2L), isNull(), eq(pageable))).thenReturn(Page.empty(pageable));

            service.findPending(LoginUser.from(SATO), null, pageable);

            verify(approvalRequestRepository).findPending(2L, 2L, null, pageable);
        }

        @Test
        @DisplayName("R-23：管理者の承認待ちは、部署で絞らない")
        void pending_admin() {
            when(approvalRequestRepository.findPending(eq(1L), isNull(), eq("EXPENSE"), eq(pageable))).thenReturn(Page.empty(pageable));

            service.findPending(LoginUser.from(YAMADA), "EXPENSE", pageable);

            verify(approvalRequestRepository).findPending(1L, null, "EXPENSE", pageable);
        }

        @Test
        @DisplayName("一般社員は承認待ちを見られない（403）")
        void pending_employee() {
            assertThatThrownBy(() -> service.findPending(LoginUser.from(SUZUKI), null, pageable))
                    .isInstanceOf(AccessDeniedException.class);
        }

        @Test
        @DisplayName("R-50：ほかの部署の一般社員の申請は見られない（403）")
        void detail_notAllowed() {
            when(approvalRequestRepository.findWithDetailsById(3L)).thenReturn(Optional.of(applied(3L, TANAKA, EXPENSE)));

            assertThatThrownBy(() -> service.findById(3L, LoginUser.from(SUZUKI)))
                    .isInstanceOf(AccessDeniedException.class)
                    .hasMessage("この申請を表示する権限がありません");
        }
    }

    // ---------- テスト用のデータを作る道具 ----------

    private ApprovalHistory savedHistory() {
        ArgumentCaptor<ApprovalHistory> captor = ArgumentCaptor.forClass(ApprovalHistory.class);
        verify(approvalHistoryRepository).save(captor.capture());
        return captor.getValue();
    }

    private static Department department(Long id, String name) {
        Department department = new Department("D0" + id, name, null);
        ReflectionTestUtils.setField(department, "id", id);
        return department;
    }

    private static Employee employee(Long id, String name, Role role, Department department) {
        Employee employee = new Employee("E00" + id, name, "e" + id + "@example.com", "hash", role, department,
                LocalDate.of(2020, 4, 1));
        ReflectionTestUtils.setField(employee, "id", id);
        return employee;
    }

    private static RequestType requestType(Long id, String code, String name, boolean amount, boolean period) {
        RequestType requestType = new RequestType(code, name, amount, period);
        ReflectionTestUtils.setField(requestType, "id", id);
        return requestType;
    }

    private static ApprovalRequest applied(Long id, Employee applicant, RequestType requestType) {
        ApprovalRequest request = new ApprovalRequest(applicant, requestType, "テストの申請", null,
                requestType.isRequiresAmount() ? 3200 : null, null, null, NOW.minusDays(1));
        ReflectionTestUtils.setField(request, "id", id);
        return request;
    }

    private static ApprovalRequestForm form(Long requestTypeId, Integer amount, LocalDate start, LocalDate end) {
        ApprovalRequestForm form = new ApprovalRequestForm();
        form.setRequestTypeId(requestTypeId);
        form.setTitle("テストの申請");
        form.setAmount(amount);
        form.setStartDate(start);
        form.setEndDate(end);
        return form;
    }

    private static DecisionForm decision(String comment) {
        DecisionForm form = new DecisionForm();
        form.setComment(comment);
        return form;
    }
}
