package com.vaccine.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vaccine.model.entity.MessageNotification;

import java.util.List;

/**
 * 消息通知服务接口
 */
public interface MessageNotificationService extends IService<MessageNotification> {

    /**
     * 创建接种提醒消息
     */
    void createVaccinationReminder(Long userId, Long appointmentId, String childName,
                                    String vaccineName, String clinicName,
                                    String appointmentDate, String timeSlot, String reminderType);

    /**
     * 创建逾期提醒消息
     */
    void createOverdueReminder(Long userId, Long appointmentId, String childName,
                                String vaccineName, String appointmentDate);

    /**
     * 创建预约成功消息
     */
    void createAppointmentSuccessMessage(Long userId, Long appointmentId, String childName,
                                          String vaccineName, String clinicName,
                                          String appointmentDate, String timeSlot);

    /**
     * 创建接种完成消息
     */
    void createVaccinationCompleteMessage(Long userId, Long appointmentId, String childName,
                                           String vaccineName);

    /**
     * 创建下一针接种提醒消息
     */
    void createNextDoseReminder(Long userId, Long recordId, String childName,
                                 String vaccineName, Integer currentDose, Integer totalDose,
                                 String nextDoseDate, String reminderType);

    /**
     * 创建系统通知消息
     */
    void createSystemMessage(Long userId, Integer userType, String title, String content);

    /**
     * 获取用户消息列表
     */
    List<MessageNotification> getUserMessages(Long userId, Integer userType);

    /**
     * 获取用户未读消息数量
     */
    Integer getUnreadCount(Long userId, Integer userType);

    /**
     * 标记消息为已读
     */
    void markAsRead(Long messageId, Long userId);

    /**
     * 标记用户所有消息为已读
     */
    void markAllAsRead(Long userId, Integer userType);

    /**
     * 管理员端分页查询消息
     */
    com.baomidou.mybatisplus.core.metadata.IPage<MessageNotification> getAdminPage(
            com.baomidou.mybatisplus.extension.plugins.pagination.Page<MessageNotification> page,
            String type,
            String receiverName,
            String startDate,
            String endDate);

    /**
     * 发送消息给单个用户
     */
    void sendToUser(com.vaccine.model.dto.MessageSendDTO dto);

    /**
     * 发送消息给所有用户
     */
    void sendToAllUsers(com.vaccine.model.dto.MessageSendDTO dto);

    /**
     * 发送消息给指定门诊的用户
     */
    void sendToClinicUsers(com.vaccine.model.dto.MessageSendDTO dto);

    /**
     * 获取消息统计
     */
    Object getMessageStats();
}
