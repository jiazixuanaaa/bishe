package com.vaccine.model.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 购买的接种方案VO
 */
@Data
public class PurchasedPlanVO {

    /**
     * 方案ID
     */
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
     * 儿童姓名
     */
    private String childName;

    /**
     * 儿童月龄
     */
    private Integer ageInMonths;

    /**
     * 方案名称
     */
    private String planName;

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
     * 完成进度（百分比）
     */
    private Integer progress;

    /**
     * 状态 0-待支付 1-已支付 2-已取消 3-已完成
     */
    private Integer status;

    /**
     * 状态文本
     */
    private String statusText;

    /**
     * 支付时间
     */
    private LocalDateTime payTime;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 方案详情列表
     */
    private List<PurchasedPlanItemVO> items;

    /**
     * 免费疫苗数量
     */
    private Integer freeVaccineCount;

    /**
     * 收费疫苗数量
     */
    private Integer paidVaccineCount;
}
