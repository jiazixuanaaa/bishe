package com.vaccine.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 接种方案模板实体
 */
@Data
@TableName("plan_template")
public class PlanTemplate {

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 方案编码
     */
    private String templateCode;

    /**
     * 方案名称
     */
    private String templateName;

    /**
     * 目标人群
     */
    private String targetAudience;

    /**
     * 方案描述/核心特点
     */
    private String description;

    /**
     * 最少针次
     */
    private Integer totalShotsMin;

    /**
     * 最多针次
     */
    private Integer totalShotsMax;

    /**
     * 最低价格（元）
     */
    private BigDecimal priceMin;

    /**
     * 最高价格（元）
     */
    private BigDecimal priceMax;

    /**
     * 推荐指数 1-5星
     */
    private Integer recommendLevel;

    /**
     * 排序
     */
    private Integer sortOrder;

    /**
     * 图标名称
     */
    private String icon;

    /**
     * 主题色
     */
    private String color;

    /**
     * 状态 0-停用 1-启用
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
