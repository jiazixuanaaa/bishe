package com.vaccine.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 库存预警记录表
 */
@Data
@TableName("inventory_alert")
public class InventoryAlert implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 门诊ID
     */
    private Long clinicId;

    /**
     * 疫苗ID
     */
    private Long vaccineId;

    /**
     * 疫苗名称
     */
    private String vaccineName;

    /**
     * 预警类型 1-低库存 2-即将过期 3-已过期 4-缺货
     */
    private Integer alertType;

    /**
     * 当前库存
     */
    private Integer currentQuantity;

    /**
     * 阈值数量
     */
    private Integer thresholdQuantity;

    /**
     * 过期日期
     */
    private LocalDate expiryDate;

    /**
     * 预警级别 1-提醒 2-警告 3-严重
     */
    private Integer alertLevel;

    /**
     * 处理状态 0-未处理 1-已处理 2-已忽略
     */
    private Integer status;

    /**
     * 处理人ID
     */
    private Long handlerId;

    /**
     * 处理时间
     */
    private LocalDateTime handleTime;

    /**
     * 处理备注
     */
    private String handleRemark;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}
