package com.vaccine.controller;

import com.vaccine.common.result.Result;
import com.vaccine.model.entity.VaccinationPlan;
import com.vaccine.model.vo.PlanTemplateVO;
import com.vaccine.service.PlanTemplateService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 方案模板接口（小程序端）
 */
@Tag(name = "方案模板接口")
@RestController
@RequestMapping("/api/plan-template")
public class PlanTemplateController {

    @Autowired
    private PlanTemplateService planTemplateService;

    @Operation(summary = "获取所有方案模板列表")
    @GetMapping("/list")
    public Result<List<PlanTemplateVO>> getAllTemplates() {
        List<PlanTemplateVO> templates = planTemplateService.getAllTemplates();
        return Result.ok(templates);
    }

    @Operation(summary = "获取方案模板详情")
    @GetMapping("/detail/{templateId}")
    public Result<PlanTemplateVO> getTemplateDetail(@PathVariable Long templateId) {
        PlanTemplateVO template = planTemplateService.getTemplateDetail(templateId);
        return Result.ok(template);
    }

    @Operation(summary = "根据编码获取方案模板")
    @GetMapping("/code/{templateCode}")
    public Result<PlanTemplateVO> getTemplateByCode(@PathVariable String templateCode) {
        PlanTemplateVO template = planTemplateService.getTemplateByCode(templateCode);
        return Result.ok(template);
    }

    @Operation(summary = "将方案模板应用到儿童")
    @PostMapping("/apply")
    public Result<VaccinationPlan> applyTemplateToChild(
            @RequestParam Long childId,
            @RequestParam String templateCode) {
        VaccinationPlan plan = planTemplateService.applyTemplateToChild(childId, templateCode);
        return Result.ok(plan);
    }

    @Operation(summary = "模拟支付接种计划")
    @PostMapping("/pay/{planId}")
    public Result<VaccinationPlan> payPlan(@PathVariable Long planId) {
        VaccinationPlan plan = planTemplateService.payPlan(planId);
        return Result.ok(plan);
    }

    @Operation(summary = "获取家长所有儿童的已购买方案")
    @GetMapping("/purchased/{parentId}")
    public Result<List<Map<String, Object>>> getChildrenPurchasedPlans(@PathVariable Long parentId) {
        List<Map<String, Object>> result = planTemplateService.getChildrenPurchasedPlansWithChildren(parentId);
        return Result.ok(result);
    }

    @Operation(summary = "获取方案详情及疫苗列表")
    @GetMapping("/plan-detail/{planId}")
    public Result<Map<String, Object>> getPlanDetailWithItems(@PathVariable Long planId) {
        Map<String, Object> result = planTemplateService.getPlanDetailWithItems(planId);
        return Result.ok(result);
    }
}
