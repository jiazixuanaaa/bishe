package com.vaccine.controller;

import com.vaccine.common.result.Result;
import com.vaccine.model.vo.VaccinationPlanVO;
import com.vaccine.service.VaccinationPlanService;
import com.vaccine.service.ChildProfileService;
import com.vaccine.model.vo.ChildProfileVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 接种计划Controller
 */
@Tag(name = "接种计划管理")
@RestController
@RequestMapping("/api/plan")
public class VaccinationPlanController {

    @Autowired
    private VaccinationPlanService vaccinationPlanService;

    @Autowired
    private ChildProfileService childProfileService;

    @Operation(summary = "生成儿童接种计划")
    @PostMapping("/generate/{childId}")
    public Result<List<VaccinationPlanVO>> generatePlan(@PathVariable Long childId) {
        List<VaccinationPlanVO> plan = vaccinationPlanService.generatePlan(childId);
        return Result.ok(plan);
    }

    @Operation(summary = "获取儿童接种计划")
    @GetMapping("/{childId}")
    public Result<List<VaccinationPlanVO>> getChildPlan(@PathVariable Long childId) {
        List<VaccinationPlanVO> plan = vaccinationPlanService.getChildPlan(childId);
        return Result.ok(plan);
    }

    @Operation(summary = "获取家长所有儿童的接种计划")
    @GetMapping("/parent/{parentId}")
    public Result<List<Map<String, Object>>> getParentChildrenPlans(@PathVariable Long parentId) {
        // 获取家长的所有儿童
        List<ChildProfileVO> children = childProfileService.getChildrenByParent(parentId);

        // 构建返回数据：每个儿童及其接种计划
        List<Map<String, Object>> result = new ArrayList<>();
        for (ChildProfileVO child : children) {
            Map<String, Object> item = new HashMap<>();
            item.put("child", child);
            item.put("plans", vaccinationPlanService.getChildPlan(child.getId()));
            result.add(item);
        }

        return Result.ok(result);
    }

    @Operation(summary = "获取即将到期的接种计划")
    @GetMapping("/upcoming/{childId}")
    public Result<List<VaccinationPlanVO>> getUpcomingPlans(@PathVariable Long childId,
                                                             @RequestParam(defaultValue = "7") Integer days) {
        List<VaccinationPlanVO> plans = vaccinationPlanService.getUpcomingPlans(childId, days);
        return Result.ok(plans);
    }
}



