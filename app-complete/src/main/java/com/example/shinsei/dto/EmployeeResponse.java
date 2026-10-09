package com.example.shinsei.dto;

import com.example.shinsei.entity.Employee;
import com.example.shinsei.entity.Role;
import java.time.LocalDate;

// 社員を返すときの形。パスワード（ハッシュ値も）は絶対に含めない。Entity をそのまま返さない理由の1つ
public class EmployeeResponse {

    private final Long id;
    private final String employeeCode;
    private final String name;
    private final String email;
    private final Role role;
    private final Long departmentId;
    private final String departmentName;
    private final LocalDate hiredOn;

    public EmployeeResponse(Long id, String employeeCode, String name, String email, Role role, Long departmentId,
            String departmentName, LocalDate hiredOn) {
        this.id = id;
        this.employeeCode = employeeCode;
        this.name = name;
        this.email = email;
        this.role = role;
        this.departmentId = departmentId;
        this.departmentName = departmentName;
        this.hiredOn = hiredOn;
    }

    public static EmployeeResponse from(Employee employee) {
        return new EmployeeResponse(employee.getId(), employee.getEmployeeCode(), employee.getName(), employee.getEmail(),
                employee.getRole(), employee.getDepartment().getId(), employee.getDepartment().getName(),
                employee.getHiredOn());
    }

    public Long getId() {
        return id;
    }

    public String getEmployeeCode() {
        return employeeCode;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public Role getRole() {
        return role;
    }

    public Long getDepartmentId() {
        return departmentId;
    }

    public String getDepartmentName() {
        return departmentName;
    }

    public LocalDate getHiredOn() {
        return hiredOn;
    }
}
