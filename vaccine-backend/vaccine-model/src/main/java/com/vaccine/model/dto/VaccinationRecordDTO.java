package com.vaccine.model.dto;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * 接种记录DTO
 */
@Data
public class VaccinationRecordDTO {

    /**
     * 预约ID（如果是从预约转接种）
     */
    private Long appointmentId;

    /**
     * 儿童ID
     */
    private Long childId;

    /**
     * 疫苗ID
     */
    private Long vaccineId;

    /**
     * 接种剂次
     */
    private Integer doseNumber;

    /**
     * 疫苗批号
     */
    private String batchNumber;

    /**
     * 接种日期
     */
    private LocalDate vaccinationDate;

    /**
     * 接种时间
     */
    private LocalTime vaccinationTime;

    /**
     * 接种门诊ID
     */
    private Long clinicId;

    /**
     * 接种部位
     */
    private String injectionSite;

    /**
     * 不良反应
     */
    private String reaction;

    /**
     * 备注
     */
    private String remark;

    /**
     * 下一针提醒日期
     */
    private LocalDate nextDoseDate;

    /**
     * 状态 1-正常 2-补种 3-加强
     */
    private Integer status;

    /**
     * 收费金额（如果有预约，用于同时完成收费登记）
     */
    private java.math.BigDecimal paymentAmount;
}




