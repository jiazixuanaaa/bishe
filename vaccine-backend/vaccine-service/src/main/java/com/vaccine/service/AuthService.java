
package com.vaccine.service;

import com.vaccine.model.dto.LoginDTO;
import com.vaccine.model.vo.LoginVO;

/**
 * 认证服务接口
 */
public interface AuthService {

    /**
     * 用户登录
     *
     * @param loginDTO 登录信息
     * @return 登录结果（包含token和用户信息）
     */
    LoginVO login(LoginDTO loginDTO);

    /**
     * 用户登出
     */
    void logout();

    /**
     * 获取当前用户信息
     *
     * @param token JWT token
     * @return 用户信息
     */
    LoginVO.UserInfoVO getUserInfo(String token);

    /**
     * 修改密码
     */
    void changePassword(Long userId, String userType, String oldPassword, String newPassword);
}
