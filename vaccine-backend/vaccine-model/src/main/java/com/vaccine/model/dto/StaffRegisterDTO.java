package com.vaccine.model.dto;

import lombok.Data;

/**
 * 医护人员注册DTO
 */
@Data
public class StaffRegisterDTO {

    private String username;
    private String password;
    private String confirmPassword;
    private String staffName;
    private String phone;
    private String idCard;
    private Integer gender;
    private String department;
    private String title;
    private Long clinicId;
}
