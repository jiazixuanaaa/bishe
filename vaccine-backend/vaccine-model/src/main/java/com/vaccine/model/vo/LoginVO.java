package com.vaccine.model.vo;

import lombok.Data;

import java.io.Serializable;

/**
 * 登录响应VO
 */
@Data
public class LoginVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * Token
     */
    private String token;

    /**
     * 用户信息
     */
    private UserInfoVO userInfo;

    @Data
    public static class UserInfoVO {
        /**
         * 用户ID
         */
        private Long id;

        /**
         * 用户名
         */
        private String username;

        /**
         * 姓名
         */
        private String name;

        /**
         * 用户类型（admin/medical/parent）
         */
        private String role;

        /**
         * 管理员姓名
         */
        private String adminName;

        /**
         * 医护姓名
         */
        private String staffName;

        /**
         * 所属门诊ID（医护人员）
         */
        private Long clinicId;
    }
}
