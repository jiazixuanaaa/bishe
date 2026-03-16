package com.vaccine.controller;

import com.vaccine.common.result.Result;
import com.vaccine.model.entity.VaccineKnowledge;
import com.vaccine.service.VaccineKnowledgeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 疫苗知识库Controller
 */
@Slf4j
@Tag(name = "疫苗知识库")
@RestController
@RequestMapping("/api/knowledge")
public class VaccineKnowledgeController {

    @Autowired
    private VaccineKnowledgeService vaccineKnowledgeService;

    @Operation(summary = "获取知识库列表")
    @GetMapping("/list")
    public Result<List<VaccineKnowledge>> getList(
            @RequestParam(required = false) Integer category) {
        List<VaccineKnowledge> list = vaccineKnowledgeService.getPublishedList(category);
        return Result.ok(list);
    }

    @Operation(summary = "获取知识详情")
    @GetMapping("/{id}")
    public Result<VaccineKnowledge> getDetail(@PathVariable Long id) {
        VaccineKnowledge knowledge = vaccineKnowledgeService.getDetailAndIncrementView(id);
        if (knowledge == null) {
            return Result.fail("文章不存在或已下架");
        }
        return Result.ok(knowledge);
    }

    @Operation(summary = "获取推荐文章")
    @GetMapping("/recommend")
    public Result<List<VaccineKnowledge>> getRecommend(
            @RequestParam(defaultValue = "5") int limit) {
        List<VaccineKnowledge> list = vaccineKnowledgeService.getRecommendList(limit);
        return Result.ok(list);
    }
}
