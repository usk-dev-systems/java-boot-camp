package com.example.shinsei.service;

import com.example.shinsei.dto.DepartmentForm;
import com.example.shinsei.dto.DepartmentResponse;
import com.example.shinsei.entity.Department;
import com.example.shinsei.exception.ConflictException;
import com.example.shinsei.exception.ResourceNotFoundException;
import com.example.shinsei.repository.DepartmentRepository;
import com.example.shinsei.repository.EmployeeRepository;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class DepartmentService {

    private static final Logger log = LoggerFactory.getLogger(DepartmentService.class);

    private final DepartmentRepository departmentRepository;
    private final EmployeeRepository employeeRepository;

    public DepartmentService(DepartmentRepository departmentRepository, EmployeeRepository employeeRepository) {
        this.departmentRepository = departmentRepository;
        this.employeeRepository = employeeRepository;
    }

    public List<DepartmentResponse> findAll() {
        return departmentRepository.findAllByOrderByCodeAsc().stream().map(DepartmentResponse::from).toList();
    }

    public DepartmentResponse findById(Long id) {
        return DepartmentResponse.from(getDepartment(id));
    }

    @Transactional
    public DepartmentResponse create(DepartmentForm form) {
        if (departmentRepository.existsByCode(form.getCode())) {
            throw new ConflictException("部署コード " + form.getCode() + " はすでに使われています");
        }
        Department department = new Department(form.getCode(), form.getName(), blankToNull(form.getExtension()));
        departmentRepository.save(department);
        log.info("部署を登録しました: code={}", department.getCode());
        return DepartmentResponse.from(department);
    }

    @Transactional
    public DepartmentResponse update(Long id, DepartmentForm form) {
        Department department = getDepartment(id);
        if (departmentRepository.existsByCodeAndIdNot(form.getCode(), id)) {
            throw new ConflictException("部署コード " + form.getCode() + " はすでに使われています");
        }
        // Entity の値を変えるだけで、トランザクションの終わりに UPDATE 文が自動で発行される（save は不要）
        department.update(form.getCode(), form.getName(), blankToNull(form.getExtension()));
        log.info("部署を更新しました: id={}, code={}", id, department.getCode());
        return DepartmentResponse.from(department);
    }

    @Transactional
    public void delete(Long id) {
        Department department = getDepartment(id);
        // 所属する社員がいる部署は削除できない（R-14）。DB の外部キーでも止まるが、分かりやすいメッセージを返すため先に確かめる
        if (employeeRepository.existsByDepartmentId(id)) {
            throw new ConflictException("所属する社員がいるため削除できません");
        }
        departmentRepository.delete(department);
        log.info("部署を削除しました: id={}, code={}", id, department.getCode());
    }

    private Department getDepartment(Long id) {
        return departmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("部署（ID: " + id + "）が見つかりません"));
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value;
    }
}
