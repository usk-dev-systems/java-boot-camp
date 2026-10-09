package com.example.shinsei.controller;

import com.example.shinsei.dto.MonthlyExpenseResponse;
import com.example.shinsei.service.ReportService;
import java.time.YearMonth;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/reports")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    // 例：/api/reports/monthly-expenses?month=2026-11
    @GetMapping("/monthly-expenses")
    public List<MonthlyExpenseResponse> monthlyExpenses(@RequestParam @DateTimeFormat(pattern = "yyyy-MM") YearMonth month) {
        return reportService.summarizeExpenses(month);
    }
}
