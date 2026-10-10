package com.example.shinsei.dto;

import com.example.shinsei.entity.ApprovalHistory;
import com.example.shinsei.entity.HistoryAction;
import java.time.LocalDateTime;

public class ApprovalHistoryResponse {

    private final LocalDateTime actedAt;
    private final String actorName;
    private final HistoryAction action;
    private final String actionLabel;
    private final String comment;

    public ApprovalHistoryResponse(LocalDateTime actedAt, String actorName, HistoryAction action, String comment) {
        this.actedAt = actedAt;
        this.actorName = actorName;
        this.action = action;
        this.actionLabel = action.getLabel();
        this.comment = comment;
    }

    public static ApprovalHistoryResponse from(ApprovalHistory history) {
        return new ApprovalHistoryResponse(history.getActedAt(), history.getActor().getName(), history.getAction(),
                history.getComment());
    }

    public LocalDateTime getActedAt() {
        return actedAt;
    }

    public String getActorName() {
        return actorName;
    }

    public HistoryAction getAction() {
        return action;
    }

    public String getActionLabel() {
        return actionLabel;
    }

    public String getComment() {
        return comment;
    }
}
