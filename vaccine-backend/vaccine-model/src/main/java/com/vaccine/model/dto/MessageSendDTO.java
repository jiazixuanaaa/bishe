package com.vaccine.model.dto;

import lombok.Data;

/**
 * 消息发送DTO
 */
@Data
public class MessageSendDTO {
    /**
     * 消息类型：system-系统公告, vaccination-接种提醒, appointment-预约提醒, overdue-逾期提醒
     */
    private String type;

    /**
     * 发送方式：all-全部用户, clinic-指定门诊, user-指定用户
     */
    private String sendType;

    /**
     * 门诊ID（sendType为clinic时必填）
     */
    private Long clinicId;

    /**
     * 接收人ID（sendType为user时必填）
     */
    private Long receiverId;

    /**
     * 消息标题
     */
    private String title;

    /**
     * 消息内容
     */
    private String content;
}
