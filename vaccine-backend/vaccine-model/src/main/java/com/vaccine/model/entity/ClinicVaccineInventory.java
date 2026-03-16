package com.vaccine.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 门诊疫苗库存表
 */
@Data
@TableName("clinic_vaccine_inventory")
public class ClinicVaccineInventory implements Serializable {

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
     * 疫苗名称（冗余）
     */
    private String vaccineName;

    /**
     * 批次号
     */
    private String batchNumber;

    /**
     * 生产厂家
     */
    private String manufacturer;

    /**
     * 生产日期
     */
    private LocalDate productionDate;

    /**
     * 有效期至
     */
    private LocalDate expiryDate;

    /**
     * 总库存数量
     */
    private Integer totalQuantity;

    /**
     * 可用数量
     */
    private Integer availableQuantity;

    /**
     * 预约占用数量
     */
    private Integer reservedQuantity;

    /**
     * 已使用数量
     */
    private Integer usedQuantity;

    /**
     * 单价
     */
    private BigDecimal unitPrice;

    /**
     * 存储位置
     */
    private String storageLocation;

    /**
     * 存储温度要求
     */
    private String storageTemperature;

    /**
     * 状态 0-停用 1-正常 2-即将过期 3-已过期
     */
    private Integer status;

    /**
     * 低库存阈值
     */
    private Integer lowStockThreshold;

    /**
     * 备注
     */
    private String remark;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;

    /**
     * 逻辑删除 0-未删除 1-已删除
     */
    private Integer deleted;
}
