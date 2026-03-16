package com.vaccine.common.result;

import lombok.Getter;

/**
 * 统一返回结果状态码枚举
 */
@Getter
public enum ResultCodeEnum {

    SUCCESS(200, "操作成功"),
    FAIL(400, "操作失败"),
    
    // 参数相关 400-499
    PARAM_ERROR(400, "参数错误"),
    PARAM_IS_BLANK(401, "参数为空"),
    PARAM_TYPE_ERROR(402, "参数类型错误"),
    PARAM_NOT_COMPLETE(403, "参数缺失"),

    // 用户相关 1000-1099
    USER_NOT_FOUND(1001, "用户不存在"),
    PHONE_ALREADY_EXISTS(1002, "手机号已注册"),
    PASSWORD_ERROR(1003, "密码错误"),
    PASSWORD_NOT_MATCH(1004, "两次密码不一致"),
    OLD_PASSWORD_ERROR(1005, "旧密码错误"),
    ACCOUNT_DISABLED(1006, "账号已被禁用"),
    USER_NOT_LOGIN(1007, "用户未登录"),
    TOKEN_INVALID(1008, "Token无效"),
    TOKEN_EXPIRED(1009, "Token已过期"),
    USER_ACCOUNT_EXIST(1010, "账号已存在"),
    USER_ACCOUNT_NOT_EXIST(1011, "账号不存在"),
    ACCOUNT_PENDING_REVIEW(1012, "账号正在审核中，请耐心等待"),

    // 儿童档案相关 1100-1199
    CHILD_NOT_FOUND(1101, "儿童档案不存在"),
    CHILD_NOT_BELONG_TO_PARENT(1102, "该儿童档案不属于当前用户"),

    // 疫苗相关 1200-1299
    VACCINE_NOT_FOUND(1201, "疫苗信息不存在"),
    VACCINE_CODE_EXISTS(1202, "疫苗编码已存在"),

    // 预约相关 1300-1399
    APPOINTMENT_NOT_FOUND(1301, "预约记录不存在"),
    APPOINTMENT_SLOT_FULL(1302, "号源已满"),
    APPOINTMENT_ALREADY_CANCELLED(1303, "预约已取消"),
    APPOINTMENT_ALREADY_COMPLETED(1304, "预约已完成"),
    APPOINTMENT_NOT_BELONG_TO_USER(1305, "该预约不属于当前用户"),
    APPOINTMENT_ALREADY_EXISTS(1306, "该疫苗已有待接种的预约，请勿重复预约"),
    VACCINE_ALREADY_VACCINATED(1307, "该疫苗该剂次已接种，无需再次预约"),
    APPOINTMENT_STATUS_ERROR(1308, "预约状态错误"),
    PAYMENT_ALREADY_RECORDED(1309, "该预约已登记收费"),
    PAYMENT_NOT_RECORDED(1310, "该预约尚未登记收费，请先完成收费登记"),

    // 门诊相关 1400-1499
    CLINIC_NOT_FOUND(1401, "门诊不存在"),

    // 接种记录相关 1500-1599
    VACCINATION_RECORD_NOT_FOUND(1501, "接种记录不存在"),

    // 系统相关 5000-5099
    SYSTEM_ERROR(5000, "系统错误"),
    FEATURE_NOT_IMPLEMENTED(5001, "功能未实现"),
    DATABASE_ERROR(5002, "数据库操作失败"),

    // 权限相关 4000-4099
    NO_PERMISSION(4001, "无操作权限"),
    UNAUTHORIZED(4002, "未授权");

    private final Integer code;
    private final String message;

    ResultCodeEnum(Integer code, String message) {
        this.code = code;
        this.message = message;
    }
}
