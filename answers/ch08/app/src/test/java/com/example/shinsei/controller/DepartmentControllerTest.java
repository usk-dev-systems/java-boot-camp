package com.example.shinsei.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.shinsei.dto.DepartmentResponse;
import com.example.shinsei.exception.ConflictException;
import com.example.shinsei.exception.ResourceNotFoundException;
import com.example.shinsei.service.DepartmentService;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

// DepartmentController のテスト（ch08-04 の模範解答。EmployeeControllerTest と同じ形で書いている）
@WebMvcTest(DepartmentController.class)
@AutoConfigureMockMvc(addFilters = false)
class DepartmentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private DepartmentService departmentService;

    @Test
    @DisplayName("GET /api/departments：部署の一覧を返す")
    void list() throws Exception {
        when(departmentService.findAll()).thenReturn(List.of(new DepartmentResponse(1L, "D01", "人事部", "1001")));

        mockMvc.perform(get("/api/departments"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].code").value("D01"))
                .andExpect(jsonPath("$[0].extension").value("1001"));
    }

    @Test
    @DisplayName("GET /api/departments/{id}：部署がなければ 404 とメッセージ")
    void detail_notFound() throws Exception {
        when(departmentService.findById(99L)).thenThrow(new ResourceNotFoundException("部署（ID: 99）が見つかりません"));

        mockMvc.perform(get("/api/departments/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("部署（ID: 99）が見つかりません"));
    }

    @Test
    @DisplayName("POST /api/departments：正しい入力なら 201")
    void create_success() throws Exception {
        when(departmentService.create(any())).thenReturn(new DepartmentResponse(5L, "D05", "総務部", null));

        mockMvc.perform(post("/api/departments").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"code\": \"D05\", \"name\": \"総務部\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(5));
    }

    @Test
    @DisplayName("POST /api/departments：空の部署名と4桁でない内線番号は 400（R-11・R-12）")
    void create_invalid() throws Exception {
        mockMvc.perform(post("/api/departments").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"code\": \"D05\", \"name\": \"\", \"extension\": \"12\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors[?(@.field == 'name')].message").value("部署名を入力してください"))
                .andExpect(jsonPath("$.fieldErrors[?(@.field == 'extension')].message").value("内線番号は数字4桁で入力してください"));
        verify(departmentService, never()).create(any());
    }

    // 同じ確かめ方を、入力だけ変えて3回行う（@ParameterizedTest）。どれも、部署コードのメッセージが1つだけ出る
    @ParameterizedTest
    @ValueSource(strings = {"D-1", "総務", "ABCDEFGHIJK"})
    @DisplayName("POST /api/departments：部署コードが10文字以内の英数字でなければ 400（R-10）")
    void create_invalidCode(String code) throws Exception {
        mockMvc.perform(post("/api/departments").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"code\": \"" + code + "\", \"name\": \"総務部\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.length()").value(1))
                .andExpect(jsonPath("$.fieldErrors[0].message").value("部署コードは10文字以内の英数字で入力してください"));
        verify(departmentService, never()).create(any());
    }

    @Test
    @DisplayName("POST /api/departments/{id}/update：更新は POST で受け付ける")
    void update() throws Exception {
        when(departmentService.update(eq(1L), any())).thenReturn(new DepartmentResponse(1L, "D01", "人事総務部", null));

        mockMvc.perform(post("/api/departments/1/update").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"code\": \"D01\", \"name\": \"人事総務部\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("人事総務部"));
    }

    @Test
    @DisplayName("DELETE /api/departments/{id}：削除できれば 204")
    void delete_success() throws Exception {
        mockMvc.perform(delete("/api/departments/4"))
                .andExpect(status().isNoContent());
        verify(departmentService).delete(4L);
    }

    @Test
    @DisplayName("DELETE /api/departments/{id}：社員がいれば 409 とメッセージ")
    void delete_conflict() throws Exception {
        doThrow(new ConflictException("所属する社員がいるため削除できません")).when(departmentService).delete(1L);

        mockMvc.perform(delete("/api/departments/1"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("所属する社員がいるため削除できません"));
    }
}
