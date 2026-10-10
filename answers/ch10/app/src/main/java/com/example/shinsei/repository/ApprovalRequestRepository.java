package com.example.shinsei.repository;

import com.example.shinsei.dto.MonthlyExpenseResponse;
import com.example.shinsei.entity.ApprovalRequest;
import com.example.shinsei.entity.RequestStatus;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ApprovalRequestRepository extends JpaRepository<ApprovalRequest, Long> {

    @EntityGraph(attributePaths = {"applicant", "applicant.department", "requestType", "approver"})
    Optional<ApprovalRequest> findWithDetailsById(Long id);

    // 自分の申請の一覧（新しい順）。status が null なら、すべての状態を返す
    @EntityGraph(attributePaths = {"applicant", "applicant.department", "requestType", "approver"})
    @Query("""
            SELECT r FROM ApprovalRequest r
            WHERE r.applicant.id = :applicantId
              AND (:status IS NULL OR r.status = :status)
            ORDER BY r.appliedAt DESC
            """)
    Page<ApprovalRequest> findMine(@Param("applicantId") Long applicantId, @Param("status") RequestStatus status,
            Pageable pageable);

    /*
     * 承認待ちの一覧（古い順）。04-business-rules.md R-23。
     * departmentId が null なら全部署（管理者）、値があればその部署だけ（上長）。本人の申請は除く。
     */
    @EntityGraph(attributePaths = {"applicant", "applicant.department", "requestType", "approver"})
    @Query("""
            SELECT r FROM ApprovalRequest r
            WHERE r.status = com.example.shinsei.entity.RequestStatus.APPLIED
              AND r.applicant.id <> :approverId
              AND (:departmentId IS NULL OR r.applicant.department.id = :departmentId)
              AND (:requestTypeCode IS NULL OR r.requestType.code = :requestTypeCode)
            ORDER BY r.appliedAt ASC
            """)
    Page<ApprovalRequest> findPending(@Param("approverId") Long approverId, @Param("departmentId") Long departmentId,
            @Param("requestTypeCode") String requestTypeCode, Pageable pageable);

    // 申請種別を削除する前に、使われている申請があるか確かめる（R-18）
    boolean existsByRequestTypeId(Long requestTypeId);

    // 部署別の経費の合計（R-70・R-71）。Ch3 の課題 ch03-09 と同じ集計を JPQL で書いたもの
    @Query("""
            SELECT new com.example.shinsei.dto.MonthlyExpenseResponse(d.name, COUNT(r), SUM(r.amount))
            FROM ApprovalRequest r
            JOIN r.requestType t
            JOIN r.applicant e
            JOIN e.department d
            WHERE r.status = com.example.shinsei.entity.RequestStatus.APPROVED
              AND t.requiresAmount = true
              AND r.appliedAt >= :from AND r.appliedAt < :to
            GROUP BY d.name
            ORDER BY SUM(r.amount) DESC
            """)
    List<MonthlyExpenseResponse> summarizeExpenses(@Param("from") LocalDateTime from, @Param("to") LocalDateTime to);
}
