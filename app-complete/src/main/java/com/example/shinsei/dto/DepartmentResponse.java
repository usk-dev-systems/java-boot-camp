package com.example.shinsei.dto;

import com.example.shinsei.entity.Department;

public class DepartmentResponse {

    private final Long id;
    private final String code;
    private final String name;
    private final String extension;

    public DepartmentResponse(Long id, String code, String name, String extension) {
        this.id = id;
        this.code = code;
        this.name = name;
        this.extension = extension;
    }

    public static DepartmentResponse from(Department department) {
        return new DepartmentResponse(department.getId(), department.getCode(), department.getName(),
                department.getExtension());
    }

    public Long getId() {
        return id;
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public String getExtension() {
        return extension;
    }
}
