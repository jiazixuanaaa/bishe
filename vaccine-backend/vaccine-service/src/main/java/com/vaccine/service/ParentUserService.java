package com.vaccine.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.vaccine.model.dto.UserRegisterDTO;
import com.vaccine.model.entity.ParentUser;
import com.vaccine.model.vo.LoginVO;

/**
 * 家长用户服务接口
 */
public interface ParentUserService extends IService<ParentUser> {

    /**
     * 用户注册
     */
    void register(UserRegisterDTO registerDTO);

    /**
     * 手机号密码登录
     */
    LoginVO login(String phone, String password);

    /**
     * 微信小程序登录
     */
    LoginVO wxLogin(String code);

    /**
     * 更新个人信息
     */
    void updateProfile(ParentUser parentUser);

    /**
     * 修改密码
     */
    void changePassword(Long userId, String oldPassword, String newPassword);

    /**
     * Page query for parent users (for admin)
     */
    Page<ParentUser> pageQuery(Integer pageNum, Integer pageSize, String phone, String realName);
}




