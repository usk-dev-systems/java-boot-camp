package com.example.shinsei.security;

import com.example.shinsei.dto.ErrorResponse;
import com.example.shinsei.service.EmployeeService;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.http.MediaType;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.web.authentication.logout.LogoutSuccessHandler;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

/*
 * ログインの成功・失敗、未ログイン、権限なしのときに、画面へのリダイレクトではなく JSON を返す部品。
 * 画面（HTML と JavaScript）が API を呼んで結果を見る作りなので、リダイレクトされると困るため。
 */
@Component
public class JsonAuthenticationHandlers {

    private final ObjectMapper objectMapper;
    private final EmployeeService employeeService;

    public JsonAuthenticationHandlers(ObjectMapper objectMapper, EmployeeService employeeService) {
        this.objectMapper = objectMapper;
        this.employeeService = employeeService;
    }

    // ログイン成功：200 とログインした社員の情報
    public AuthenticationSuccessHandler loginSuccess() {
        return (request, response, authentication) -> {
            LoginUser loginUser = (LoginUser) authentication.getPrincipal();
            write(response, HttpServletResponse.SC_OK, employeeService.findById(loginUser.getId()));
        };
    }

    // ログイン失敗：401。メールアドレスとパスワードのどちらが違うかは言わない
    public AuthenticationFailureHandler loginFailure() {
        return (request, response, exception) -> write(response, HttpServletResponse.SC_UNAUTHORIZED,
                ErrorResponse.of(401, "メールアドレスまたはパスワードが違います"));
    }

    public LogoutSuccessHandler logoutSuccess() {
        return (request, response, authentication) -> response.setStatus(HttpServletResponse.SC_NO_CONTENT);
    }

    // ログインしていない状態で API を呼んだ：401
    public AuthenticationEntryPoint unauthorized() {
        return (request, response, exception) -> write(response, HttpServletResponse.SC_UNAUTHORIZED,
                ErrorResponse.of(401, "ログインしてください"));
    }

    // URL 単位の権限がない：403
    public AccessDeniedHandler forbidden() {
        return (request, response, exception) -> write(response, HttpServletResponse.SC_FORBIDDEN,
                ErrorResponse.of(403, "この操作を行う権限がありません"));
    }

    private void write(HttpServletResponse response, int status, Object body) throws IOException {
        response.setStatus(status);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write(objectMapper.writeValueAsString(body));
    }
}
