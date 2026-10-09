package com.example.shinsei.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "approval_requests")
public class ApprovalRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "applicant_id")
    private Employee applicant;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "request_type_id")
    private RequestType requestType;

    private String title;

    private String content;

    private Integer amount;

    private LocalDate startDate;

    private LocalDate endDate;

    @Enumerated(EnumType.STRING)
    private RequestStatus status;

    private LocalDateTime appliedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "approver_id")
    private Employee approver;

    private LocalDateTime decidedAt;

    private String decisionComment;

    protected ApprovalRequest() {
    }

    // 申請した時点の状態（申請中）で作る（04-business-rules.md R-40）
    public ApprovalRequest(Employee applicant, RequestType requestType, String title, String content, Integer amount,
            LocalDate startDate, LocalDate endDate, LocalDateTime appliedAt) {
        this.applicant = applicant;
        this.requestType = requestType;
        this.title = title;
        this.content = content;
        this.amount = amount;
        this.startDate = startDate;
        this.endDate = endDate;
        this.status = RequestStatus.APPLIED;
        this.appliedAt = appliedAt;
    }

    public boolean isApplied() {
        return status == RequestStatus.APPLIED;
    }

    /*
     * 状態を変えるメソッド。状態のフィールドに setter を作らず、決まった変え方しかできないようにしている。
     * 「申請中のものだけ処理できる」（R-41）の判定は、呼び出す Service の側で先に行う。
     */
    public void approve(Employee approver, String comment, LocalDateTime decidedAt) {
        decide(RequestStatus.APPROVED, approver, comment, decidedAt);
    }

    public void reject(Employee approver, String comment, LocalDateTime decidedAt) {
        decide(RequestStatus.REJECTED, approver, comment, decidedAt);
    }

    public void withdraw() {
        this.status = RequestStatus.WITHDRAWN;
    }

    private void decide(RequestStatus newStatus, Employee approver, String comment, LocalDateTime decidedAt) {
        this.status = newStatus;
        this.approver = approver;
        this.decisionComment = comment;
        this.decidedAt = decidedAt;
    }

    public Long getId() {
        return id;
    }

    public Employee getApplicant() {
        return applicant;
    }

    public RequestType getRequestType() {
        return requestType;
    }

    public String getTitle() {
        return title;
    }

    public String getContent() {
        return content;
    }

    public Integer getAmount() {
        return amount;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public RequestStatus getStatus() {
        return status;
    }

    public LocalDateTime getAppliedAt() {
        return appliedAt;
    }

    public Employee getApprover() {
        return approver;
    }

    public LocalDateTime getDecidedAt() {
        return decidedAt;
    }

    public String getDecisionComment() {
        return decisionComment;
    }
}
