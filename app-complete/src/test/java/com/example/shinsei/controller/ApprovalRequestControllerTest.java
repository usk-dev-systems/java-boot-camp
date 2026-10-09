package com.example.shinsei.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.shinsei.config.SecurityConfig;
import com.example.shinsei.dto.ApprovalRequestResponse;
import com.example.shinsei.entity.ApprovalRequest;
import com.example.shinsei.entity.Department;
import com.example.shinsei.entity.Employee;
import com.example.shinsei.entity.RequestType;
import com.example.shinsei.entity.Role;
import com.example.shinsei.exception.InputValidationException;
import com.example.shinsei.security.JsonAuthenticationHandlers;
import com.example.shinsei.security.LoginUser;
import com.example.shinsei.service.ApprovalRequestService;
import com.example.shinsei.service.EmployeeService;
import java.time.LocalDate;
import java.time.LocalDateTime;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;

/*
 * ApprovalRequestController のテスト（Ch10 の課題 F17 の模範解答）。
 * 申請の API はログイン中の社員（@AuthenticationPrincipal）を使うので、EmployeeControllerTest と違って
 * Spring Security を外さずに読み込み、user(...) でログイン中の社員を、csrf() で CSRF トークンを付けて送る。
 */
@WebMvcTest(ApprovalRequestController.class)
@Import({SecurityConfig.class, JsonAuthenticationHandlers.class})
class ApprovalRequestControllerTest {

    private static final LoginUser SUZUKI = new LoginUser(3L, "suzuki@example.com", "hash", "鈴木 一郎", Role.EMPLOYEE, 2L);
    private static final LoginUser SATO = new LoginUser(2L, "sato@example.com", "hash", "佐藤 花子", Role.MANAGER, 2L);

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ApprovalRequestService approvalRequestService;

    // JsonAuthenticationHandlers（ログイン成功時に社員を返す部品）が使うので、Mock を用意しておく
    @MockitoBean
    private EmployeeService employeeService;

    @Test
    @DisplayName("POST /api/approval-requests：ログイン中の社員として申請でき、201")
    void apply_success() throws Exception {
        when(approvalRequestService.apply(any(), any())).thenReturn(sampleResponse());

        mockMvc.perform(post("/api/approval-requests").with(user(SUZUKI)).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"requestTypeId\": 1, \"title\": \"客先訪問の交通費\", \"amount\": 3200}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.statusLabel").value("申請中"));

        // Service に、ログイン中の社員（鈴木）が渡されていること
        ArgumentCaptor<LoginUser> loginUser = ArgumentCaptor.forClass(LoginUser.class);
        verify(approvalRequestService).apply(any(), loginUser.capture());
        assertThat(loginUser.getValue().getId()).isEqualTo(3L);
    }

    @Test
    @DisplayName("POST /api/approval-requests：件名が空なら 400（R-31）")
    void apply_invalid() throws Exception {
        mockMvc.perform(post("/api/approval-requests").with(user(SUZUKI)).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"requestTypeId\": 1, \"title\": \"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors[0].field").value("title"));
        verify(approvalRequestService, never()).apply(any(), any());
    }

    @Test
    @DisplayName("ログインしていなければ 401")
    void apply_notLoggedIn() throws Exception {
        mockMvc.perform(post("/api/approval-requests").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("ログインしてください"));
    }

    @Test
    @DisplayName("CSRF トークンがなければ 403")
    void apply_withoutCsrf() throws Exception {
        mockMvc.perform(post("/api/approval-requests").with(user(SUZUKI))
                        .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isForbidden());
        verify(approvalRequestService, never()).apply(any(), any());
    }

    @Test
    @DisplayName("POST /{id}/approve：Service が権限なしと判断したら 403 とメッセージ")
    void approve_forbidden() throws Exception {
        when(approvalRequestService.approve(eq(1L), any(), any()))
                .thenThrow(new AccessDeniedException("この申請を承認する権限がありません"));

        mockMvc.perform(post("/api/approval-requests/1/approve").with(user(SATO)).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value("この申請を承認する権限がありません"));
    }

    @Test
    @DisplayName("POST /{id}/reject：理由がないと Service が判断したら 400 と項目 comment")
    void reject_withoutComment() throws Exception {
        when(approvalRequestService.reject(eq(1L), any(), any()))
                .thenThrow(new InputValidationException("comment", "却下の理由を入力してください"));

        mockMvc.perform(post("/api/approval-requests/1/reject").with(user(SATO)).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"comment\": \"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors[0].field").value("comment"))
                .andExpect(jsonPath("$.fieldErrors[0].message").value("却下の理由を入力してください"));
    }

    @Test
    @DisplayName("GET /pending：一般社員は URL の制限で 403。Service は呼ばれない")
    void pending_employee() throws Exception {
        mockMvc.perform(get("/api/approval-requests/pending").with(user(SUZUKI)))
                .andExpect(status().isForbidden());
        verify(approvalRequestService, never()).findPending(any(), any(), any());
    }

    private static ApprovalRequestResponse sampleResponse() {
        Department dev = new Department("D02", "開発部", null);
        ReflectionTestUtils.setField(dev, "id", 2L);
        Employee suzuki = new Employee("E003", "鈴木 一郎", "suzuki@example.com", "hash", Role.EMPLOYEE, dev,
                LocalDate.of(2021, 10, 1));
        ReflectionTestUtils.setField(suzuki, "id", 3L);
        RequestType expense = new RequestType("EXPENSE", "経費精算", true, false);
        ApprovalRequest request = new ApprovalRequest(suzuki, expense, "客先訪問の交通費", null, 3200, null, null,
                LocalDateTime.of(2026, 12, 1, 10, 0));
        ReflectionTestUtils.setField(request, "id", 1L);
        return ApprovalRequestResponse.from(request);
    }
}
