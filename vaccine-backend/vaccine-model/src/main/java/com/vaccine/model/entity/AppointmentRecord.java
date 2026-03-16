package com.vaccine.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 预约记录表
 */
@Data
@TableName("appointment_record")
public class AppointmentRecord implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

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
     * 儿童姓名（冗余）
     */
    private String childName;

    /**
     * 疫苗ID
     */
    private Long vaccineId;

    /**
     * 疫苗名称（冗余）
     */
    private String vaccineName;

    /**
     * 疫苗批次号
     */
    private String batchNumber;

    /**
     * 接种剂次
     */
    private Integer doseNumber;

    /**
     * 门诊ID
     */
    private Long clinicId;

    /**
     * 门诊名称（冗余）
     */
    private String clinicName;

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
     * 预约类型 1-在线预约 2-现场预约
     */
    private Integer appointmentType;

    /**
     * 状态 1-待接种 2-已完成 3-已取消 4-已改期 5-已过期
     */
    private Integer status;

    /**
     * 收费状态 0-未收费 1-已收费（线下）
     */
    private Integer paymentStatus;

    /**
     * 收费金额（记录用，非实际收款）
     */
    private java.math.BigDecimal paymentAmount;

    /**
     * 收费时间（登记时间）
     */
    private LocalDateTime paymentTime;

    /**
     * 收费登记人员ID
     */
    private Long paymentStaffId;

    /**
     * 收费登记人员姓名
     */
    private String paymentStaffName;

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




