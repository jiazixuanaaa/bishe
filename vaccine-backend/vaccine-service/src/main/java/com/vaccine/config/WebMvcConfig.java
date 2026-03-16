package com.vaccine.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.Arrays;
import java.util.List;

/**
 * Web MVC配置 — 注册JWT认证和角色检查拦截器
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    @Autowired
    private JwtAuthInterceptor jwtAuthInterceptor;

    @Autowired
    private RoleCheckInterceptor roleCheckInterceptor;

    @Autowired
    private OperationLogInterceptor operationLogInterceptor;

    /** 白名单路径 — 无需token即可访问 */
    private static final List<String> WHITE_LIST = Arrays.asList(
            "/auth/login",
            "/auth/register",
            "/api/staff/register",
            "/api/parent/login",
            "/api/parent/register",
            "/auth/wx-login",
            "/doc.html",
            "/swagger-resources/**",
            "/webjars/**",
            "/v2/api-docs/**",
            "/v3/api-docs/**",
            "/favicon.ico",
            "/error"
    );

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // 1. JWT认证拦截器
        registry.addInterceptor(jwtAuthInterceptor)
                .addPathPatterns("/api/**", "/admin/**", "/medical/**", "/auth/change-password")
                .excludePathPatterns(WHITE_LIST);

        // 2. 角色检查拦截器（在JWT之后执行）
        registry.addInterceptor(roleCheckInterceptor)
                .addPathPatterns("/api/**", "/admin/**", "/medical/**")
                .excludePathPatterns(WHITE_LIST);

        // 3. 操作日志拦截器
        registry.addInterceptor(operationLogInterceptor)
                .addPathPatterns("/api/**", "/admin/**", "/medical/**");
    }
}
