package com.vaccine.common.constant;

/**
 * 通用常量
 */
public class CommonConstant {

    /**
     * 用户类型
     */
    public static final String USER_TYPE_ADMIN = "admin";
    public static final String USER_TYPE_MEDICAL = "medical";
    public static final String USER_TYPE_PARENT = "parent";

    /**
     * 状态
     */
    public static final Integer STATUS_DISABLED = 0;
    public static final Integer STATUS_ENABLED = 1;

    /**
     * 逻辑删除
     */
    public static final Integer DELETED_FALSE = 0;
    public static final Integer DELETED_TRUE = 1;

    /**
     * 性别
     */
    public static final Integer GENDER_FEMALE = 0;
    public static final Integer GENDER_MALE = 1;

    /**
     * 疫苗类型
     */
    public static final Integer VACCINE_TYPE_ONE = 1;  // 一类疫苗
    public static final Integer VACCINE_TYPE_TWO = 2;  // 二类疫苗

    /**
     * 预约状态
     */
    public static final Integer APPOINTMENT_STATUS_PENDING = 1;     // 待接种
    public static final Integer APPOINTMENT_STATUS_COMPLETED = 2;   // 已完成
    public static final Integer APPOINTMENT_STATUS_CANCELLED = 3;   // 已取消
    public static final Integer APPOINTMENT_STATUS_RESCHEDULED = 4; // 已改期
    public static final Integer APPOINTMENT_STATUS_EXPIRED = 5;     // 已过期

    /**
     * Token相关
     */
    public static final String TOKEN_HEADER = "Authorization";
    public static final String TOKEN_PREFIX = "Bearer ";
}

