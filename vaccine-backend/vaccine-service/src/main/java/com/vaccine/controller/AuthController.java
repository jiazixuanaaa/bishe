package com.vaccine.controller;

import com.vaccine.common.result.Result;
import com.vaccine.model.dto.LoginDTO;
import com.vaccine.model.vo.LoginVO;
import com.vaccine.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 认证控制器
 */
@RestController
@RequestMapping("/auth")
@CrossOrigin // 允许跨域
public class AuthController {

    @Autowired
    private AuthService authService;

    /**
     * 用户登录
     */
    @PostMapping("/login")
    public Result<LoginVO> login(@RequestBody LoginDTO loginDTO) {
        LoginVO loginVO = authService.login(loginDTO);
        return Result.ok(loginVO);
    }

    /**
     * 用户登出
     */
    @PostMapping("/logout")
    public Result<Void> logout() {
        authService.logout();
        return Result.ok();
    }

    /**
     * 获取当前用户信息
     */
    @GetMapping("/userinfo")
    public Result<LoginVO.UserInfoVO> getUserInfo(@RequestHeader("Authorization") String token) {
        LoginVO.UserInfoVO userInfo = authService.getUserInfo(token);
        return Result.ok(userInfo);
    }

    /**
     * 修改密码
     */
    @PutMapping("/change-password")
    public Result<Void> changePassword(javax.servlet.http.HttpServletRequest request,
                                        @RequestBody java.util.Map<String, String> body) {
        Long userId = (Long) request.getAttribute("currentUserId");
        String userType = (String) request.getAttribute("currentUserType");
        String oldPassword = body.get("oldPassword");
        String newPassword = body.get("newPassword");
        authService.changePassword(userId, userType, oldPassword, newPassword);
        return Result.ok();
    }
}
