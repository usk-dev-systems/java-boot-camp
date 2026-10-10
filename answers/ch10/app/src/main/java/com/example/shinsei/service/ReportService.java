package com.example.shinsei.service;

import com.example.shinsei.dto.MonthlyExpenseResponse;
import com.example.shinsei.repository.ApprovalRequestRepository;
import java.time.YearMonth;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class ReportService {

    private final ApprovalRequestRepository approvalRequestRepository;

    public ReportService(ApprovalRequestRepository approvalRequestRepository) {
        this.approvalRequestRepository = approvalRequestRepository;
    }

    // 指定した月に申請され、承認された経費を、部署ごとに集計する（R-70）
    public List<MonthlyExpenseResponse> summarizeExpenses(YearMonth month) {
        return approvalRequestRepository.summarizeExpenses(month.atDay(1).atStartOfDay(),
                month.plusMonths(1).atDay(1).atStartOfDay());
    }
}
