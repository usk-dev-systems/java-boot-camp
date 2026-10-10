package com.example.shinsei.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

/*
 * 申請するときの入力。
 * 種別によって変わらないルール（R-30〜R-32）はアノテーションで、
 * 種別によって変わるルール（金額・期間の R-33・R-34）は ApprovalRequestService の中でチェックする。
 */
public class ApprovalRequestForm {

    @NotNull(message = "申請種別を選択してください")
    private Long requestTypeId;

    @NotBlank(message = "件名を入力してください")
    @Size(max = 100, message = "件名は100文字以内で入力してください")
    private String title;

    @Size(max = 1000, message = "内容は1000文字以内で入力してください")
    private String content;

    private Integer amount;

    private LocalDate startDate;

    private LocalDate endDate;

    public Long getRequestTypeId() {
        return requestTypeId;
    }

    public void setRequestTypeId(Long requestTypeId) {
        this.requestTypeId = requestTypeId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public Integer getAmount() {
        return amount;
    }

    public void setAmount(Integer amount) {
        this.amount = amount;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }
}
