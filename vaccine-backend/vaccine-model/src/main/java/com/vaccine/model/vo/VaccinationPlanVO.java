package com.vaccine.model.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 接种计划VO
 */
@Data
public class VaccinationPlanVO {

    /**
     * 疫苗ID
     */
    private Long vaccineId;

    /**
     * 疫苗名称
     */
    private String vaccineName;

    /**
     * 疫苗类型 1-一类疫苗 2-二类疫苗
     */
    private Integer vaccineType;

    /**
     * 疫苗类型文本
     */
    private String vaccineTypeText;

    /**
     * 接种剂次
     */
    private Integer doseNumber;

    /**
     * 最小接种月龄
     */
    private Integer minAge;

    /**
     * 最大接种月龄
     */
    private Integer maxAge;

    /**
     * 剂次间隔天数
     */
    private Integer intervalDays;

    /**
     * 计划接种日期
     */
    private LocalDate plannedDate;

    /**
     * 接种状态 0-未接种 1-已预约 2-已完成
     */
    private Integer status;

    /**
     * 实际接种日期
     */
    private LocalDate actualDate;

    /**
     * 接种记录ID
     */
    private Long recordId;

    /**
     * 是否可预约
     */
    private Boolean canAppointment;

    /**
     * 提醒文本
     */
    private String reminderText;

    /**
     * 疫苗价格（元）
     */
    private BigDecimal price;

    /**
     * 规则说明
     */
    private String description;
}




