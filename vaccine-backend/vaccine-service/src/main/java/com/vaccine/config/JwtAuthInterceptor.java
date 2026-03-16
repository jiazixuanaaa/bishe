package com.vaccine.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.vaccine.common.result.Result;
import com.vaccine.common.result.ResultCodeEnum;
import com.vaccine.common.utils.JwtUtil;
import io.jsonwebtoken.Claims;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * JWT认证拦截器 — 解析Bearer token，将userId/userType存入request attribute
 */
@Slf4j
@Component
public class JwtAuthInterceptor implements HandlerInterceptor {

    private static final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // OPTIONS预检请求直接放行
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            writeError(response, ResultCodeEnum.USER_NOT_LOGIN);
            return false;
        }

        String token = authHeader.substring(7);
        try {
            if (!JwtUtil.validateToken(token)) {
                writeError(response, ResultCodeEnum.TOKEN_EXPIRED);
                return false;
            }
            Claims claims = JwtUtil.parseToken(token);
            Long userId = claims.get("userId", Long.class);
            String userType = claims.get("userType", String.class);
            String username = claims.getSubject();

            request.setAttribute("currentUserId", userId);
            request.setAttribute("currentUserType", userType);
            request.setAttribute("currentUsername", username);
            return true;
        } catch (Exception e) {
            log.warn("Token解析失败: {}", e.getMessage());
            writeError(response, ResultCodeEnum.TOKEN_INVALID);
            return false;
        }
    }

    private void writeError(HttpServletResponse response, ResultCodeEnum code) throws Exception {
        response.setStatus(200);
        response.setContentType("application/json;charset=UTF-8");
        Result<Void> result = Result.build(code.getCode(), code.getMessage(), null);
        response.getWriter().write(objectMapper.writeValueAsString(result));
    }
}
