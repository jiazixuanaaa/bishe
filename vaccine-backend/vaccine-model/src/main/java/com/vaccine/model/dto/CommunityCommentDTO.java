package com.vaccine.model.dto;

import lombok.Data;

/**
 * 社区评论DTO
 */
@Data
public class CommunityCommentDTO {

    /**
     * 帖子ID
     */
    private Long postId;

    /**
     * 评论内容
     */
    private String content;

    /**
     * 父评论ID（回复评论时使用）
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
}
