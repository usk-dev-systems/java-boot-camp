package com.example.shinsei.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.shinsei.dto.EmployeeResponse;
import com.example.shinsei.dto.PageResponse;
import com.example.shinsei.entity.Role;
import com.example.shinsei.exception.ConflictException;
import com.example.shinsei.exception.ResourceNotFoundException;
import com.example.shinsei.service.EmployeeService;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

/*
 * EmployeeController のテスト（Ch8 で読むお手本）。
 *
 * - @WebMvcTest は、Controller と共通の例外処理（GlobalExceptionHandler）だけを動かす。DB には接続しない
 * - Service は @MockitoBean で Mock に置き換える
 * - MockMvc で「HTTP のリクエストを送ったつもり」になり、ステータスコードと JSON を確かめる
 * - addFilters = false：ログインのチェック（Spring Security）を外して、Controller の動きだけを確かめる。
 *   ログインと権限のテストは SecurityConfigTest で別に行う
 */
@WebMvcTest(EmployeeController.class)
@AutoConfigureMockMvc(addFilters = false)
class EmployeeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private EmployeeService employeeService;

    @Test
    @DisplayName("GET /api/employees?name=山：氏名で絞り込んだ社員の一覧を、ページングの形の JSON で返す")
    void list() throws Exception {
        // 準備
        PageResponse<EmployeeResponse> page = new PageResponse<>(List.of(yamada()), 0, 20, 1, 1);
        when(employeeService.findAll(eq("山"), any(Pageable.class))).thenReturn(page);

        // 実行と確認
        mockMvc.perform(get("/api/employees").param("name", "山"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].employeeCode").value("E001"))
                .andExpect(jsonPath("$.content[0].departmentName").value("人事部"))
                .andExpect(jsonPath("$.totalElements").value(1));
    }

    @Test
    @DisplayName("GET /api/employees/{id}：社員がいれば 200 とその社員")
    void detail_found() throws Exception {
        when(employeeService.findById(1L)).thenReturn(yamada());

        mockMvc.perform(get("/api/employees/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("山田 太郎"))
                // パスワード（ハッシュ値も）は JSON に含まれない
                .andExpect(jsonPath("$.password").doesNotExist())
                .andExpect(jsonPath("$.passwordHash").doesNotExist());
    }

    @Test
    @DisplayName("GET /api/employees/{id}：社員がいなければ 404 とメッセージ")
    void detail_notFound() throws Exception {
        when(employeeService.findById(99L)).thenThrow(new ResourceNotFoundException("社員（ID: 99）が見つかりません"));

        mockMvc.perform(get("/api/employees/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("社員（ID: 99）が見つかりません"));
    }

    @Test
    @DisplayName("POST /api/employees：正しい入力なら 201 と登録した社員")
    void create_success() throws Exception {
        when(employeeService.create(any())).thenReturn(yamada());

        mockMvc.perform(post("/api/employees").contentType(MediaType.APPLICATION_JSON).content(validJson()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.employeeCode").value("E001"));
    }

    @Test
    @DisplayName("POST /api/employees：入力チェックに違反すれば 400 と、項目ごとのメッセージ。Service は呼ばれない")
    void create_invalid() throws Exception {
        String json = """
                {"employeeCode": "", "name": "", "email": "bad", "password": "short",
                 "role": "EMPLOYEE", "departmentId": 1, "hiredOn": "2026-10-01"}
                """;

        mockMvc.perform(post("/api/employees").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.length()").value(4))
                .andExpect(jsonPath("$.fieldErrors[?(@.field == 'employeeCode')].message").value("社員番号を入力してください"))
                .andExpect(jsonPath("$.fieldErrors[?(@.field == 'name')].message").value("氏名を入力してください"))
                .andExpect(jsonPath("$.fieldErrors[?(@.field == 'email')].message").value("メールアドレスの形式で入力してください"));
        verify(employeeService, never()).create(any());
    }

    @Test
    @DisplayName("POST /api/employees：重複していれば 409 とメッセージ")
    void create_conflict() throws Exception {
        when(employeeService.create(any())).thenThrow(new ConflictException("社員番号 E001 はすでに使われています"));

        mockMvc.perform(post("/api/employees").contentType(MediaType.APPLICATION_JSON).content(validJson()))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("社員番号 E001 はすでに使われています"));
    }

    @Test
    @DisplayName("POST /api/employees：Content-Type を付けずに送れば 415 とメッセージ。Service は呼ばれない")
    void create_withoutContentType() throws Exception {
        mockMvc.perform(post("/api/employees").content(validJson()))
                .andExpect(status().isUnsupportedMediaType())
                .andExpect(jsonPath("$.message").value("Content-Type に application/json を指定してください"));
        verify(employeeService, never()).create(any());
    }

    private static EmployeeResponse yamada() {
        return new EmployeeResponse(1L, "E001", "山田 太郎", "yamada@example.com", Role.ADMIN, 1L, "人事部",
                LocalDate.of(2019, 4, 1));
    }

    private static String validJson() {
        return """
                {"employeeCode": "E001", "name": "山田 太郎", "email": "yamada@example.com", "password": "password123",
                 "role": "ADMIN", "departmentId": 1, "hiredOn": "2019-04-01"}
                """;
    }
}
