package com.vaccine.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.vaccine.common.annotation.RequireRole;
import com.vaccine.common.result.Result;
import com.vaccine.model.entity.VaccinationPlanRule;
import com.vaccine.service.VaccinationPlanRuleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Vaccination Plan Rule Controller
 */
@RequireRole({"admin"})
@Tag(name = "Vaccination Plan Rule Management")
@RestController
@RequestMapping("/api/plan-rule")
public class VaccinationPlanRuleController {

    @Autowired
    private VaccinationPlanRuleService vaccinationPlanRuleService;

    @Operation(summary = "Page query for plan rules")
    @GetMapping("/page")
    public Result<Page<VaccinationPlanRule>> pageQuery(@RequestParam(defaultValue = "1") Integer pageNum,
                                                         @RequestParam(defaultValue = "10") Integer pageSize,
                                                         @RequestParam(required = false) Long vaccineId,
                                                         @RequestParam(required = false) Integer doseNumber) {
        Page<VaccinationPlanRule> page = vaccinationPlanRuleService.pageQuery(pageNum, pageSize, vaccineId, doseNumber);
        return Result.ok(page);
    }

    @Operation(summary = "Get plan rule detail")
    @GetMapping("/{id}")
    public Result<VaccinationPlanRule> getDetail(@PathVariable Long id) {
        VaccinationPlanRule rule = vaccinationPlanRuleService.getById(id);
        return Result.ok(rule);
    }

    @Operation(summary = "Get rules by vaccine ID")
    @GetMapping("/vaccine/{vaccineId}")
    public Result<List<VaccinationPlanRule>> getByVaccineId(@PathVariable Long vaccineId) {
        List<VaccinationPlanRule> rules = vaccinationPlanRuleService.getByVaccineId(vaccineId);
        return Result.ok(rules);
    }

    @Operation(summary = "Add plan rule")
    @PostMapping
    public Result<Void> addRule(@RequestBody VaccinationPlanRule rule) {
        vaccinationPlanRuleService.save(rule);
        return Result.ok();
    }

    @Operation(summary = "Update plan rule")
    @PutMapping
    public Result<Void> updateRule(@RequestBody VaccinationPlanRule rule) {
        vaccinationPlanRuleService.updateById(rule);
        return Result.ok();
    }

    @Operation(summary = "Delete plan rule")
    @DeleteMapping("/{id}")
    public Result<Void> deleteRule(@PathVariable Long id) {
        vaccinationPlanRuleService.removeById(id);
        return Result.ok();
    }

    @Operation(summary = "Update plan rule status")
    @PutMapping("/{id}/status")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        VaccinationPlanRule rule = new VaccinationPlanRule();
        rule.setId(id);
        rule.setStatus(status);
        vaccinationPlanRuleService.updateById(rule);
        return Result.ok();
    }
}
