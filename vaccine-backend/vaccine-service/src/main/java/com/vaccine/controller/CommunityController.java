package com.vaccine.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.vaccine.common.annotation.RequireRole;
import com.vaccine.common.result.Result;
import com.vaccine.model.dto.CommunityCommentDTO;
import com.vaccine.model.dto.CommunityPostDTO;
import com.vaccine.model.vo.CommunityCommentVO;
import com.vaccine.model.vo.CommunityPostVO;
import com.vaccine.service.CommunityCommentService;
import com.vaccine.service.CommunityPostService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

/**
 * 社区功能控制器
 */
@Tag(name = "社区功能")
@RestController
@RequestMapping("/api/community")
public class CommunityController {

    @Autowired
    private CommunityPostService communityPostService;

    @Autowired
    private CommunityCommentService communityCommentService;

    /**
     * 发布帖子
     */
    @RequireRole({"parent"})
    @Operation(summary = "发布帖子")
    @PostMapping("/post")
    public Result<Long> createPost(HttpServletRequest request,
                                    @RequestBody CommunityPostDTO dto) {
        Long userId = (Long) request.getAttribute("currentUserId");
        Long postId = communityPostService.createPost(userId, dto);
        return Result.ok(postId);
    }

    /**
     * 获取帖子列表
     */
    @Operation(summary = "获取帖子列表")
    @GetMapping("/post/list")
    public Result<Page<CommunityPostVO>> getPostList(@RequestParam(defaultValue = "1") Integer pageNum,
                                                       @RequestParam(defaultValue = "10") Integer pageSize,
                                                       @RequestParam(required = false) String category,
                                                       @RequestParam(defaultValue = "latest") String sortBy,
                                                       HttpServletRequest request) {
        Long currentUserId = (Long) request.getAttribute("currentUserId");
        Page<CommunityPostVO> page = communityPostService.getPostList(pageNum, pageSize, category, sortBy, currentUserId);
        return Result.ok(page);
    }

    /**
     * 获取帖子详情
     */
    @Operation(summary = "获取帖子详情")
    @GetMapping("/post/{postId}")
    public Result<CommunityPostVO> getPostDetail(@PathVariable Long postId,
                                                   HttpServletRequest request,
                                                   @RequestParam(value = "incrementView", defaultValue = "true") Boolean incrementView) {
        Long currentUserId = (Long) request.getAttribute("currentUserId");
        CommunityPostVO post = communityPostService.getPostDetail(postId, currentUserId, incrementView);
        return Result.ok(post);
    }

    /**
     * 删除帖子
     */
    @RequireRole({"parent"})
    @Operation(summary = "删除帖子")
    @DeleteMapping("/post/{postId}")
    public Result<Void> deletePost(@PathVariable Long postId,
                                    HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("currentUserId");
        communityPostService.deletePost(postId, userId);
        return Result.ok();
    }

    /**
     * 点赞/取消点赞帖子
     */
    @RequireRole({"parent"})
    @Operation(summary = "点赞/取消点赞帖子")
    @PostMapping("/post/{postId}/like")
    public Result<Void> togglePostLike(@PathVariable Long postId,
                                        HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("currentUserId");
        communityPostService.toggleLike(postId, userId);
        return Result.ok();
    }

    /**
     * 发表评论
     */
    @RequireRole({"parent"})
    @Operation(summary = "发表评论")
    @PostMapping("/comment")
    public Result<Long> addComment(HttpServletRequest request,
                                    @RequestBody CommunityCommentDTO dto) {
        Long userId = (Long) request.getAttribute("currentUserId");
        Long commentId = communityCommentService.addComment(userId, dto);
        return Result.ok(commentId);
    }

    /**
     * 获取帖子的评论列表
     */
    @Operation(summary = "获取帖子的评论列表")
    @GetMapping("/comment/list/{postId}")
    public Result<List<CommunityCommentVO>> getCommentsByPostId(@PathVariable Long postId,
                                                                  HttpServletRequest request) {
        Long currentUserId = (Long) request.getAttribute("currentUserId");
        List<CommunityCommentVO> comments = communityCommentService.getCommentsByPostId(postId, currentUserId);
        return Result.ok(comments);
    }

    /**
     * 删除评论
     */
    @RequireRole({"parent"})
    @Operation(summary = "删除评论")
    @DeleteMapping("/comment/{commentId}")
    public Result<Void> deleteComment(@PathVariable Long commentId,
                                       HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("currentUserId");
        communityCommentService.deleteComment(commentId, userId);
        return Result.ok();
    }

    /**
     * 点赞/取消点赞评论
     */
    @RequireRole({"parent"})
    @Operation(summary = "点赞/取消点赞评论")
    @PostMapping("/comment/{commentId}/like")
    public Result<Void> toggleCommentLike(@PathVariable Long commentId,
                                           HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("currentUserId");
        communityCommentService.toggleLike(commentId, userId);
        return Result.ok();
    }
}
