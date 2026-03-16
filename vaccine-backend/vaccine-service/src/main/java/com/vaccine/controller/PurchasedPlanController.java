package com.vaccine.controller;

import com.vaccine.common.result.Result;
import com.vaccine.common.utils.JwtUtil;
import com.vaccine.model.vo.PurchasedPlanVO;
import com.vaccine.service.PurchasedPlanService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 接种方案Controller
 */
@Tag(name = "接种方案管理")
@RestController
@RequestMapping("/api/plan")
public class PurchasedPlanController {

    @Autowired
    private PurchasedPlanService purchasedPlanService;

    @Operation(summary = "预览方案（获取价格和疫苗列表）")
    @GetMapping("/preview")
    public Result<PurchasedPlanVO> previewPlan(
            @RequestParam Long childId,
            @RequestParam(required = false, defaultValue = "true") Boolean includeType2) {
        PurchasedPlanVO vo = purchasedPlanService.previewPlan(childId, includeType2);
        return Result.ok(vo);
    }

    @Operation(summary = "创建方案")
    @PostMapping("/create")
    public Result<Long> createPlan(
            @RequestHeader("Authorization") String token,
            @RequestParam Long childId,
            @RequestParam(required = false, defaultValue = "true") Boolean includeType2) {
        String tokenStr = token.startsWith("Bearer ") ? token.substring(7) : token;
        Long parentId = JwtUtil.getUserId(tokenStr);

        Long planId = purchasedPlanService.createPlan(parentId, childId, includeType2);
        return Result.ok(planId);
    }

    @Operation(summary = "支付方案")
    @PostMapping("/pay/{planId}")
    public Result<Void> payPlan(
            @RequestHeader("Authorization") String token,
            @PathVariable Long planId) {
        String tokenStr = token.startsWith("Bearer ") ? token.substring(7) : token;
        Long parentId = JwtUtil.getUserId(tokenStr);

        purchasedPlanService.payPlan(planId, parentId);
        return Result.ok();
    }

    @Operation(summary = "取消方案")
    @PostMapping("/cancel/{planId}")
    public Result<Void> cancelPlan(
            @RequestHeader("Authorization") String token,
            @PathVariable Long planId) {
        String tokenStr = token.startsWith("Bearer ") ? token.substring(7) : token;
        Long parentId = JwtUtil.getUserId(tokenStr);

        purchasedPlanService.cancelPlan(planId, parentId);
        return Result.ok();
    }

    @Operation(summary = "获取方案详情")
    @GetMapping("/detail/{planId}")
    public Result<PurchasedPlanVO> getPlanDetail(@PathVariable Long planId) {
        PurchasedPlanVO vo = purchasedPlanService.getPlanDetail(planId);
        return Result.ok(vo);
    }

    @Operation(summary = "获取我的方案列表")
    @GetMapping("/my-plans")
    public Result<List<PurchasedPlanVO>> getMyPlans(
            @RequestHeader("Authorization") String token) {
        String tokenStr = token.startsWith("Bearer ") ? token.substring(7) : token;
        Long parentId = JwtUtil.getUserId(tokenStr);

        List<PurchasedPlanVO> list = purchasedPlanService.getParentPlans(parentId);
        return Result.ok(list);
    }

    @Operation(summary = "获取儿童的有效方案")
    @GetMapping("/child-active/{childId}")
    public Result<PurchasedPlanVO> getChildActivePlan(@PathVariable Long childId) {
        PurchasedPlanVO vo = purchasedPlanService.getChildActivePlan(childId);
        return Result.ok(vo);
    }
}
