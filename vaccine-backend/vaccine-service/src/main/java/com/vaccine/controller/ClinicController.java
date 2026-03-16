package com.vaccine.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.vaccine.common.result.Result;
import com.vaccine.model.entity.ClinicInfo;
import com.vaccine.service.ClinicInfoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 门诊信息Controller
 */
@Tag(name = "门诊信息管理")
@RestController
@RequestMapping("/api/clinic")
public class ClinicController {

    @Autowired
    private ClinicInfoService clinicInfoService;

    @Operation(summary = "获取所有启用的门诊列表")
    @GetMapping("/enabled")
    public Result<List<ClinicInfo>> getEnabledClinics() {
        List<ClinicInfo> list = clinicInfoService.getEnabledClinics();
        return Result.ok(list);
    }

    @Operation(summary = "根据区域查询门诊")
    @GetMapping("/area")
    public Result<List<ClinicInfo>> getClinicsByArea(@RequestParam(required = false) String province,
                                                      @RequestParam(required = false) String city,
                                                      @RequestParam(required = false) String district) {
        List<ClinicInfo> list = clinicInfoService.getClinicsByArea(province, city, district);
        return Result.ok(list);
    }

    @Operation(summary = "获取门诊详情")
    @GetMapping("/{id}")
    public Result<ClinicInfo> getClinicDetail(@PathVariable Long id) {
        ClinicInfo clinic = clinicInfoService.getById(id);
        return Result.ok(clinic);
    }

    @Operation(summary = "分页查询门诊")
    @GetMapping("/page")
    public Result<Page<ClinicInfo>> pageQuery(@RequestParam(defaultValue = "1") Integer pageNum,
                                               @RequestParam(defaultValue = "10") Integer pageSize,
                                               @RequestParam(required = false) String clinicName,
                                               @RequestParam(required = false) String city) {
        Page<ClinicInfo> page = clinicInfoService.pageQuery(pageNum, pageSize, clinicName, city);
        return Result.ok(page);
    }

    @Operation(summary = "新增门诊")
    @PostMapping
    public Result<Void> addClinic(@RequestBody ClinicInfo clinicInfo) {
        clinicInfoService.save(clinicInfo);
        return Result.ok();
    }

    @Operation(summary = "修改门诊")
    @PutMapping
    public Result<Void> updateClinic(@RequestBody ClinicInfo clinicInfo) {
        clinicInfoService.updateById(clinicInfo);
        return Result.ok();
    }

    @Operation(summary = "删除门诊")
    @DeleteMapping("/{id}")
    public Result<Void> deleteClinic(@PathVariable Long id) {
        clinicInfoService.removeById(id);
        return Result.ok();
    }

    @Operation(summary = "修改门诊状态")
    @PutMapping("/{id}/status")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        ClinicInfo clinicInfo = new ClinicInfo();
        clinicInfo.setId(id);
        clinicInfo.setStatus(status);
        clinicInfoService.updateById(clinicInfo);
        return Result.ok();
    }
}



