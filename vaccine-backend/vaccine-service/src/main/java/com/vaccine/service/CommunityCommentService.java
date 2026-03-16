package com.vaccine.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vaccine.model.dto.CommunityCommentDTO;
import com.vaccine.model.entity.CommunityComment;
import com.vaccine.model.vo.CommunityCommentVO;

import java.util.List;

/**
 * 社区评论服务接口
 */
public interface CommunityCommentService extends IService<CommunityComment> {

    /**
     * 发表评论
     */
    Long addComment(Long userId, CommunityCommentDTO dto);

    /**
     * 获取帖子的评论列表
     */
    List<CommunityCommentVO> getCommentsByPostId(Long postId, Long currentUserId);

    /**
     * 删除评论
     */
    void deleteComment(Long commentId, Long userId);

    /**
     * 点赞/取消点赞评论
     */
    void toggleLike(Long commentId, Long userId);

    /**
     * 管理员端分页查询评论
     */
    com.baomidou.mybatisplus.core.metadata.IPage<CommunityCommentVO> getAdminCommentPage(
            com.baomidou.mybatisplus.extension.plugins.pagination.Page<CommunityCommentVO> page,
            String content,
            String userName);

    /**
     * 管理员删除评论
     */
    boolean adminDeleteComment(Long id);
}
