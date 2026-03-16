package com.vaccine.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.vaccine.common.annotation.RequireRole;
import com.vaccine.common.result.Result;
import com.vaccine.model.entity.MedicalStaff;
import com.vaccine.service.MedicalStaffService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * Medical Staff Controller
 */
@RequireRole({"admin"})
@Tag(name = "Medical Staff Management")
@RestController
@RequestMapping("/api/staff")
public class MedicalStaffController {

    @Autowired
    private MedicalStaffService medicalStaffService;

    @Operation(summary = "Page query for medical staff")
    @GetMapping("/page")
    public Result<Page<MedicalStaff>> pageQuery(@RequestParam(defaultValue = "1") Integer pageNum,
                                                 @RequestParam(defaultValue = "10") Integer pageSize,
                                                 @RequestParam(required = false) String staffName,
                                                 @RequestParam(required = false) String department,
                                                 @RequestParam(required = false) Integer status) {
        Page<MedicalStaff> page = medicalStaffService.pageQuery(pageNum, pageSize, staffName, department, status);
        // Clear password field for security
        page.getRecords().forEach(staff -> staff.setPassword(null));
        return Result.ok(page);
    }

    @Operation(summary = "Get medical staff detail")
    @GetMapping("/{id}")
    public Result<MedicalStaff> getDetail(@PathVariable Long id) {
        MedicalStaff staff = medicalStaffService.getById(id);
        if (staff != null) {
            staff.setPassword(null);
        }
        return Result.ok(staff);
    }

    @Operation(summary = "Add medical staff")
    @PostMapping
    public Result<Void> addStaff(@RequestBody MedicalStaff staff) {
        medicalStaffService.addStaff(staff);
        return Result.ok();
    }

    @Operation(summary = "Update medical staff")
    @PutMapping
    public Result<Void> updateStaff(@RequestBody MedicalStaff staff) {
        medicalStaffService.updateStaff(staff);
        return Result.ok();
    }

    @Operation(summary = "Delete medical staff")
    @DeleteMapping("/{id}")
    public Result<Void> deleteStaff(@PathVariable Long id) {
        medicalStaffService.removeById(id);
        return Result.ok();
    }

    @Operation(summary = "Update status")
    @PutMapping("/{id}/status")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        MedicalStaff staff = new MedicalStaff();
        staff.setId(id);
        staff.setStatus(status);
        medicalStaffService.updateById(staff);
        return Result.ok();
    }

    @Operation(summary = "Reset password")
    @PutMapping("/{id}/password")
    public Result<Void> resetPassword(@PathVariable Long id, @RequestParam String newPassword) {
        medicalStaffService.resetPassword(id, newPassword);
        return Result.ok();
    }
}