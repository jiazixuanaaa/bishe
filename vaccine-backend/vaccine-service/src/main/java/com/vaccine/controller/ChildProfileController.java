package com.vaccine.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.vaccine.common.result.Result;
import com.vaccine.common.utils.JwtUtil;
import com.vaccine.model.dto.ChildProfileDTO;
import com.vaccine.model.query.ChildProfileQuery;
import com.vaccine.model.vo.ChildProfileVO;
import com.vaccine.service.ChildProfileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 儿童档案Controller
 */
@Tag(name = "儿童档案管理")
@RestController
@RequestMapping("/api/child")
public class ChildProfileController {

    @Autowired
    private ChildProfileService childProfileService;

    @Operation(summary = "添加儿童档案")
    @PostMapping("/add")
    public Result<Long> addChild(@RequestHeader("Authorization") String token,
                                  @RequestBody ChildProfileDTO dto) {
        // 从token获取父母ID
        String tokenStr = token.startsWith("Bearer ") ? token.substring(7) : token;
        Long parentId = JwtUtil.getUserId(tokenStr);

        Long childId = childProfileService.addChild(parentId, dto);
        return Result.ok(childId);
    }

    @Operation(summary = "更新儿童档案")
    @PutMapping("/{id}")
    public Result<Void> updateChild(@PathVariable Long id, @RequestBody ChildProfileDTO dto) {
        childProfileService.updateChild(id, dto);
        return Result.ok();
    }

    @Operation(summary = "删除儿童档案")
    @DeleteMapping("/{id}")
    public Result<Void> deleteChild(@RequestHeader("Authorization") String token,
                                     @PathVariable Long id) {
        // 从token获取父母ID
        String tokenStr = token.startsWith("Bearer ") ? token.substring(7) : token;
        Long parentId = JwtUtil.getUserId(tokenStr);

        childProfileService.deleteChild(id, parentId);
        return Result.ok();
    }

    @Operation(summary = "获取儿童档案详情")
    @GetMapping("/{id}")
    public Result<ChildProfileVO> getChildDetail(@PathVariable Long id) {
        ChildProfileVO vo = childProfileService.getChildDetail(id);
        return Result.ok(vo);
    }

    @Operation(summary = "查询家长名下的儿童列表")
    @GetMapping("/list/{parentId}")
    public Result<List<ChildProfileVO>> getChildrenByParent(@PathVariable Long parentId) {
        List<ChildProfileVO> list = childProfileService.getChildrenByParent(parentId);
        return Result.ok(list);
    }

    @Operation(summary = "分页查询儿童档案")
    @PostMapping("/page")
    public Result<Page<ChildProfileVO>> pageQuery(@RequestBody ChildProfileQuery query) {
        Page<ChildProfileVO> page = childProfileService.pageQuery(query);
        return Result.ok(page);
    }
}




