package com.vaccine.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vaccine.common.exception.BusinessException;
import com.vaccine.common.result.ResultCodeEnum;
import com.vaccine.common.utils.JwtUtil;
import com.vaccine.common.utils.PasswordUtil;
import com.vaccine.mapper.ParentUserMapper;
import com.vaccine.model.dto.UserRegisterDTO;
import com.vaccine.model.entity.ParentUser;
import com.vaccine.model.vo.LoginVO;
import com.vaccine.service.ParentUserService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 家长用户服务实现
 */
@Service
public class ParentUserServiceImpl extends ServiceImpl<ParentUserMapper, ParentUser> implements ParentUserService {

    @Override
    public void register(UserRegisterDTO registerDTO) {
        // 验证手机号是否已注册
        LambdaQueryWrapper<ParentUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ParentUser::getPhone, registerDTO.getPhone());
        if (this.count(wrapper) > 0) {
            throw new BusinessException(ResultCodeEnum.PHONE_ALREADY_EXISTS);
        }

        // 验证两次密码是否一致
        if (!registerDTO.getPassword().equals(registerDTO.getConfirmPassword())) {
            throw new BusinessException(ResultCodeEnum.PASSWORD_NOT_MATCH);
        }

        // 创建用户
        ParentUser user = new ParentUser();
        user.setPhone(registerDTO.getPhone());
        user.setPassword(PasswordUtil.encode(registerDTO.getPassword()));
        user.setNickname(registerDTO.getNickname());
        user.setStatus(1);

        this.save(user);
    }

    @Override
    public LoginVO login(String phone, String password) {
        // 查询用户
        LambdaQueryWrapper<ParentUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ParentUser::getPhone, phone);
        ParentUser user = this.getOne(wrapper);

        if (user == null) {
            throw new BusinessException(ResultCodeEnum.USER_NOT_FOUND);
        }

        // 验证密码
        if (!PasswordUtil.matches(password, user.getPassword())) {
            throw new BusinessException(ResultCodeEnum.PASSWORD_ERROR);
        }

        // 检查账号状态
        if (user.getStatus() == 0) {
            throw new BusinessException(ResultCodeEnum.ACCOUNT_DISABLED);
        }

        // 生成token
        String token = JwtUtil.createToken(user.getId(), user.getPhone(), "parent");

        // 构建返回对象
        LoginVO loginVO = new LoginVO();
        loginVO.setToken(token);
        
        LoginVO.UserInfoVO userInfo = new LoginVO.UserInfoVO();
        userInfo.setId(user.getId());
        userInfo.setUsername(user.getPhone());
        userInfo.setName(user.getRealName() != null ? user.getRealName() : user.getNickname());
        userInfo.setRole("parent");
        
        loginVO.setUserInfo(userInfo);

        return loginVO;
    }

    @Override
    public LoginVO wxLogin(String code) {
        // TODO: 实现微信小程序登录逻辑
        // 1. 通过code换取openid
        // 2. 查询是否已绑定用户
        // 3. 未绑定则创建新用户
        // 4. 生成token返回
        throw new BusinessException(ResultCodeEnum.FEATURE_NOT_IMPLEMENTED);
    }

    @Override
    public void updateProfile(ParentUser parentUser) {
        if (parentUser.getId() == null) {
            throw new BusinessException(ResultCodeEnum.PARAM_ERROR);
        }

        ParentUser user = this.getById(parentUser.getId());
        if (user == null) {
            throw new BusinessException(ResultCodeEnum.USER_NOT_FOUND);
        }

        // 更新允许修改的字段
        user.setNickname(parentUser.getNickname());
        user.setAvatar(parentUser.getAvatar());
        user.setRealName(parentUser.getRealName());
        user.setIdCard(parentUser.getIdCard());
        user.setGender(parentUser.getGender());

        this.updateById(user);
    }

    @Override
    public void changePassword(Long userId, String oldPassword, String newPassword) {
        ParentUser user = this.getById(userId);
        if (user == null) {
            throw new BusinessException(ResultCodeEnum.USER_NOT_FOUND);
        }

        // 验证旧密码
        if (!PasswordUtil.matches(oldPassword, user.getPassword())) {
            throw new BusinessException(ResultCodeEnum.OLD_PASSWORD_ERROR);
        }

        // 更新密码
        user.setPassword(PasswordUtil.encode(newPassword));
        this.updateById(user);
    }

    @Override
    public Page<ParentUser> pageQuery(Integer pageNum, Integer pageSize, String phone, String realName) {
        Page<ParentUser> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<ParentUser> wrapper = new LambdaQueryWrapper<>();

        if (StringUtils.hasText(phone)) {
            wrapper.like(ParentUser::getPhone, phone);
        }
        if (StringUtils.hasText(realName)) {
            wrapper.like(ParentUser::getRealName, realName);
        }

        wrapper.orderByDesc(ParentUser::getCreateTime);
        return this.page(page, wrapper);
    }
}

