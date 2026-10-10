package com.example.shinsei.controller;

import com.example.shinsei.dto.EmployeeForm;
import com.example.shinsei.dto.EmployeeResponse;
import com.example.shinsei.service.EmployeeService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/employees")
public class EmployeeController {

    private final EmployeeService employeeService;

    public EmployeeController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    // name を付けずに呼ばれたら空文字にして、全員を返す。前後の空白は取り除く（「 山田」でも検索できるように）
    @GetMapping
    public List<EmployeeResponse> list(@RequestParam(defaultValue = "") String name) {
        return employeeService.findAll(name.trim());
    }

    @GetMapping("/{id}")
    public EmployeeResponse detail(@PathVariable Long id) {
        return employeeService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EmployeeResponse create(@Valid @RequestBody EmployeeForm form) {
        return employeeService.create(form);
    }
}
