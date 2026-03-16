package com.vaccine.model.vo;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 预约记录VO
 */
@Data
public class AppointmentVO {

    /**
     * 主键ID
     */
    private Long id;

    /**
     * 预约单号
     */
    private String appointmentNo;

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
     * 门诊ID
     */
    private Long clinicId;

    /**
     * 门诊名称
     */
    private String clinicName;

    /**
     * 门诊地址
     */
    private String clinicAddress;

    /**
     * 预约日期
     */
    private LocalDate appointmentDate;

    /**
     * 预约时段
     */
    private String timeSlot;

    /**
     * 预约类型 1-在线预约 2-现场预约
     */
    private Integer appointmentType;

    /**
     * 状态 1-待接种 2-已完成 3-已取消 4-已改期 5-已过期
     */
    private Integer status;

    /**
     * 状态文本
     */
    private String statusText;

    /**
     * 取消原因
     */
    private String cancelReason;

    /**
     * 备注
     */
    private String remark;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;
}




