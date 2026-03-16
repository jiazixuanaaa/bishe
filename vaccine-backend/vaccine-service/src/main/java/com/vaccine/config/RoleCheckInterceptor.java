package com.vaccine.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.vaccine.common.annotation.RequireRole;
import com.vaccine.common.result.Result;
import com.vaccine.common.result.ResultCodeEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.Arrays;

/**
 * 角色检查拦截器 — 检查方法/类上的@RequireRole注解
 */
@Slf4j
@Component
public class RoleCheckInterceptor implements HandlerInterceptor {

    private static final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }
        if (!(handler instanceof HandlerMethod)) {
            return true;
        }

        HandlerMethod handlerMethod = (HandlerMethod) handler;

        // 优先检查方法级注解，再检查类级注解
        RequireRole requireRole = handlerMethod.getMethodAnnotation(RequireRole.class);
        if (requireRole == null) {
            requireRole = handlerMethod.getBeanType().getAnnotation(RequireRole.class);
        }
        if (requireRole == null) {
            return true;
        }

        String currentUserType = (String) request.getAttribute("currentUserType");
        if (currentUserType == null) {
            writeError(response, ResultCodeEnum.USER_NOT_LOGIN);
            return false;
        }

        String[] allowedRoles = requireRole.value();
        if (!Arrays.asList(allowedRoles).contains(currentUserType)) {
            log.warn("用户角色[{}]无权访问，需要角色: {}", currentUserType, Arrays.toString(allowedRoles));
            writeError(response, ResultCodeEnum.NO_PERMISSION);
            return false;
        }

        return true;
    }

    private void writeError(HttpServletResponse response, ResultCodeEnum code) throws Exception {
        response.setStatus(200);
        response.setContentType("application/json;charset=UTF-8");
        Result<Void> result = Result.build(code.getCode(), code.getMessage(), null);
        response.getWriter().write(objectMapper.writeValueAsString(result));
    }
}
