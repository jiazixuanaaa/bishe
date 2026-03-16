package com.vaccine.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 接种方案模板详情实体
 */
@Data
@TableName("plan_template_item")
public class PlanTemplateItem {

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 方案模板ID
     */
    private Long templateId;

    /**
     * 疫苗类别（如：脊灰、百白破、肺炎等）
     */
    private String category;

    /**
     * 接种策略描述
     */
    private String strategy;

    /**
     * 关联的疫苗ID列表，逗号分隔
     */
    private String vaccineIds;

    /**
     * 是否必需 0-可选 1-必需
     */
    private Integer isRequired;

    /**
     * 排序
     */
    private Integer sortOrder;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
