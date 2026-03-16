package com.vaccine.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 接种计划规则表
 */
@Data
@TableName("vaccination_plan_rule")
public class VaccinationPlanRule implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 疫苗ID
     */
    private Long vaccineId;

    /**
     * 第几剂
     */
    private Integer doseNumber;

    /**
     * 年龄类型 1-天 2-月 3-年
     */
    private Integer ageType;

    /**
     * 年龄值
     */
    private Integer ageValue;

    /**
     * 规则说明
     */
    private String description;

    /**
     * 优先级（数字越小优先级越高）
     */
    private Integer priority;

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
     * 逻辑删除 0-未删除 1-已删除
     */
    @TableLogic
    private Integer deleted;
}




