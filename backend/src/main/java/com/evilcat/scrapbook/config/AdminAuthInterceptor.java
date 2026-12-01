package com.evilcat.scrapbook.config;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * /api/admin/** 除登录外都要带 X-Admin-Token 请求头。
 */
@Component
public class AdminAuthInterceptor implements HandlerInterceptor {

    public static final String TOKEN_HEADER = "X-Admin-Token";

    private final AdminAuth adminAuth;

    public AdminAuthInterceptor(AdminAuth adminAuth) {
        this.adminAuth = adminAuth;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws IOException {
        if (adminAuth.isValid(request.getHeader(TOKEN_HEADER))) {
            return true;
        }
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.getWriter().write("{\"code\":401,\"message\":\"还没有登录，或者登录过期了\",\"data\":null}");
        return false;
    }
}
