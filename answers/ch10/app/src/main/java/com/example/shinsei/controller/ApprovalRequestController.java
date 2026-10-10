package com.example.shinsei.controller;

import com.example.shinsei.dto.ApprovalHistoryResponse;
import com.example.shinsei.dto.ApprovalRequestForm;
import com.example.shinsei.dto.ApprovalRequestResponse;
import com.example.shinsei.dto.DecisionForm;
import com.example.shinsei.dto.PageResponse;
import com.example.shinsei.entity.RequestStatus;
import com.example.shinsei.security.LoginUser;
import com.example.shinsei.service.ApprovalRequestService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/approval-requests")
public class ApprovalRequestController {

    private final ApprovalRequestService approvalRequestService;

    public ApprovalRequestController(ApprovalRequestService approvalRequestService) {
        this.approvalRequestService = approvalRequestService;
    }

    // @AuthenticationPrincipal で、ログイン中の社員（LoginUser）を受け取る
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApprovalRequestResponse apply(@Valid @RequestBody ApprovalRequestForm form,
            @AuthenticationPrincipal LoginUser loginUser) {
        return approvalRequestService.apply(form, loginUser);
    }

    @GetMapping("/mine")
    public PageResponse<ApprovalRequestResponse> mine(@RequestParam(required = false) RequestStatus status,
            @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size,
            @AuthenticationPrincipal LoginUser loginUser) {
        return approvalRequestService.findMine(loginUser, status, Paging.of(page, size));
    }

    @GetMapping("/pending")
    public PageResponse<ApprovalRequestResponse> pending(@RequestParam(required = false) String requestTypeCode,
            @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size,
            @AuthenticationPrincipal LoginUser loginUser) {
        return approvalRequestService.findPending(loginUser, requestTypeCode, Paging.of(page, size));
    }

    @GetMapping("/{id}")
    public ApprovalRequestResponse detail(@PathVariable Long id, @AuthenticationPrincipal LoginUser loginUser) {
        return approvalRequestService.findById(id, loginUser);
    }

    @PostMapping("/{id}/approve")
    public ApprovalRequestResponse approve(@PathVariable Long id, @Valid @RequestBody DecisionForm form,
            @AuthenticationPrincipal LoginUser loginUser) {
        return approvalRequestService.approve(id, form, loginUser);
    }

    @PostMapping("/{id}/reject")
    public ApprovalRequestResponse reject(@PathVariable Long id, @Valid @RequestBody DecisionForm form,
            @AuthenticationPrincipal LoginUser loginUser) {
        return approvalRequestService.reject(id, form, loginUser);
    }

    @PostMapping("/{id}/withdraw")
    public ApprovalRequestResponse withdraw(@PathVariable Long id, @AuthenticationPrincipal LoginUser loginUser) {
        return approvalRequestService.withdraw(id, loginUser);
    }

    @GetMapping("/{id}/histories")
    public List<ApprovalHistoryResponse> histories(@PathVariable Long id, @AuthenticationPrincipal LoginUser loginUser) {
        return approvalRequestService.findHistories(id, loginUser);
    }
}
