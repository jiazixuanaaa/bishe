package com.vaccine.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 号源信息表
 */
@Data
@TableName("appointment_slot")
public class AppointmentSlot implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 门诊ID
     */
    private Long clinicId;

    /**
     * 预约日期
     */
    private LocalDate appointmentDate;

    /**
     * 时段（如：09:00-09:30）
     */
    private String timeSlot;

    /**
     * 时段类型 1-上午 2-下午
     */
    private Integer slotType;

    /**
     * 总号源数
     */
    private Integer totalCount;

    /**
     * 已预约数
     */
    private Integer bookedCount;

    /**
     * 剩余号源
     */
    private Integer availableCount;

    /**
     * 状态 0-停用 1-可预约 2-已满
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




