package com.example.shinsei.config;

import com.example.shinsei.security.JsonAuthenticationHandlers;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, JsonAuthenticationHandlers handlers) throws Exception {
        http
                // URL ごとの制限（04-business-rules.md R-51・R-52）。上から順に調べ、最初に当てはまったものが使われる
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/", "/*.html", "/css/**", "/js/**", "/favicon.ico", "/error").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/employees", "/api/departments", "/api/departments/**",
                                "/api/request-types", "/api/request-types/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/departments/**", "/api/request-types/**").hasRole("ADMIN")
                        .requestMatchers("/api/approval-requests/pending").hasAnyRole("MANAGER", "ADMIN")
                        .requestMatchers("/api/reports/**").hasRole("ADMIN")
                        .requestMatchers("/api/**").authenticated()
                        .anyRequest().denyAll())
                // ログインは login.html の画面から POST /api/login で行う。成功・失敗は JSON で返す
                .formLogin(form -> form
                        .loginPage("/login.html")
                        .loginProcessingUrl("/api/login")
                        .successHandler(handlers.loginSuccess())
                        .failureHandler(handlers.loginFailure())
                        .permitAll())
                .logout(logout -> logout
                        .logoutUrl("/api/logout")
                        .logoutSuccessHandler(handlers.logoutSuccess()))
                .exceptionHandling(exceptions -> exceptions
                        .authenticationEntryPoint(handlers.unauthorized())
                        .accessDeniedHandler(handlers.forbidden()))
                // CSRF 対策は有効のまま。トークンは Cookie「XSRF-TOKEN」で渡し、画面がヘッダー「X-XSRF-TOKEN」で送り返す
                .csrf(csrf -> csrf.spa());
        return http.build();
    }

}
