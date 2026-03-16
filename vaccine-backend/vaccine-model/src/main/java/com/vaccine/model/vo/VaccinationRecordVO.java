package com.vaccine.model.vo;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * 接种记录VO
 */
@Data
public class VaccinationRecordVO {

    /**
     * 主键ID
     */
    private Long id;

    /**
     * 儿童ID
     */
    private Long childId;

    /**
     * 儿童姓名
     */
    private String childName;

    /**
     * 疫苗ID
     */
    private Long vaccineId;

    /**
     * 疫苗名称
     */
    private String vaccineName;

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
     * 接种门诊名称
     */
    private String clinicName;

    /**
     * 接种医护ID
     */
    private Long staffId;

    /**
     * 接种医护姓名
     */
    private String staffName;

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
     * 状态 1-正常 2-补种 3-加强
     */
    private Integer status;

    /**
     * 状态文本
     */
    private String statusText;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;
}




