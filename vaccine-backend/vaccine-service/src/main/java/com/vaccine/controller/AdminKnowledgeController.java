package com.vaccine.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.vaccine.common.annotation.RequireRole;
import com.vaccine.common.result.Result;
import com.vaccine.model.entity.VaccineKnowledge;
import com.vaccine.service.VaccineKnowledgeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 管理员端 - 疫苗知识管理Controller
 */
@RequireRole({"admin"})
@Slf4j
@Tag(name = "管理员端-疫苗知识管理")
@RestController
@RequestMapping("/admin/knowledge")
public class AdminKnowledgeController {

    @Autowired
    private VaccineKnowledgeService vaccineKnowledgeService;

    @Operation(summary = "分页查询知识列表")
    @GetMapping("/page")
    public Result<IPage<VaccineKnowledge>> getPage(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String title,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) Integer status) {
        Page<VaccineKnowledge> page = new Page<>(pageNum, pageSize);
        IPage<VaccineKnowledge> result = vaccineKnowledgeService.getAdminPage(page, title, category, status);
        return Result.ok(result);
    }

    @Operation(summary = "获取知识详情")
    @GetMapping("/{id}")
    public Result<VaccineKnowledge> getDetail(@PathVariable Long id) {
        VaccineKnowledge knowledge = vaccineKnowledgeService.getById(id);
        if (knowledge == null) {
            return Result.fail("知识不存在");
        }
        return Result.ok(knowledge);
    }

    @Operation(summary = "新增知识")
    @PostMapping
    public Result<Void> add(@RequestBody VaccineKnowledge knowledge) {
        boolean success = vaccineKnowledgeService.save(knowledge);
        return success ? Result.ok() : Result.fail("新增失败");
    }

    @Operation(summary = "更新知识")
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody VaccineKnowledge knowledge) {
        knowledge.setId(id);
        boolean success = vaccineKnowledgeService.updateById(knowledge);
        return success ? Result.ok() : Result.fail("更新失败");
    }

    @Operation(summary = "删除知识")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        boolean success = vaccineKnowledgeService.removeById(id);
        return success ? Result.ok() : Result.fail("删除失败");
    }

    @Operation(summary = "发布/下架知识")
    @PutMapping("/{id}/publish")
    public Result<Void> publish(@PathVariable Long id, @RequestParam Integer status) {
        VaccineKnowledge knowledge = new VaccineKnowledge();
        knowledge.setId(id);
        knowledge.setStatus(status);
        boolean success = vaccineKnowledgeService.updateById(knowledge);
        return success ? Result.ok() : Result.fail("操作失败");
    }
}
