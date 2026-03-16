package com.vaccine.model.query;

import lombok.Data;

import java.time.LocalDate;

/**
 * 接种记录查询对象
 */
@Data
public class VaccinationRecordQuery {

    /**
     * 当前页
     */
    private Integer pageNum = 1;

    /**
     * 每页大小
     */
    private Integer pageSize = 10;

    /**
     * 儿童姓名（模糊查询）
     */
    private String childName;

    /**
     * 儿童ID
     */
    private Long childId;

    /**
     * 疫苗ID
     */
    private Long vaccineId;

    /**
     * 接种日期-开始
     */
    private LocalDate vaccinationDateStart;

    /**
     * 接种日期-结束
     */
    private LocalDate vaccinationDateEnd;

    /**
     * 接种医护ID
     */
    private Long staffId;

    /**
     * 门诊ID
     */
    private Long clinicId;

    /**
     * 状态
     */
    private Integer status;
}




