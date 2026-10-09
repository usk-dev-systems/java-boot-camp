package com.example.shinsei.config;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.shinsei.controller.DepartmentController;
import com.example.shinsei.controller.EmployeeController;
import com.example.shinsei.controller.ReportController;
import com.example.shinsei.dto.DepartmentResponse;
import com.example.shinsei.dto.PageResponse;
import com.example.shinsei.entity.Role;
import com.example.shinsei.security.JsonAuthenticationHandlers;
import com.example.shinsei.security.LoginUser;
import com.example.shinsei.service.DepartmentService;
import com.example.shinsei.service.EmployeeService;
import com.example.shinsei.service.ReportService;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

/*
 * URL ごとの制限（SecurityConfig）のテスト。04-business-rules.md R-51・R-52 と 06-architecture.md §5。
 * Service はすべて Mock にして、「その URL に、その立場の人が入れるか」だけを確かめる。
 */
@WebMvcTest(controllers = {EmployeeController.class, DepartmentController.class, ReportController.class})
@Import({SecurityConfig.class, JsonAuthenticationHandlers.class})
class SecurityConfigTest {

    private static final LoginUser ADMIN = new LoginUser(1L, "yamada@example.com", "hash", "山田 太郎", Role.ADMIN, 1L);
    private static final LoginUser MANAGER = new LoginUser(2L, "sato@example.com", "hash", "佐藤 花子", Role.MANAGER, 2L);
    private static final LoginUser EMPLOYEE = new LoginUser(3L, "suzuki@example.com", "hash", "鈴木 一郎", Role.EMPLOYEE, 2L);

    private static final String DEPARTMENT_JSON = "{\"code\": \"D05\", \"name\": \"総務部\"}";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private EmployeeService employeeService;

    @MockitoBean
    private DepartmentService departmentService;

    @MockitoBean
    private ReportService reportService;

    @Test
    @DisplayName("ログインしていなければ、API は 401")
    void notLoggedIn() throws Exception {
        mockMvc.perform(get("/api/employees")).andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("R-51：一般社員も、一覧は見られる")
    void employee_canRead() throws Exception {
        when(employeeService.findAll(any(), any())).thenReturn(new PageResponse<>(List.of(), 0, 20, 0, 0));

        mockMvc.perform(get("/api/employees").with(user(EMPLOYEE))).andExpect(status().isOk());
    }

    @Test
    @DisplayName("R-52：一般社員は、部署を登録できない（403）")
    void employee_cannotCreateDepartment() throws Exception {
        mockMvc.perform(post("/api/departments").with(user(EMPLOYEE)).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content(DEPARTMENT_JSON))
                .andExpect(status().isForbidden());
        verify(departmentService, never()).create(any());
    }

    @Test
    @DisplayName("R-52：上長も、部署を削除できない（403）")
    void manager_cannotDeleteDepartment() throws Exception {
        mockMvc.perform(delete("/api/departments/4").with(user(MANAGER)).with(csrf()))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("R-52：管理者は、部署を登録できる（201）")
    void admin_canCreateDepartment() throws Exception {
        when(departmentService.create(any())).thenReturn(new DepartmentResponse(5L, "D05", "総務部", null));

        mockMvc.perform(post("/api/departments").with(user(ADMIN)).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content(DEPARTMENT_JSON))
                .andExpect(status().isCreated());
    }

    @Test
    @DisplayName("経費集計は管理者だけ（上長は 403、管理者は 200）")
    void report_adminOnly() throws Exception {
        when(reportService.summarizeExpenses(any())).thenReturn(List.of());

        mockMvc.perform(get("/api/reports/monthly-expenses").param("month", "2026-11").with(user(MANAGER)))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/reports/monthly-expenses").param("month", "2026-11").with(user(ADMIN)))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("ログアウトは 204")
    void logout() throws Exception {
        mockMvc.perform(post("/api/logout").with(user(EMPLOYEE)).with(csrf()))
                .andExpect(status().isNoContent());
    }
}
