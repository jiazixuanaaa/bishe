package com.vaccine.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vaccine.common.exception.BusinessException;
import com.vaccine.common.result.ResultCodeEnum;
import com.vaccine.mapper.MedicalStaffMapper;
import com.vaccine.model.dto.StaffRegisterDTO;
import com.vaccine.model.entity.MedicalStaff;
import com.vaccine.service.MedicalStaffService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * Medical Staff Service Implementation
 */
@Service
public class MedicalStaffServiceImpl extends ServiceImpl<MedicalStaffMapper, MedicalStaff> implements MedicalStaffService {

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Override
    public Page<MedicalStaff> pageQuery(Integer pageNum, Integer pageSize, String staffName, String department, Integer status) {
        Page<MedicalStaff> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<MedicalStaff> wrapper = new LambdaQueryWrapper<>();

        if (StringUtils.hasText(staffName)) {
            wrapper.like(MedicalStaff::getStaffName, staffName);
        }
        if (StringUtils.hasText(department)) {
            wrapper.eq(MedicalStaff::getDepartment, department);
        }
        if (status != null) {
            wrapper.eq(MedicalStaff::getStatus, status);
        }

        wrapper.orderByDesc(MedicalStaff::getCreateTime);
        return this.page(page, wrapper);
    }

    @Override
    public void addStaff(MedicalStaff staff) {
        // Check if username already exists
        LambdaQueryWrapper<MedicalStaff> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MedicalStaff::getUsername, staff.getUsername());
        if (this.count(wrapper) > 0) {
            throw new BusinessException(ResultCodeEnum.USER_ACCOUNT_EXIST);
        }

        // Encrypt password
        if (StringUtils.hasText(staff.getPassword())) {
            staff.setPassword(passwordEncoder.encode(staff.getPassword()));
        } else {
            // Default password: 123456
            staff.setPassword(passwordEncoder.encode("123456"));
        }

        // Set default status to enabled
        if (staff.getStatus() == null) {
            staff.setStatus(1);
        }

        this.save(staff);
    }

    @Override
    public void updateStaff(MedicalStaff staff) {
        // Do not update password here
        staff.setPassword(null);
        this.updateById(staff);
    }

    @Override
    public void resetPassword(Long staffId, String newPassword) {
        MedicalStaff staff = this.getById(staffId);
        if (staff == null) {
            throw new BusinessException(ResultCodeEnum.USER_ACCOUNT_NOT_EXIST);
        }

        staff.setPassword(passwordEncoder.encode(newPassword));
        this.updateById(staff);
    }

    @Override
    public void registerStaff(StaffRegisterDTO dto) {
        // 密码一致性校验
        if (!dto.getPassword().equals(dto.getConfirmPassword())) {
            throw new BusinessException(ResultCodeEnum.PASSWORD_NOT_MATCH);
        }

        // 用户名唯一校验
        LambdaQueryWrapper<MedicalStaff> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MedicalStaff::getUsername, dto.getUsername());
        if (this.count(wrapper) > 0) {
            throw new BusinessException(ResultCodeEnum.USER_ACCOUNT_EXIST);
        }

        // 手机号唯一校验
        LambdaQueryWrapper<MedicalStaff> phoneWrapper = new LambdaQueryWrapper<>();
        phoneWrapper.eq(MedicalStaff::getPhone, dto.getPhone());
        if (this.count(phoneWrapper) > 0) {
            throw new BusinessException(ResultCodeEnum.PHONE_ALREADY_EXISTS);
        }

        MedicalStaff staff = new MedicalStaff();
        staff.setUsername(dto.getUsername());
        staff.setPassword(passwordEncoder.encode(dto.getPassword()));
        staff.setStaffName(dto.getStaffName());
        staff.setPhone(dto.getPhone());
        staff.setIdCard(dto.getIdCard());
        staff.setGender(dto.getGender());
        staff.setDepartment(dto.getDepartment());
        staff.setTitle(dto.getTitle());
        staff.setClinicId(dto.getClinicId());
        staff.setStatus(2); // 待审核

        this.save(staff);
    }
}