package com.vaccine.model.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 购买的接种方案详情VO
 */
@Data
public class PurchasedPlanItemVO {

    /**
     * 详情ID
     */
    private Long id;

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
     * 疫苗类型文本
     */
    private String vaccineTypeText;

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
     * 状态文本
     */
    private String statusText;

    /**
     * 实际接种日期
     */
    private LocalDate vaccinatedDate;

    /**
     * 是否可预约（根据月龄和前置剂次判断）
     */
    private Boolean canAppointment;
}
