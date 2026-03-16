package com.vaccine.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.vaccine.common.result.Result;
import com.vaccine.model.dto.UserRegisterDTO;
import com.vaccine.model.entity.ParentUser;
import com.vaccine.model.vo.LoginVO;
import com.vaccine.service.ParentUserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 家长用户Controller
 */
@Tag(name = "家长用户管理")
@RestController
@RequestMapping("/api/parent")
public class ParentUserController {

    @Autowired
    private ParentUserService parentUserService;

    @Operation(summary = "用户注册")
    @PostMapping("/register")
    public Result<Void> register(@RequestBody UserRegisterDTO registerDTO) {
        parentUserService.register(registerDTO);
        return Result.ok();
    }

    @Operation(summary = "用户登录")
    @PostMapping("/login")
    public Result<LoginVO> login(@RequestParam String phone, @RequestParam String password) {
        LoginVO loginVO = parentUserService.login(phone, password);
        return Result.ok(loginVO);
    }

    @Operation(summary = "微信小程序登录")
    @PostMapping("/wx-login")
    public Result<LoginVO> wxLogin(@RequestParam String code) {
        LoginVO loginVO = parentUserService.wxLogin(code);
        return Result.ok(loginVO);
    }

    @Operation(summary = "获取个人信息")
    @GetMapping("/info/{id}")
    public Result<ParentUser> getUserInfo(@PathVariable Long id) {
        ParentUser user = parentUserService.getById(id);
        // 清空密码字段
        user.setPassword(null);
        return Result.ok(user);
    }

    @Operation(summary = "更新个人信息")
    @PutMapping("/info")
    public Result<Void> updateUserInfo(@RequestBody ParentUser parentUser) {
        parentUserService.updateProfile(parentUser);
        return Result.ok();
    }

    @Operation(summary = "修改密码")
    @PutMapping("/password")
    public Result<Void> changePassword(@RequestParam Long userId,
                                       @RequestParam String oldPassword,
                                       @RequestParam String newPassword) {
        parentUserService.changePassword(userId, oldPassword, newPassword);
        return Result.ok();
    }

    // Admin management endpoints
    @Operation(summary = "Page query for parent users (Admin)")
    @GetMapping("/page")
    public Result<Page<ParentUser>> pageQuery(@RequestParam(defaultValue = "1") Integer pageNum,
                                               @RequestParam(defaultValue = "10") Integer pageSize,
                                               @RequestParam(required = false) String phone,
                                               @RequestParam(required = false) String realName) {
        Page<ParentUser> page = parentUserService.pageQuery(pageNum, pageSize, phone, realName);
        // Clear password field for security
        page.getRecords().forEach(user -> user.setPassword(null));
        return Result.ok(page);
    }

    @Operation(summary = "Update user status (Admin)")
    @PutMapping("/{id}/status")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        ParentUser user = new ParentUser();
        user.setId(id);
        user.setStatus(status);
        parentUserService.updateById(user);
        return Result.ok();
    }
}




