package com.vaccine.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.vaccine.common.annotation.RequireRole;
import com.vaccine.common.result.Result;
import com.vaccine.model.vo.CommunityCommentVO;
import com.vaccine.model.vo.CommunityPostVO;
import com.vaccine.service.CommunityCommentService;
import com.vaccine.service.CommunityPostService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 管理员端 - 社区管理Controller
 */
@RequireRole({"admin"})
@Slf4j
@Tag(name = "管理员端-社区管理")
@RestController
@RequestMapping("/admin/community")
public class AdminCommunityController {

    @Autowired
    private CommunityPostService communityPostService;

    @Autowired
    private CommunityCommentService communityCommentService;

    @Operation(summary = "分页查询帖子列表")
    @GetMapping("/post/page")
    public Result<IPage<CommunityPostVO>> getPostPage(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String title,
            @RequestParam(required = false) String authorName,
            @RequestParam(required = false) Integer isTop) {
        Page<CommunityPostVO> page = new Page<>(pageNum, pageSize);
        IPage<CommunityPostVO> result = communityPostService.getAdminPostPage(page, title, authorName, isTop);
        return Result.ok(result);
    }

    @Operation(summary = "删除帖子")
    @DeleteMapping("/post/{id}")
    public Result<Void> deletePost(@PathVariable Long id) {
        boolean success = communityPostService.adminDeletePost(id);
        return success ? Result.ok() : Result.fail("删除失败");
    }

    @Operation(summary = "置顶/取消置顶帖子")
    @PutMapping("/post/{id}/top")
    public Result<Void> topPost(@PathVariable Long id, @RequestParam Integer isTop) {
        boolean success = communityPostService.setTopStatus(id, isTop);
        return success ? Result.ok() : Result.fail("操作失败");
    }

    @Operation(summary = "隐藏帖子")
    @PutMapping("/post/{id}/hide")
    public Result<Void> hidePost(@PathVariable Long id) {
        boolean success = communityPostService.setPostStatus(id, 2);
        return success ? Result.ok() : Result.fail("操作失败");
    }

    @Operation(summary = "取消隐藏帖子")
    @PutMapping("/post/{id}/unhide")
    public Result<Void> unhidePost(@PathVariable Long id) {
        boolean success = communityPostService.setPostStatus(id, 1);
        return success ? Result.ok() : Result.fail("操作失败");
    }

    @Operation(summary = "分页查询评论列表")
    @GetMapping("/comment/page")
    public Result<IPage<CommunityCommentVO>> getCommentPage(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String content,
            @RequestParam(required = false) String userName) {
        Page<CommunityCommentVO> page = new Page<>(pageNum, pageSize);
        IPage<CommunityCommentVO> result = communityCommentService.getAdminCommentPage(page, content, userName);
        return Result.ok(result);
    }

    @Operation(summary = "删除评论")
    @DeleteMapping("/comment/{id}")
    public Result<Void> deleteComment(@PathVariable Long id) {
        boolean success = communityCommentService.adminDeleteComment(id);
        return success ? Result.ok() : Result.fail("删除失败");
    }
}
