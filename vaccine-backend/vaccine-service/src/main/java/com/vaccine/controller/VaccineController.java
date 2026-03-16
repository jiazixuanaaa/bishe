package com.vaccine.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.vaccine.common.result.Result;
import com.vaccine.model.dto.VaccineDTO;
import com.vaccine.model.entity.VaccineInfo;
import com.vaccine.service.VaccineInfoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 疫苗信息Controller
 */
@Tag(name = "疫苗信息管理")
@RestController
@RequestMapping("/api/vaccine")
public class VaccineController {

    @Autowired
    private VaccineInfoService vaccineInfoService;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Operation(summary = "添加疫苗")
    @PostMapping("/add")
    public Result<Void> addVaccine(@RequestBody VaccineDTO dto) {
        vaccineInfoService.addVaccine(dto);
        return Result.ok();
    }

    @Operation(summary = "更新疫苗信息")
    @PutMapping("/{id}")
    public Result<Void> updateVaccine(@PathVariable Long id, @RequestBody VaccineDTO dto) {
        vaccineInfoService.updateVaccine(id, dto);
        return Result.ok();
    }

    @Operation(summary = "删除疫苗")
    @DeleteMapping("/{id}")
    public Result<Void> deleteVaccine(@PathVariable Long id) {
        vaccineInfoService.deleteVaccine(id);
        return Result.ok();
    }

    @Operation(summary = "获取疫苗详情")
    @GetMapping("/{id}")
    public Result<VaccineInfo> getVaccineDetail(@PathVariable Long id) {
        VaccineInfo vaccine = vaccineInfoService.getById(id);
        return Result.ok(vaccine);
    }

    @Operation(summary = "获取所有启用的疫苗列表")
    @GetMapping("/enabled")
    public Result<List<VaccineInfo>> getEnabledVaccines() {
        List<VaccineInfo> list = vaccineInfoService.getEnabledVaccines();
        return Result.ok(list);
    }

    @Operation(summary = "获取所有疫苗列表")
    @GetMapping("/list")
    public Result<List<VaccineInfo>> getAllVaccines() {
        List<VaccineInfo> list = vaccineInfoService.list();
        return Result.ok(list);
    }

    @Operation(summary = "根据疫苗类型查询")
    @GetMapping("/type/{vaccineType}")
    public Result<List<VaccineInfo>> getVaccinesByType(@PathVariable Integer vaccineType) {
        List<VaccineInfo> list = vaccineInfoService.getVaccinesByType(vaccineType);
        return Result.ok(list);
    }

    @Operation(summary = "分页查询疫苗")
    @GetMapping("/page")
    public Result<Page<VaccineInfo>> pageQuery(@RequestParam(defaultValue = "1") Integer pageNum,
                                                @RequestParam(defaultValue = "10") Integer pageSize,
                                                @RequestParam(required = false) String vaccineName,
                                                @RequestParam(required = false) Integer vaccineType) {
        Page<VaccineInfo> page = vaccineInfoService.pageQuery(pageNum, pageSize, vaccineName, vaccineType);
        return Result.ok(page);
    }

    @Operation(summary = "根据疫苗ID和剂次获取批次号")
    @GetMapping("/batch")
    public Result<String> getBatchNumber(@RequestParam Long vaccineId,
                                         @RequestParam Integer doseNumber) {
        VaccineInfo vaccine = vaccineInfoService.getById(vaccineId);
        if (vaccine == null || vaccine.getBatchNumbers() == null) {
            return Result.ok(null);
        }
        try {
            Map<String, String> batchMap = objectMapper.readValue(
                vaccine.getBatchNumbers(),
                new TypeReference<Map<String, String>>() {}
            );
            String batchNumber = batchMap.get(String.valueOf(doseNumber));
            return Result.ok(batchNumber);
        } catch (Exception e) {
            return Result.ok(null);
        }
    }
}



