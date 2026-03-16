package com.vaccine.config;

import com.vaccine.mapper.AdminOperationLogMapper;
import com.vaccine.model.entity.AdminOperationLog;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.Arrays;
import java.util.List;

@Slf4j
@Component
public class OperationLogInterceptor implements HandlerInterceptor {

    @Autowired
    private AdminOperationLogMapper adminOperationLogMapper;

    private static final List<String> LOG_METHODS = Arrays.asList("POST", "PUT", "DELETE");

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        try {
            String userType = (String) request.getAttribute("currentUserType");
            if (!"admin".equals(userType)) return;

            String method = request.getMethod();
            if (!LOG_METHODS.contains(method)) return;

            Long adminId = (Long) request.getAttribute("currentUserId");
            String adminName = (String) request.getAttribute("currentUsername");

            AdminOperationLog opLog = new AdminOperationLog();
            opLog.setAdminId(adminId);
            opLog.setAdminName(adminName);
            opLog.setOperation(method);
            opLog.setTargetType(request.getRequestURI());
            opLog.setDetail(method + " " + request.getRequestURI());
            opLog.setIp(request.getRemoteAddr());

            adminOperationLogMapper.insert(opLog);
        } catch (Exception e) {
            log.warn("记录操作日志失败: {}", e.getMessage());
        }
    }
}
