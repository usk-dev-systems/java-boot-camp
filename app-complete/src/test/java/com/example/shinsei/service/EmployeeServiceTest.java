package com.example.shinsei.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.shinsei.dto.EmployeeForm;
import com.example.shinsei.dto.EmployeeResponse;
import com.example.shinsei.entity.Department;
import com.example.shinsei.entity.Employee;
import com.example.shinsei.entity.Role;
import com.example.shinsei.exception.ConflictException;
import com.example.shinsei.exception.ResourceNotFoundException;
import com.example.shinsei.repository.DepartmentRepository;
import com.example.shinsei.repository.EmployeeRepository;
import java.time.LocalDate;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

/*
 * EmployeeService のテスト（Ch8 で最初に読むお手本）。
 *
 * - DB には接続しない。Repository は Mockito の「Mock（偽物）」に置き換え、決めた値を返させる
 * - テストしたいのは Service の業務ルールだけ（重複チェック、存在チェック、パスワードのハッシュ化など）
 * - 1つのテストは「準備 → 実行 → 確認」の3段で書く
 */
@ExtendWith(MockitoExtension.class)
class EmployeeServiceTest {

    @Mock
    private EmployeeRepository employeeRepository;

    @Mock
    private DepartmentRepository departmentRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    // 上の3つの Mock を、コンストラクタに渡して EmployeeService を作る
    @InjectMocks
    private EmployeeService employeeService;

    @Test
    @DisplayName("findById：社員がいれば、その社員の情報を返す")
    void findById_found() {
        // 準備
        Employee yamada = employee(1L, "E001", "山田 太郎", department(1L, "D01", "人事部"));
        when(employeeRepository.findWithDepartmentById(1L)).thenReturn(Optional.of(yamada));

        // 実行
        EmployeeResponse response = employeeService.findById(1L);

        // 確認
        assertThat(response.getEmployeeCode()).isEqualTo("E001");
        assertThat(response.getName()).isEqualTo("山田 太郎");
        assertThat(response.getDepartmentName()).isEqualTo("人事部");
    }

    @Test
    @DisplayName("findById：社員がいなければ、ResourceNotFoundException を投げる")
    void findById_notFound() {
        when(employeeRepository.findWithDepartmentById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> employeeService.findById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("社員（ID: 99）が見つかりません");
    }

    @Test
    @DisplayName("create：パスワードをハッシュ化してから保存する")
    void create_success() {
        // 準備
        EmployeeForm form = form("E028", "arai@example.com", 2L);
        when(employeeRepository.existsByEmployeeCode("E028")).thenReturn(false);
        when(employeeRepository.existsByEmail("arai@example.com")).thenReturn(false);
        when(departmentRepository.findById(2L)).thenReturn(Optional.of(department(2L, "D02", "開発部")));
        when(passwordEncoder.encode("password123")).thenReturn("ハッシュ化された値");

        // 実行
        EmployeeResponse response = employeeService.create(form);

        // 確認：save に渡された社員を取り出して、中身を確かめる
        ArgumentCaptor<Employee> saved = ArgumentCaptor.forClass(Employee.class);
        verify(employeeRepository).save(saved.capture());
        assertThat(saved.getValue().getPasswordHash()).isEqualTo("ハッシュ化された値");
        assertThat(saved.getValue().getDepartment().getName()).isEqualTo("開発部");
        assertThat(response.getEmployeeCode()).isEqualTo("E028");
    }

    @Test
    @DisplayName("create：社員番号が重複していれば ConflictException を投げ、保存しない")
    void create_duplicateEmployeeCode() {
        when(employeeRepository.existsByEmployeeCode("E001")).thenReturn(true);

        assertThatThrownBy(() -> employeeService.create(form("E001", "new@example.com", 1L)))
                .isInstanceOf(ConflictException.class)
                .hasMessage("社員番号 E001 はすでに使われています");
        verify(employeeRepository, never()).save(any());
    }

    @Test
    @DisplayName("create：メールアドレスが重複していれば ConflictException を投げ、保存しない")
    void create_duplicateEmail() {
        when(employeeRepository.existsByEmployeeCode("E028")).thenReturn(false);
        when(employeeRepository.existsByEmail("sato@example.com")).thenReturn(true);

        assertThatThrownBy(() -> employeeService.create(form("E028", "sato@example.com", 1L)))
                .isInstanceOf(ConflictException.class)
                .hasMessage("メールアドレス sato@example.com はすでに使われています");
        verify(employeeRepository, never()).save(any());
    }

    @Test
    @DisplayName("create：部署がなければ ResourceNotFoundException を投げ、保存しない")
    void create_departmentNotFound() {
        when(employeeRepository.existsByEmployeeCode("E028")).thenReturn(false);
        when(employeeRepository.existsByEmail("arai@example.com")).thenReturn(false);
        when(departmentRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> employeeService.create(form("E028", "arai@example.com", 99L)))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("部署（ID: 99）が見つかりません");
        verify(employeeRepository, never()).save(any());
    }

    // ---------- テスト用のデータを作る道具 ----------

    private static Department department(Long id, String code, String name) {
        Department department = new Department(code, name, null);
        // ID は DB が振る値なので setter がない。テストでは ReflectionTestUtils で直接入れる
        ReflectionTestUtils.setField(department, "id", id);
        return department;
    }

    private static Employee employee(Long id, String code, String name, Department department) {
        Employee employee = new Employee(code, name, code.toLowerCase() + "@example.com", "hash", Role.EMPLOYEE, department,
                LocalDate.of(2020, 4, 1));
        ReflectionTestUtils.setField(employee, "id", id);
        return employee;
    }

    private static EmployeeForm form(String employeeCode, String email, Long departmentId) {
        EmployeeForm form = new EmployeeForm();
        form.setEmployeeCode(employeeCode);
        form.setName("新井 未来");
        form.setEmail(email);
        form.setPassword("password123");
        form.setRole(Role.EMPLOYEE);
        form.setDepartmentId(departmentId);
        form.setHiredOn(LocalDate.of(2026, 10, 1));
        return form;
    }
}
