package com.vaccine.model.vo;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 社区评论VO
 */
@Data
public class CommunityCommentVO {

    /**
     * 主键ID
     */
    private Long id;

    /**
     * 帖子ID
     */
    private Long postId;

    /**
     * 评论用户ID
     */
    private Long userId;

    /**
     * 用户昵称
     */
    private String userName;

    /**
     * 用户头像
     */
    private String userAvatar;

    /**
     * 评论内容
     */
    private String content;

    /**
     * 父评论ID
     */
    private Long parentId;

    /**
     * 回复的用户ID
     */
    private Long replyToUserId;

    /**
     * 回复的用户昵称
     */
    private String replyToUserName;

    /**
     * 点赞数
     */
    private Integer likeCount;

    /**
     * 当前用户是否已点赞
     */
    private Boolean isLiked;

    /**
     * 回复列表（子评论）
     */
    private List<CommunityCommentVO> replies;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 帖子标题（用于管理端显示）
     */
    private String postTitle;
}
