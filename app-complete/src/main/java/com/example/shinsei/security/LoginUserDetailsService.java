package com.example.shinsei.security;

import com.example.shinsei.repository.EmployeeRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// ログインのとき、入力されたメールアドレスで社員を探す。パスワードの照合は Spring Security が行う
@Service
public class LoginUserDetailsService implements UserDetailsService {

    private final EmployeeRepository employeeRepository;

    public LoginUserDetailsService(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String email) {
        return employeeRepository.findByEmail(email)
                .map(LoginUser::from)
                // メッセージは画面には出さない（「どのメールアドレスが登録済みか」を外に漏らさないため）
                .orElseThrow(() -> new UsernameNotFoundException("社員が見つかりません"));
    }
}
