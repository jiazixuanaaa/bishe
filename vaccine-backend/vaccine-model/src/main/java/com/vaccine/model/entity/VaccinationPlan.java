package com.vaccine.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 接种方案表
 */
@Data
@TableName("vaccination_plan")
public class VaccinationPlan implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 方案编号
     */
    private String planNo;

    /**
     * 儿童ID
     */
    private Long childId;

    /**
     * 家长ID
     */
    private Long parentId;

    /**
     * 方案名称
     */
    private String planName;

    /**
     * 方案模板编码（用于判断是否重复购买）
     */
    private String templateCode;

    /**
     * 基础价格（元）
     */
    private BigDecimal basePrice;

    /**
     * 疫苗费用（元）
     */
    private BigDecimal vaccinePrice;

    /**
     * 方案总价（元）
     */
    private BigDecimal totalPrice;

    /**
     * 疫苗总数
     */
    private Integer totalVaccines;

    /**
     * 已完成疫苗数
     */
    private Integer completedVaccines;

    /**
     * 状态 0-待支付 1-已支付 2-已取消 3-已完成
     */
    private Integer status;

    /**
     * 支付时间
     */
    private LocalDateTime payTime;

    /**
     * 完成时间
     */
    private LocalDateTime completeTime;

    /**
     * 备注
     */
    private String remark;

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
