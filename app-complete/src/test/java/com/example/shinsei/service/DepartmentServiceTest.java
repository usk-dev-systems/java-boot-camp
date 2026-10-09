package com.example.shinsei.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.shinsei.dto.DepartmentForm;
import com.example.shinsei.dto.DepartmentResponse;
import com.example.shinsei.entity.Department;
import com.example.shinsei.exception.ConflictException;
import com.example.shinsei.exception.ResourceNotFoundException;
import com.example.shinsei.repository.DepartmentRepository;
import com.example.shinsei.repository.EmployeeRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

// DepartmentService のテスト（Ch8 の課題 F10 の模範解答。EmployeeServiceTest と同じ形で書いている）
@ExtendWith(MockitoExtension.class)
class DepartmentServiceTest {

    @Mock
    private DepartmentRepository departmentRepository;

    @Mock
    private EmployeeRepository employeeRepository;

    @InjectMocks
    private DepartmentService departmentService;

    @Test
    @DisplayName("findAll：部署コード順の一覧を返す")
    void findAll() {
        when(departmentRepository.findAllByOrderByCodeAsc())
                .thenReturn(List.of(department(1L, "D01", "人事部"), department(2L, "D02", "開発部")));

        List<DepartmentResponse> result = departmentService.findAll();

        assertThat(result).extracting(DepartmentResponse::getCode).containsExactly("D01", "D02");
    }

    @Test
    @DisplayName("findById：部署がなければ ResourceNotFoundException")
    void findById_notFound() {
        when(departmentRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> departmentService.findById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("部署（ID: 99）が見つかりません");
    }

    @Test
    @DisplayName("create：部署コードが重複していなければ保存する。空の内線番号は null にする")
    void create_success() {
        when(departmentRepository.existsByCode("D05")).thenReturn(false);

        DepartmentResponse result = departmentService.create(form("D05", "総務部", ""));

        verify(departmentRepository).save(any(Department.class));
        assertThat(result.getName()).isEqualTo("総務部");
        assertThat(result.getExtension()).isNull();
    }

    @Test
    @DisplayName("create：部署コードが重複していれば ConflictException（R-13）")
    void create_duplicate() {
        when(departmentRepository.existsByCode("D01")).thenReturn(true);

        assertThatThrownBy(() -> departmentService.create(form("D01", "人事二部", null)))
                .isInstanceOf(ConflictException.class)
                .hasMessage("部署コード D01 はすでに使われています");
        verify(departmentRepository, never()).save(any());
    }

    @Test
    @DisplayName("update：自分以外に同じ部署コードがなければ、値を書き換える")
    void update_success() {
        Department hr = department(1L, "D01", "人事部");
        when(departmentRepository.findById(1L)).thenReturn(Optional.of(hr));
        when(departmentRepository.existsByCodeAndIdNot("D01", 1L)).thenReturn(false);

        departmentService.update(1L, form("D01", "人事総務部", "1001"));

        assertThat(hr.getName()).isEqualTo("人事総務部");
        assertThat(hr.getExtension()).isEqualTo("1001");
    }

    @Test
    @DisplayName("update：自分以外に同じ部署コードがあれば ConflictException")
    void update_duplicate() {
        when(departmentRepository.findById(1L)).thenReturn(Optional.of(department(1L, "D01", "人事部")));
        when(departmentRepository.existsByCodeAndIdNot("D02", 1L)).thenReturn(true);

        assertThatThrownBy(() -> departmentService.update(1L, form("D02", "人事部", null)))
                .isInstanceOf(ConflictException.class);
    }

    @Test
    @DisplayName("delete：所属する社員がいなければ削除する")
    void delete_success() {
        Department accounting = department(4L, "D04", "経理部");
        when(departmentRepository.findById(4L)).thenReturn(Optional.of(accounting));
        when(employeeRepository.existsByDepartmentId(4L)).thenReturn(false);

        departmentService.delete(4L);

        verify(departmentRepository).delete(accounting);
    }

    @Test
    @DisplayName("delete：所属する社員がいれば ConflictException を投げ、削除しない（R-14）")
    void delete_hasEmployees() {
        when(departmentRepository.findById(1L)).thenReturn(Optional.of(department(1L, "D01", "人事部")));
        when(employeeRepository.existsByDepartmentId(1L)).thenReturn(true);

        assertThatThrownBy(() -> departmentService.delete(1L))
                .isInstanceOf(ConflictException.class)
                .hasMessage("所属する社員がいるため削除できません");
        verify(departmentRepository, never()).delete(any());
    }

    private static Department department(Long id, String code, String name) {
        Department department = new Department(code, name, null);
        ReflectionTestUtils.setField(department, "id", id);
        return department;
    }

    private static DepartmentForm form(String code, String name, String extension) {
        DepartmentForm form = new DepartmentForm();
        form.setCode(code);
        form.setName(name);
        form.setExtension(extension);
        return form;
    }
}
