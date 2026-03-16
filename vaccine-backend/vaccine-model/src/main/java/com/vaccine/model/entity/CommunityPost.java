package com.vaccine.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 社区帖子表
 */
@Data
@TableName("community_post")
public class CommunityPost implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 发帖用户ID（家长ID）
     */
    private Long userId;

    /**
     * 用户昵称（冗余）
     */
    private String userName;

    /**
     * 用户头像（冗余）
     */
    private String userAvatar;

    /**
     * 帖子标题
     */
    private String title;

    /**
     * 帖子内容
     */
    private String content;

    /**
     * 图片URL列表，多个用逗号分隔
     */
    private String images;

    /**
     * 分类：育儿经验、疫苗咨询、健康知识、其他
     */
    private String category;

    /**
     * 浏览次数
     */
    private Integer viewCount;

    /**
     * 点赞数
     */
    private Integer likeCount;

    /**
     * 评论数
     */
    private Integer commentCount;

    /**
     * 状态 1-正常 2-隐藏 3-删除
     */
    private Integer status;

    /**
     * 是否置顶 0-否 1-是
     */
    private Integer isTop;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    /**
     * 逻辑删除 0-未删除 1-已删除
     */
    @TableLogic
    private Integer deleted;
}
