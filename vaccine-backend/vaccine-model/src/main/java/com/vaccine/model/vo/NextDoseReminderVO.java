package com.vaccine.model.vo;

import lombok.Data;

import java.time.LocalDate;

/**
 * 接种提醒VO（包含预约逾期和下一针逾期）
 */
@Data
public class NextDoseReminderVO {

    /**
     * 提醒类型：appointment-预约逾期, next_dose-下一针逾期
     */
    private String reminderType;

    /**
     * 提醒类型文本
     */
    private String reminderTypeText;

    /**
     * 接种记录ID（下一针逾期时有值）
     */
    private Long recordId;

    /**
     * 预约记录ID（预约逾期时有值）
     */
    private Long appointmentId;

    /**
     * 儿童ID
     */
    private Long childId;

    /**
     * 儿童姓名
     */
    private String childName;

    /**
     * 儿童性别文本
     */
    private String genderText;

    /**
     * 儿童月龄
     */
    private Integer ageInMonths;

    /**
     * 家长ID
     */
    private Long parentId;

    /**
     * 家长姓名
     */
    private String parentName;

    /**
     * 家长电话
     */
    private String parentPhone;

    /**
     * 疫苗ID
     */
    private Long vaccineId;

    /**
     * 疫苗名称
     */
    private String vaccineName;

    /**
     * 当前剂次（下一针逾期时为已接种的剂次）
     */
    private Integer currentDose;

    /**
     * 总剂次
     */
    private Integer totalDose;

    /**
     * 下一针剂次/应接种剂次
     */
    private Integer nextDose;

    /**
     * 上次接种日期（下一针逾期时有值）
     */
    private LocalDate lastVaccinationDate;

    /**
     * 预约日期（预约逾期时有值）
     */
    private LocalDate appointmentDate;

    /**
     * 预约时段（预约逾期时有值）
     */
    private String timeSlot;

    /**
     * 下一针日期/应接种日期
     */
    private LocalDate nextDoseDate;

    /**
     * 距离应接种日期的天数（正数表示还有几天，负数表示已逾期几天）
     */
    private Integer daysUntilNextDose;

    /**
     * 状态：upcoming-即将到期, today-今天, overdue-已逾期
     */
    private String status;

    /**
     * 状态文本
     */
    private String statusText;

    /**
     * 门诊名称
     */
    private String clinicName;
}
