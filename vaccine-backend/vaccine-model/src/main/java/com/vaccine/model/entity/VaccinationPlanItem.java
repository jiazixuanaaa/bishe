package com.vaccine.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 接种方案详情表
 */
@Data
@TableName("vaccination_plan_item")
public class VaccinationPlanItem implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 方案ID
     */
    private Long planId;

    /**
     * 疫苗ID
     */
    private Long vaccineId;

    /**
     * 疫苗名称
     */
    private String vaccineName;

    /**
     * 疫苗类型 1-一类(免费) 2-二类(收费)
     */
    private Integer vaccineType;

    /**
     * 剂次
     */
    private Integer doseNumber;

    /**
     * 建议接种月龄
     */
    private Integer suggestedMonth;

    /**
     * 建议接种日期
     */
    private LocalDate suggestedDate;

    /**
     * 该剂次疫苗价格（元）
     */
    private BigDecimal vaccinePrice;

    /**
     * 状态 0-待接种 1-已接种 2-已跳过
     */
    private Integer status;

    /**
     * 实际接种日期
     */
    private LocalDate vaccinatedDate;

    /**
     * 关联的接种记录ID
     */
    private Long vaccinationRecordId;

    /**
     * 疫苗说明（来自vaccine_info表）
     */
    @TableField(exist = false)
    private String description;

    /**
     * 禁忌症（来自vaccine_info表）
     */
    @TableField(exist = false)
    private String contraindication;

    /**
     * 注意事项（来自vaccine_info表）
     */
    @TableField(exist = false)
    private String precautions;

    /**
     * 最大接种月龄（来自vaccine_info表）
     */
    @TableField(exist = false)
    private Integer maxMonth;

    /**
     * 排序
     */
    private Integer sortOrder;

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
}
