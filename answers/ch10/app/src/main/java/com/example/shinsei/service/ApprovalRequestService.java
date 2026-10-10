package com.example.shinsei.service;

import com.example.shinsei.dto.ApprovalHistoryResponse;
import com.example.shinsei.dto.ApprovalRequestForm;
import com.example.shinsei.dto.ApprovalRequestResponse;
import com.example.shinsei.dto.DecisionForm;
import com.example.shinsei.dto.PageResponse;
import com.example.shinsei.entity.ApprovalHistory;
import com.example.shinsei.entity.ApprovalRequest;
import com.example.shinsei.entity.Employee;
import com.example.shinsei.entity.HistoryAction;
import com.example.shinsei.entity.RequestStatus;
import com.example.shinsei.entity.RequestType;
import com.example.shinsei.exception.ConflictException;
import com.example.shinsei.exception.InputValidationException;
import com.example.shinsei.exception.ResourceNotFoundException;
import com.example.shinsei.repository.ApprovalHistoryRepository;
import com.example.shinsei.repository.ApprovalRequestRepository;
import com.example.shinsei.repository.EmployeeRepository;
import com.example.shinsei.repository.RequestTypeRepository;
import com.example.shinsei.security.LoginUser;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// 申請と承認の業務ルール（04-business-rules.md の R-20〜R-61）
@Service
@Transactional(readOnly = true)
public class ApprovalRequestService {

    private static final Logger log = LoggerFactory.getLogger(ApprovalRequestService.class);
    private static final int MAX_AMOUNT = 1_000_000;

    private final ApprovalRequestRepository approvalRequestRepository;
    private final ApprovalHistoryRepository approvalHistoryRepository;
    private final EmployeeRepository employeeRepository;
    private final RequestTypeRepository requestTypeRepository;
    private final Clock clock;

    public ApprovalRequestService(ApprovalRequestRepository approvalRequestRepository,
            ApprovalHistoryRepository approvalHistoryRepository, EmployeeRepository employeeRepository,
            RequestTypeRepository requestTypeRepository, Clock clock) {
        this.approvalRequestRepository = approvalRequestRepository;
        this.approvalHistoryRepository = approvalHistoryRepository;
        this.employeeRepository = employeeRepository;
        this.requestTypeRepository = requestTypeRepository;
        this.clock = clock;
    }

    // ---------- 申請する ----------

    @Transactional
    public ApprovalRequestResponse apply(ApprovalRequestForm form, LoginUser loginUser) {
        RequestType requestType = requestTypeRepository.findById(form.getRequestTypeId())
                .orElseThrow(() -> new ResourceNotFoundException("申請種別（ID: " + form.getRequestTypeId() + "）が見つかりません"));
        validateByRequestType(form, requestType);

        Employee applicant = getEmployee(loginUser.getId());
        LocalDateTime now = now();
        ApprovalRequest request = new ApprovalRequest(applicant, requestType, form.getTitle(), blankToNull(form.getContent()),
                form.getAmount(), form.getStartDate(), form.getEndDate(), now);
        approvalRequestRepository.save(request);
        recordHistory(request, applicant, HistoryAction.APPLY, null, now);
        log.info("申請を受け付けました: id={}, applicantId={}, type={}", request.getId(), applicant.getId(), requestType.getCode());
        return ApprovalRequestResponse.from(request);
    }

    // 種別によって変わる入力のルール（R-33・R-34）。アノテーションでは書けないので、ここでチェックする
    private void validateByRequestType(ApprovalRequestForm form, RequestType requestType) {
        if (requestType.isRequiresAmount()) {
            if (form.getAmount() == null) {
                throw new InputValidationException("amount", "金額を入力してください");
            }
            if (form.getAmount() < 1 || form.getAmount() > MAX_AMOUNT) {
                throw new InputValidationException("amount", "金額は1円以上1,000,000円以下で入力してください");
            }
        } else if (form.getAmount() != null) {
            throw new InputValidationException("amount", "この申請種別では金額は入力できません");
        }

        if (requestType.isRequiresPeriod()) {
            if (form.getStartDate() == null) {
                throw new InputValidationException("startDate", "開始日を入力してください");
            }
            if (form.getEndDate() == null) {
                throw new InputValidationException("endDate", "終了日を入力してください");
            }
            if (form.getEndDate().isBefore(form.getStartDate())) {
                throw new InputValidationException("endDate", "終了日は開始日以降の日付にしてください");
            }
        } else if (form.getStartDate() != null || form.getEndDate() != null) {
            throw new InputValidationException("startDate", "この申請種別では期間は入力できません");
        }
    }

    // ---------- 見る ----------

    public PageResponse<ApprovalRequestResponse> findMine(LoginUser loginUser, RequestStatus status, Pageable pageable) {
        return PageResponse.of(approvalRequestRepository.findMine(loginUser.getId(), status, pageable),
                ApprovalRequestResponse::from);
    }

    public ApprovalRequestResponse findById(Long id, LoginUser loginUser) {
        return ApprovalRequestResponse.from(getViewableRequest(id, loginUser));
    }

    // 承認待ちの一覧（R-23）。管理者は全部署、上長は自分の部署。どちらも本人の申請は除く
    public PageResponse<ApprovalRequestResponse> findPending(LoginUser loginUser, String requestTypeCode, Pageable pageable) {
        if (!loginUser.isAdmin() && !loginUser.isManager()) {
            throw new AccessDeniedException("承認待ちの一覧を見る権限がありません");
        }
        Long departmentId = loginUser.isAdmin() ? null : loginUser.getDepartmentId();
        return PageResponse.of(approvalRequestRepository.findPending(loginUser.getId(), departmentId,
                blankToNull(requestTypeCode), pageable), ApprovalRequestResponse::from);
    }

