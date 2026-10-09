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
import java.time.LocalDateTime;

@Entity
@Table(name = "approval_histories")
public class ApprovalHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "approval_request_id")
    private ApprovalRequest approvalRequest;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "actor_id")
    private Employee actor;

    @Enumerated(EnumType.STRING)
    private HistoryAction action;

    private String comment;

    private LocalDateTime actedAt;

    protected ApprovalHistory() {
    }

    public ApprovalHistory(ApprovalRequest approvalRequest, Employee actor, HistoryAction action, String comment,
            LocalDateTime actedAt) {
        this.approvalRequest = approvalRequest;
        this.actor = actor;
        this.action = action;
        this.comment = comment;
        this.actedAt = actedAt;
    }

    public Long getId() {
        return id;
    }

    public ApprovalRequest getApprovalRequest() {
        return approvalRequest;
    }

    public Employee getActor() {
        return actor;
    }

    public HistoryAction getAction() {
        return action;
    }

    public String getComment() {
        return comment;
    }

    public LocalDateTime getActedAt() {
        return actedAt;
    }
}
