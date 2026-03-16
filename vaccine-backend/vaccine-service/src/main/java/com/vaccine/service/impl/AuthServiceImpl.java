package com.vaccine.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.vaccine.common.constant.CommonConstant;
import com.vaccine.common.exception.VaccineException;
import com.vaccine.common.result.ResultCodeEnum;
import com.vaccine.common.utils.JwtUtil;
import com.vaccine.common.utils.PasswordUtil;
import com.vaccine.mapper.AdminUserMapper;
import com.vaccine.mapper.MedicalStaffMapper;
import com.vaccine.mapper.ParentUserMapper;
import com.vaccine.model.dto.LoginDTO;
import com.vaccine.model.entity.AdminUser;
import com.vaccine.model.entity.MedicalStaff;
import com.vaccine.model.entity.ParentUser;
import com.vaccine.model.vo.LoginVO;
import com.vaccine.service.AuthService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;

/**
 * 认证服务实现类
 */
@Slf4j
@Service
public class AuthServiceImpl implements AuthService {

    @Autowired
    private AdminUserMapper adminUserMapper;

    @Autowired
    private MedicalStaffMapper medicalStaffMapper;

    @Autowired
    private ParentUserMapper parentUserMapper;

    @Override
    public LoginVO login(LoginDTO loginDTO) {
        // 参数校验
        if (!StringUtils.hasText(loginDTO.getUsername()) || !StringUtils.hasText(loginDTO.getPassword())) {
            throw new VaccineException(ResultCodeEnum.PARAM_ERROR);
        }

        String userType = loginDTO.getUserType();
        if (!StringUtils.hasText(userType)) {
            throw new VaccineException(ResultCodeEnum.PARAM_ERROR);
        }

        LoginVO loginVO = new LoginVO();
        LoginVO.UserInfoVO userInfo = new LoginVO.UserInfoVO();

        // 根据用户类型进行登录验证
        if (CommonConstant.USER_TYPE_ADMIN.equals(userType)) {
            // 管理员登录
            AdminUser admin = adminUserMapper.selectOne(
                    new LambdaQueryWrapper<AdminUser>()
                            .eq(AdminUser::getUsername, loginDTO.getUsername())
            );

            if (admin == null) {
                throw new VaccineException(ResultCodeEnum.USER_NOT_FOUND);
            }

            if (admin.getStatus() == CommonConstant.STATUS_DISABLED) {
                throw new VaccineException(ResultCodeEnum.ACCOUNT_DISABLED);
            }

            // 验证密码
            log.info("=== 密码验证调试信息 ===");
            log.info("输入的密码: [{}]", loginDTO.getPassword());
            log.info("密码长度: {}", loginDTO.getPassword().length());
            log.info("数据库密码哈希: [{}]", admin.getPassword());
            
            boolean passwordMatches = PasswordUtil.matches(loginDTO.getPassword(), admin.getPassword());
            log.info("密码验证结果: {}", passwordMatches);
            
            if (!passwordMatches) {
                log.error("密码验证失败！输入密码=[{}], 期望密码哈希=[{}]", loginDTO.getPassword(), admin.getPassword());
                throw new VaccineException(ResultCodeEnum.PASSWORD_ERROR);
            }
            
            log.info("密码验证成功！");

            // 生成Token
            String token = JwtUtil.createToken(admin.getId(), admin.getUsername(), CommonConstant.USER_TYPE_ADMIN);

            // 更新最后登录时间
            admin.setLastLoginTime(LocalDateTime.now());
            adminUserMapper.updateById(admin);

            // 组装返回数据
            userInfo.setId(admin.getId());
            userInfo.setUsername(admin.getUsername());
            userInfo.setName(admin.getAdminName());
            userInfo.setAdminName(admin.getAdminName());
            userInfo.setRole(CommonConstant.USER_TYPE_ADMIN);

            loginVO.setToken(token);
            loginVO.setUserInfo(userInfo);

            log.info("管理员 {} 登录成功", admin.getUsername());

        } else if (CommonConstant.USER_TYPE_MEDICAL.equals(userType)) {
            // 医护人员登录
            MedicalStaff staff = medicalStaffMapper.selectOne(
                    new LambdaQueryWrapper<MedicalStaff>()
                            .eq(MedicalStaff::getUsername, loginDTO.getUsername())
            );

            if (staff == null) {
                throw new VaccineException(ResultCodeEnum.USER_NOT_FOUND);
            }

            if (staff.getStatus() == CommonConstant.STATUS_DISABLED) {
                throw new VaccineException(ResultCodeEnum.ACCOUNT_DISABLED);
            }

            // 待审核账号拦截
            if (staff.getStatus() != null && staff.getStatus() == 2) {
                throw new VaccineException(ResultCodeEnum.ACCOUNT_PENDING_REVIEW);
            }

            // 验证密码
            if (!PasswordUtil.matches(loginDTO.getPassword(), staff.getPassword())) {
                throw new VaccineException(ResultCodeEnum.PASSWORD_ERROR);
            }

            // 生成Token
            String token = JwtUtil.createToken(staff.getId(), staff.getUsername(), CommonConstant.USER_TYPE_MEDICAL);

            // 组装返回数据
            userInfo.setId(staff.getId());
            userInfo.setUsername(staff.getUsername());
            userInfo.setName(staff.getStaffName());
            userInfo.setStaffName(staff.getStaffName());
            userInfo.setRole(CommonConstant.USER_TYPE_MEDICAL);
            userInfo.setClinicId(staff.getClinicId());  // 添加门诊ID

            loginVO.setToken(token);
            loginVO.setUserInfo(userInfo);

            log.info("医护人员 {} 登录成功, 所属门诊ID: {}", staff.getUsername(), staff.getClinicId());

        } else {
            throw new VaccineException(ResultCodeEnum.PARAM_ERROR);
        }

        return loginVO;
    }

