package com.example.shinsei.service;

import com.example.shinsei.dto.EmployeeForm;
import com.example.shinsei.dto.EmployeeResponse;
import com.example.shinsei.dto.PageResponse;
import com.example.shinsei.entity.Department;
import com.example.shinsei.entity.Employee;
import com.example.shinsei.exception.ConflictException;
import com.example.shinsei.exception.ResourceNotFoundException;
import com.example.shinsei.repository.DepartmentRepository;
import com.example.shinsei.repository.EmployeeRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class EmployeeService {

    private static final Logger log = LoggerFactory.getLogger(EmployeeService.class);

    private final EmployeeRepository employeeRepository;
    private final DepartmentRepository departmentRepository;
    private final PasswordEncoder passwordEncoder;

    public EmployeeService(EmployeeRepository employeeRepository, DepartmentRepository departmentRepository,
            PasswordEncoder passwordEncoder) {
        this.employeeRepository = employeeRepository;
        this.departmentRepository = departmentRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // 名前の部分一致で検索し、社員番号順に1ページ分を返す（F02・F06）
    public PageResponse<EmployeeResponse> findAll(String name, Pageable pageable) {
        return PageResponse.of(employeeRepository.findByNameContainingOrderByEmployeeCodeAsc(name, pageable),
                EmployeeResponse::from);
    }

    public EmployeeResponse findById(Long id) {
        return employeeRepository.findWithDepartmentById(id)
                .map(EmployeeResponse::from)
                .orElseThrow(() -> new ResourceNotFoundException("社員（ID: " + id + "）が見つかりません"));
    }

    @Transactional
    public EmployeeResponse create(EmployeeForm form) {
        // 重複は DB の UNIQUE 制約でも止まるが、画面に分かりやすいメッセージを返すため先に確かめる（R-08）
        if (employeeRepository.existsByEmployeeCode(form.getEmployeeCode())) {
            throw new ConflictException("社員番号 " + form.getEmployeeCode() + " はすでに使われています");
        }
        if (employeeRepository.existsByEmail(form.getEmail())) {
            throw new ConflictException("メールアドレス " + form.getEmail() + " はすでに使われています");
        }
        Department department = departmentRepository.findById(form.getDepartmentId())
                .orElseThrow(() -> new ResourceNotFoundException("部署（ID: " + form.getDepartmentId() + "）が見つかりません"));

        Employee employee = new Employee(form.getEmployeeCode(), form.getName(), form.getEmail(),
                passwordEncoder.encode(form.getPassword()), form.getRole(), department, form.getHiredOn());
        employeeRepository.save(employee);
        // パスワードはログに出さない
        log.info("社員を登録しました: employeeCode={}", employee.getEmployeeCode());
        return EmployeeResponse.from(employee);
    }
}
