package com.vaccine.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.vaccine.model.dto.StaffRegisterDTO;
import com.vaccine.model.entity.MedicalStaff;

/**
 * Medical Staff Service Interface
 */
public interface MedicalStaffService extends IService<MedicalStaff> {

    /**
     * Page query for medical staff
     */
    Page<MedicalStaff> pageQuery(Integer pageNum, Integer pageSize, String staffName, String department, Integer status);

    /**
     * Add medical staff (with password encryption)
     */
    void addStaff(MedicalStaff staff);

    /**
     * Update medical staff
     */
    void updateStaff(MedicalStaff staff);

    /**
     * Reset password
     */
    void resetPassword(Long staffId, String newPassword);

    /**
     * 医护人员自助注册（待审核）
     */
    void registerStaff(StaffRegisterDTO dto);
}