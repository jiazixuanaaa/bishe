package com.vaccine.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * 接种记录表
 */
@Data
@TableName("vaccination_record")
public class VaccinationRecord implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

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
     * 下一针提醒日期
     */
    private LocalDate nextDoseDate;

    /**
     * 状态 1-正常 2-补种 3-加强
     */
    private Integer status;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    /**
     * 逻辑删除 0-未删除 1-已删除
     */
    @TableLogic
    private Integer deleted;
}




