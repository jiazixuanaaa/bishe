package com.vaccine.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 疫苗知识库实体
 */
@Data
@TableName("vaccine_knowledge")
public class VaccineKnowledge {

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 标题
     */
    private String title;

    /**
     * 摘要
     */
    private String summary;

    /**
     * 内容（富文本）
     */
    private String content;

    /**
     * 封面图片URL
     */
    private String coverImage;

    /**
     * 分类：1-疫苗科普 2-接种须知 3-常见问题 4-不良反应 5-育儿知识
     */
    private Integer category;

    /**
     * 关联疫苗ID（可选）
     */
    private Long vaccineId;

    /**
     * 阅读量
     */
    private Integer viewCount;

    /**
     * 排序
     */
    private Integer sortOrder;

    /**
     * 状态：0-下架 1-上架
     */
    private Integer status;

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
     * 逻辑删除
     */
    @TableLogic
    private Integer deleted;
}
