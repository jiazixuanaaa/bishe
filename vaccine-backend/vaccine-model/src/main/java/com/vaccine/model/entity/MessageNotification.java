package com.vaccine.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 消息通知表
 */
@Data
@TableName("message_notification")
public class MessageNotification implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 接收用户ID
     */
    private Long userId;

    /**
     * 用户类型 1-家长 2-医护 3-管理员
     */
    private Integer userType;

    /**
     * 消息类型 1-接种提醒 2-预约成功 3-预约取消 4-系统通知
     */
    private Integer messageType;

    /**
     * 消息标题
     */
    private String title;

    /**
     * 消息内容
     */
    private String content;

    /**
     * 关联业务ID
     */
    private Long relatedId;

    /**
     * 关联业务类型
     */
    private String relatedType;

    /**
     * 发送渠道 1-站内消息 2-短信 3-微信模板消息
     */
    private Integer sendChannel;

    /**
     * 发送状态 0-未发送 1-已发送 2-发送失败
     */
    private Integer sendStatus;

    /**
     * 阅读状态 0-未读 1-已读
     */
    private Integer readStatus;

    /**
     * 阅读时间
     */
    private LocalDateTime readTime;

    /**
     * 发送时间
     */
    private LocalDateTime sendTime;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /**
     * 逻辑删除 0-未删除 1-已删除
     */
    @TableLogic
    private Integer deleted;

    /**
     * 是否广播 0-否 1-是
     */
    private Integer broadcast;

    /**
     * 接收人姓名（非数据库字段，用于管理端显示）
     */
    @TableField(exist = false)
    private String receiverName;

    /**
     * 广播消息已读状态（非数据库字段，查询用）
     */
    @TableField(exist = false)
    private Integer broadcastReadStatus;
}




