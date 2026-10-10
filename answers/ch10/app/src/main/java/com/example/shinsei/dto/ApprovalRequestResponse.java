package com.example.shinsei.dto;

import com.example.shinsei.entity.ApprovalRequest;
import com.example.shinsei.entity.RequestStatus;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class ApprovalRequestResponse {

    private final Long id;
    private final Long applicantId;
    private final String applicantName;
    private final String departmentName;
    private final String requestTypeCode;
    private final String requestTypeName;
    private final String title;
    private final String content;
    private final Integer amount;
    private final LocalDate startDate;
    private final LocalDate endDate;
    private final RequestStatus status;
    private final String statusLabel;
    private final LocalDateTime appliedAt;
    private final String approverName;
    private final LocalDateTime decidedAt;
    private final String decisionComment;

    private ApprovalRequestResponse(ApprovalRequest request) {
        this.id = request.getId();
        this.applicantId = request.getApplicant().getId();
        this.applicantName = request.getApplicant().getName();
        this.departmentName = request.getApplicant().getDepartment().getName();
        this.requestTypeCode = request.getRequestType().getCode();
        this.requestTypeName = request.getRequestType().getName();
        this.title = request.getTitle();
        this.content = request.getContent();
        this.amount = request.getAmount();
        this.startDate = request.getStartDate();
        this.endDate = request.getEndDate();
        this.status = request.getStatus();
        this.statusLabel = request.getStatus().getLabel();
        this.appliedAt = request.getAppliedAt();
        this.approverName = request.getApprover() == null ? null : request.getApprover().getName();
        this.decidedAt = request.getDecidedAt();
        this.decisionComment = request.getDecisionComment();
    }

    public static ApprovalRequestResponse from(ApprovalRequest request) {
        return new ApprovalRequestResponse(request);
    }

    public Long getId() {
        return id;
    }

    public Long getApplicantId() {
        return applicantId;
    }

    public String getApplicantName() {
        return applicantName;
    }

    public String getDepartmentName() {
        return departmentName;
    }

    public String getRequestTypeCode() {
        return requestTypeCode;
    }

    public String getRequestTypeName() {
        return requestTypeName;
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

    public String getStatusLabel() {
        return statusLabel;
    }

    public LocalDateTime getAppliedAt() {
        return appliedAt;
    }

    public String getApproverName() {
        return approverName;
    }

    public LocalDateTime getDecidedAt() {
        return decidedAt;
    }

    public String getDecisionComment() {
        return decisionComment;
    }
}
