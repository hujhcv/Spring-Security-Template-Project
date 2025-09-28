package com.liimou.healthmanager.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.liimou.healthmanager.common.Result;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Slf4j
@Component
public class UnauthorizedHandlerImpl implements AuthenticationEntryPoint {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response, AuthenticationException authException) throws IOException, ServletException {
        log.error("Unauthorized error", authException);
//        response.setCharacterEncoding("UTF-8");
//        response.setContentType("application/json");
//        response.getWriter().println("认证失败");
//        response.getWriter().flush();

        // 在 UnauthorizedHandlerImpl.commence(...) 方法中添加：
        log.error("🚨 Unauthorized request to: {} {}", request.getMethod(), request.getRequestURI());

        // 使用统一响应体 Result
        Result<String> result = Result.error(401, "请先登录！");

        // 设置响应格式和状态码
        response.setCharacterEncoding("UTF-8");
        response.setContentType("application/json");
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED); // 401

        // 序列化并写入响应
        response.getWriter().write(objectMapper.writeValueAsString(result));
        response.getWriter().flush();
    }
}
