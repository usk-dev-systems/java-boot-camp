package com.example.shinsei.controller;

import com.example.shinsei.dto.EmployeeResponse;
import com.example.shinsei.security.LoginUser;
import com.example.shinsei.service.EmployeeService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

// ログインとログアウトそのものは Spring Security が受け付ける（SecurityConfig）。ここではログイン中の社員を返すだけ
@RestController
public class AuthController {

    private final EmployeeService employeeService;

    public AuthController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    @GetMapping("/api/me")
    public EmployeeResponse me(@AuthenticationPrincipal LoginUser loginUser) {
        return employeeService.findById(loginUser.getId());
    }
}
