package com.example.shinsei.dto;

// 部署別の経費の合計。ApprovalRequestRepository の JPQL（SELECT new ...）から直接作られる
public class MonthlyExpenseResponse {

    private final String departmentName;
    private final long count;
    private final long totalAmount;

    public MonthlyExpenseResponse(String departmentName, Long count, Long totalAmount) {
        this.departmentName = departmentName;
        this.count = count;
        this.totalAmount = totalAmount;
    }

    public String getDepartmentName() {
        return departmentName;
    }

    public long getCount() {
        return count;
    }

    public long getTotalAmount() {
        return totalAmount;
    }
}
