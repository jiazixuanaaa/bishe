package com.vaccine.model.dto;

import lombok.Data;

import java.time.LocalDate;

/**
 * 预约DTO
 */
@Data
public class AppointmentDTO {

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
     * 门诊ID
     */
    private Long clinicId;

    /**
     * 号源ID
     */
    private Long slotId;

    /**
     * 预约日期
     */
    private LocalDate appointmentDate;

    /**
     * 预约时段
     */
    private String timeSlot;

    /**
     * 备注
     */
    private String remark;
}