    public List<ApprovalHistoryResponse> findHistories(Long id, LoginUser loginUser) {
        getViewableRequest(id, loginUser);
        return approvalHistoryRepository.findByApprovalRequestIdOrderByActedAtAsc(id).stream()
                .map(ApprovalHistoryResponse::from)
                .toList();
    }

    // ---------- 承認・却下・取り下げ ----------

    @Transactional
    public ApprovalRequestResponse approve(Long id, DecisionForm form, LoginUser loginUser) {
        ApprovalRequest request = getRequest(id);
        checkCanDecide(request, loginUser);
        checkApplied(request);

        Employee approver = getEmployee(loginUser.getId());
        LocalDateTime now = now();
        String comment = blankToNull(form.getComment());
        request.approve(approver, comment, now);
        recordHistory(request, approver, HistoryAction.APPROVE, comment, now);
        log.info("申請を承認しました: id={}, approverId={}", id, approver.getId());
        return ApprovalRequestResponse.from(request);
    }

    @Transactional
    public ApprovalRequestResponse reject(Long id, DecisionForm form, LoginUser loginUser) {
        ApprovalRequest request = getRequest(id);
        checkCanDecide(request, loginUser);
        checkApplied(request);
        // 却下のときは理由が必須（R-43）
        String comment = blankToNull(form.getComment());
        if (comment == null) {
            throw new InputValidationException("comment", "却下の理由を入力してください");
        }

        Employee approver = getEmployee(loginUser.getId());
        LocalDateTime now = now();
        request.reject(approver, comment, now);
        recordHistory(request, approver, HistoryAction.REJECT, comment, now);
        log.info("申請を却下しました: id={}, approverId={}", id, approver.getId());
        return ApprovalRequestResponse.from(request);
    }

    @Transactional
    public ApprovalRequestResponse withdraw(Long id, LoginUser loginUser) {
        ApprovalRequest request = getRequest(id);
        // 取り下げは申請者本人だけ（R-44）
        if (!request.getApplicant().getId().equals(loginUser.getId())) {
            throw new AccessDeniedException("この申請を取り下げる権限がありません");
        }
        checkApplied(request);

        request.withdraw();
        recordHistory(request, request.getApplicant(), HistoryAction.WITHDRAW, null, now());
        log.info("申請が取り下げられました: id={}", id);
        return ApprovalRequestResponse.from(request);
    }

    // ---------- 権限の判定 ----------

    /*
     * この人がこの申請を承認・却下できるか（R-20・R-21）。
     * ① 本人の申請は、ロールに関係なくできない ② 管理者はできる ③ 上長は、申請者と同じ部署ならできる
     * ID（Long）の比較は == ではなく equals を使う（== は「同じ1つのもの」かを比べるため、値が同じでも false になることがある）
     */
    public boolean canDecide(LoginUser approver, ApprovalRequest request) {
        Employee applicant = request.getApplicant();
        if (approver.getId().equals(applicant.getId())) {
            return false;
        }
        if (approver.isAdmin()) {
            return true;
        }
        return approver.isManager() && approver.getDepartmentId().equals(applicant.getDepartment().getId());
    }

    // この人がこの申請を見られるか（R-50）。申請者本人・承認できる立場の人・管理者
    public boolean canView(LoginUser viewer, ApprovalRequest request) {
        Employee applicant = request.getApplicant();
        if (viewer.getId().equals(applicant.getId()) || viewer.isAdmin()) {
            return true;
        }
        return viewer.isManager() && viewer.getDepartmentId().equals(applicant.getDepartment().getId());
    }

    private void checkCanDecide(ApprovalRequest request, LoginUser loginUser) {
        if (!canDecide(loginUser, request)) {
            throw new AccessDeniedException("この申請を承認する権限がありません");
        }
    }

    // 申請中のものしか処理できない（R-41）
    private void checkApplied(ApprovalRequest request) {
        if (!request.isApplied()) {
            throw new ConflictException("この申請はすでに処理されています");
        }
    }

    // ---------- 共通 ----------

    private ApprovalRequest getRequest(Long id) {
        return approvalRequestRepository.findWithDetailsById(id)
                .orElseThrow(() -> new ResourceNotFoundException("申請（ID: " + id + "）が見つかりません"));
    }

    private ApprovalRequest getViewableRequest(Long id, LoginUser loginUser) {
        ApprovalRequest request = getRequest(id);
        if (!canView(loginUser, request)) {
            throw new AccessDeniedException("この申請を表示する権限がありません");
        }
        return request;
    }

    private Employee getEmployee(Long id) {
        return employeeRepository.findWithDepartmentById(id)
                .orElseThrow(() -> new ResourceNotFoundException("社員（ID: " + id + "）が見つかりません"));
    }

    // 状態の変更と同じトランザクションで履歴を残す（R-60・R-61）。どちらかだけが保存されることはない
    private void recordHistory(ApprovalRequest request, Employee actor, HistoryAction action, String comment,
            LocalDateTime actedAt) {
        approvalHistoryRepository.save(new ApprovalHistory(request, actor, action, comment, actedAt));
    }

    // 日時は秒までにそろえる（DB の DATETIME も秒までしか持たないため、返す値と保存した値を一致させる）
    private LocalDateTime now() {
        return LocalDateTime.now(clock).truncatedTo(ChronoUnit.SECONDS);
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value;
    }
}
