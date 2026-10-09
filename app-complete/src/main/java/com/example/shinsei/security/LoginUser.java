package com.example.shinsei.security;

import com.example.shinsei.entity.Employee;
import com.example.shinsei.entity.Role;
import java.util.Collection;
import java.util.List;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

/*
 * ログイン中の社員の情報。Spring Security がセッションに保存する。
 * 権限の判定に使う ID・部署・ロールを持たせておく（毎回 DB を見に行かなくて済むように）。
 */
public class LoginUser implements UserDetails {

    private final Long id;
    private final String email;
    private final String passwordHash;
    private final String name;
    private final Role role;
    private final Long departmentId;

    public LoginUser(Long id, String email, String passwordHash, String name, Role role, Long departmentId) {
        this.id = id;
        this.email = email;
        this.passwordHash = passwordHash;
        this.name = name;
        this.role = role;
        this.departmentId = departmentId;
    }

    public static LoginUser from(Employee employee) {
        return new LoginUser(employee.getId(), employee.getEmail(), employee.getPasswordHash(), employee.getName(),
                employee.getRole(), employee.getDepartment().getId());
    }

    // Spring Security では、ロールの名前の先頭に「ROLE_」を付ける決まりがある（hasRole("ADMIN") が ROLE_ADMIN を探す）
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + role.name()));
    }

    @Override
    public String getPassword() {
        return passwordHash;
    }

    @Override
    public String getUsername() {
        return email;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Role getRole() {
        return role;
    }

    public Long getDepartmentId() {
        return departmentId;
    }

    public boolean isAdmin() {
        return role == Role.ADMIN;
    }

    public boolean isManager() {
        return role == Role.MANAGER;
    }
}