    @Override
    public void logout() {
        // 这里可以实现token失效逻辑，如加入黑名单等
        // 暂时简单实现，由前端清除token
        log.info("用户退出登录");
    }

    @Override
    public LoginVO.UserInfoVO getUserInfo(String token) {
        if (!StringUtils.hasText(token)) {
            throw new VaccineException(ResultCodeEnum.TOKEN_INVALID);
        }

        // 去掉Bearer前缀
        if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }

        // 验证token有效性
        if (!JwtUtil.validateToken(token)) {
            throw new VaccineException(ResultCodeEnum.TOKEN_INVALID);
        }

        // 从token中解析用户信息
        Long userId = JwtUtil.getUserId(token);
        String username = JwtUtil.getUsername(token);
        String userType = JwtUtil.getUserType(token);

        LoginVO.UserInfoVO userInfo = new LoginVO.UserInfoVO();
        userInfo.setId(userId);
        userInfo.setUsername(username);
        userInfo.setRole(userType);

        // 根据用户类型查询详细信息
        if (CommonConstant.USER_TYPE_ADMIN.equals(userType)) {
            AdminUser admin = adminUserMapper.selectById(userId);
            if (admin == null) {
                throw new VaccineException(ResultCodeEnum.USER_NOT_FOUND);
            }
            if (admin.getStatus() == CommonConstant.STATUS_DISABLED) {
                throw new VaccineException(ResultCodeEnum.ACCOUNT_DISABLED);
            }
            userInfo.setName(admin.getAdminName());
            userInfo.setAdminName(admin.getAdminName());
        } else if (CommonConstant.USER_TYPE_MEDICAL.equals(userType)) {
            MedicalStaff staff = medicalStaffMapper.selectById(userId);
            if (staff == null) {
                throw new VaccineException(ResultCodeEnum.USER_NOT_FOUND);
            }
            if (staff.getStatus() == CommonConstant.STATUS_DISABLED) {
                throw new VaccineException(ResultCodeEnum.ACCOUNT_DISABLED);
            }
            userInfo.setName(staff.getStaffName());
            userInfo.setStaffName(staff.getStaffName());
            userInfo.setClinicId(staff.getClinicId());  // 添加门诊ID
        }

        log.info("获取用户信息成功: userId={}, username={}, userType={}", userId, username, userType);
        return userInfo;
    }

    @Override
    public void changePassword(Long userId, String userType, String oldPassword, String newPassword) {
        if (CommonConstant.USER_TYPE_ADMIN.equals(userType)) {
            AdminUser admin = adminUserMapper.selectById(userId);
            if (admin == null) throw new VaccineException(ResultCodeEnum.USER_NOT_FOUND);
            if (!PasswordUtil.matches(oldPassword, admin.getPassword())) {
                throw new VaccineException(ResultCodeEnum.OLD_PASSWORD_ERROR);
            }
            admin.setPassword(PasswordUtil.encode(newPassword));
            adminUserMapper.updateById(admin);
        } else if (CommonConstant.USER_TYPE_MEDICAL.equals(userType)) {
            MedicalStaff staff = medicalStaffMapper.selectById(userId);
            if (staff == null) throw new VaccineException(ResultCodeEnum.USER_NOT_FOUND);
            if (!PasswordUtil.matches(oldPassword, staff.getPassword())) {
                throw new VaccineException(ResultCodeEnum.OLD_PASSWORD_ERROR);
            }
            staff.setPassword(PasswordUtil.encode(newPassword));
            medicalStaffMapper.updateById(staff);
        } else if (CommonConstant.USER_TYPE_PARENT.equals(userType)) {
            ParentUser parent = parentUserMapper.selectById(userId);
            if (parent == null) throw new VaccineException(ResultCodeEnum.USER_NOT_FOUND);
            if (!PasswordUtil.matches(oldPassword, parent.getPassword())) {
                throw new VaccineException(ResultCodeEnum.OLD_PASSWORD_ERROR);
            }
            parent.setPassword(PasswordUtil.encode(newPassword));
            parentUserMapper.updateById(parent);
        } else {
            throw new VaccineException(ResultCodeEnum.PARAM_ERROR);
        }
        log.info("用户修改密码成功: userId={}, userType={}", userId, userType);
    }
}
