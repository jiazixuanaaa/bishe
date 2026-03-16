package com.vaccine.model.vo;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 儿童档案VO
 */
@Data
public class ChildProfileVO {

    /**
     * 主键ID
     */
    private Long id;

    /**
     * 家长用户ID
     */
    private Long parentId;

    /**
     * 儿童姓名
     */
    private String childName;

    /**
     * 性别 0-女 1-男
     */
    private Integer gender;

    /**
     * 性别文本
     */
    private String genderText;

    /**
     * 出生日期
     */
    private LocalDate birthDate;

    /**
     * 年龄（月）
     */
    private Integer ageInMonths;

    /**
     * 身份证号
     */
    private String idCard;

    /**
     * 出生证明编号
     */
    private String birthCertificate;

    /**
     * 监护人姓名
     */
    private String guardianName;

    /**
     * 监护人电话
     */
    private String guardianPhone;

    /**
     * 监护人关系
     */
    private String guardianRelation;

    /**
     * 居住地址
     */
    private String address;

    /**
     * 血型
     */
    private String bloodType;

    /**
     * 过敏史
     */
    private String allergyHistory;

    /**
     * 既往病史
     */
    private String medicalHistory;

    /**
     * 状态 0-停用 1-正常
     */
    private Integer status;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;
}




