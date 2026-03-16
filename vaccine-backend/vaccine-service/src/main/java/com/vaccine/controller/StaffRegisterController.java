package com.vaccine.controller;

import com.vaccine.common.result.Result;
import com.vaccine.model.dto.StaffRegisterDTO;
import com.vaccine.service.MedicalStaffService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 医护人员注册Controller（公开接口，无需登录）
 */
@Tag(name = "Medical Staff Registration")
@RestController
@RequestMapping("/api/staff")
public class StaffRegisterController {

    @Autowired
    private MedicalStaffService medicalStaffService;

    @Operation(summary = "医护人员自助注册")
    @PostMapping("/register")
    public Result<Void> register(@RequestBody StaffRegisterDTO dto) {
        medicalStaffService.registerStaff(dto);
        return Result.ok();
    }
}
