package com.vaccine.model.dto;

import lombok.Data;

import java.time.LocalDate;

/**
 * 儿童档案DTO
 */
@Data
public class ChildProfileDTO {

    /**
     * 儿童姓名
     */
    private String childName;

    /**
     * 性别 0-女 1-男
     */
    private Integer gender;

    /**
     * 出生日期
     */
    private LocalDate birthDate;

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
}




