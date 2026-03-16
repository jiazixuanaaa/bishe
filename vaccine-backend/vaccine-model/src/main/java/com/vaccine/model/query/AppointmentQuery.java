package com.vaccine.model.query;

import lombok.Data;

import java.time.LocalDate;

/**
 * 预约查询对象
 */
@Data
public class AppointmentQuery {

    /**
     * 当前页
     */
    private Integer pageNum = 1;

    /**
     * 每页大小
     */
    private Integer pageSize = 10;

    /**
     * 预约单号
     */
    private String appointmentNo;

    /**
     * 家长ID
     */
    private Long parentId;

    /**
     * 儿童ID
     */
    private Long childId;

    /**
     * 儿童姓名
     */
    private String childName;

    /**
     * 门诊ID
     */
    private Long clinicId;

    /**
     * 预约日期-开始
     */
    private LocalDate appointmentDateStart;

    /**
     * 预约日期-结束
     */
    private LocalDate appointmentDateEnd;

    /**
     * 状态
     */
    private Integer status;
}




