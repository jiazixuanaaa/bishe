package com.vaccine.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vaccine.mapper.ChildProfileMapper;
import com.vaccine.mapper.MessageNotificationMapper;
import com.vaccine.mapper.MessageReadStatusMapper;
import com.vaccine.mapper.ParentUserMapper;
import com.vaccine.model.dto.MessageSendDTO;
import com.vaccine.model.entity.MessageNotification;
import com.vaccine.model.entity.MessageReadStatus;
import com.vaccine.model.entity.ParentUser;
import com.vaccine.service.MessageNotificationService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 消息通知服务实现
 */
@Slf4j
@Service
public class MessageNotificationServiceImpl extends ServiceImpl<MessageNotificationMapper, MessageNotification>
        implements MessageNotificationService {

    @Autowired
    private ParentUserMapper parentUserMapper;

    @Autowired
    private ChildProfileMapper childProfileMapper;

    @Autowired
    private MessageReadStatusMapper messageReadStatusMapper;

    @Override
    public void createVaccinationReminder(Long userId, Long appointmentId, String childName,
                                          String vaccineName, String clinicName,
                                          String appointmentDate, String timeSlot, String reminderType) {
        MessageNotification message = new MessageNotification();
        message.setUserId(userId);
        message.setUserType(1); // 家长
        message.setMessageType(1); // 接种提醒
        message.setRelatedId(appointmentId);
        message.setRelatedType("vaccination");
        message.setSendChannel(1); // 站内消息
        message.setSendStatus(1); // 已发送
        message.setReadStatus(0); // 未读
        message.setSendTime(LocalDateTime.now());

        if ("one_day".equals(reminderType)) {
            message.setTitle("接种提醒 - 明日预约");
            message.setContent(String.format("温馨提醒：您的宝贝%s明天（%s %s）有预约接种%s，接种地点：%s。请提前做好准备，按时前往接种。",
                    childName, appointmentDate, timeSlot, vaccineName, clinicName));
        } else if ("three_hours".equals(reminderType)) {
            message.setTitle("接种提醒 - 即将接种");
            message.setContent(String.format("温馨提醒：您的宝贝%s今天（%s %s）的%s接种即将开始，接种地点：%s。请尽快前往，避免错过接种时间。",
                    childName, appointmentDate, timeSlot, vaccineName, clinicName));
        }

        this.save(message);
        log.info("创建接种提醒消息：userId={}, appointmentId={}, reminderType={}", userId, appointmentId, reminderType);
    }

    @Override
    public void createOverdueReminder(Long userId, Long appointmentId, String childName,
                                       String vaccineName, String appointmentDate) {
        MessageNotification message = new MessageNotification();
        message.setUserId(userId);
        message.setUserType(1); // 家长
        message.setMessageType(1); // 接种提醒
        message.setRelatedId(appointmentId);
        message.setRelatedType("overdue");
        message.setSendChannel(1);
        message.setSendStatus(1);
        message.setReadStatus(0);
        message.setSendTime(LocalDateTime.now());
        message.setTitle("预约逾期提醒");
        message.setContent(String.format("您的宝贝%s在%s预约的%s接种已逾期，请尽快重新预约接种，以免影响宝贝的免疫保护。",
                childName, appointmentDate, vaccineName));

        this.save(message);
        log.info("创建逾期提醒消息：userId={}, appointmentId={}", userId, appointmentId);
    }

    @Override
    public void createAppointmentSuccessMessage(Long userId, Long appointmentId, String childName,
                                                 String vaccineName, String clinicName,
                                                 String appointmentDate, String timeSlot) {
        MessageNotification message = new MessageNotification();
        message.setUserId(userId);
        message.setUserType(1);
        message.setMessageType(2); // 预约通知
        message.setRelatedId(appointmentId);
        message.setRelatedType("appointment");
        message.setSendChannel(1);
        message.setSendStatus(1);
        message.setReadStatus(0);
        message.setSendTime(LocalDateTime.now());
        message.setTitle("预约成功通知");
        message.setContent(String.format("您已成功为宝贝%s预约%s接种。预约时间：%s %s，接种地点：%s。请按时前往接种。",
                childName, vaccineName, appointmentDate, timeSlot, clinicName));

        this.save(message);
        log.info("创建预约成功消息：userId={}, appointmentId={}", userId, appointmentId);
    }

    @Override
    public void createVaccinationCompleteMessage(Long userId, Long appointmentId, String childName,
                                                  String vaccineName) {
        MessageNotification message = new MessageNotification();
        message.setUserId(userId);
        message.setUserType(1);
        message.setMessageType(2); // 预约通知
        message.setRelatedId(appointmentId);
        message.setRelatedType("appointment");
        message.setSendChannel(1);
        message.setSendStatus(1);
        message.setReadStatus(0);
        message.setSendTime(LocalDateTime.now());
        message.setTitle("接种完成通知");
        message.setContent(String.format("您的宝贝%s已完成%s接种。请注意观察宝贝接种后的反应，如有异常请及时就医。接种后30分钟内请留在接种点观察。",
                childName, vaccineName));

        this.save(message);
        log.info("创建接种完成消息：userId={}, appointmentId={}", userId, appointmentId);
    }

    @Override
    public void createNextDoseReminder(Long userId, Long recordId, String childName,
                                        String vaccineName, Integer currentDose, Integer totalDose,
                                        String nextDoseDate, String reminderType) {
        MessageNotification message = new MessageNotification();
        message.setUserId(userId);
        message.setUserType(1); // 家长
        message.setMessageType(1); // 接种提醒
        message.setRelatedId(recordId);
        message.setRelatedType("vaccination");
        message.setSendChannel(1);
        message.setSendStatus(1);
        message.setReadStatus(0);
        message.setSendTime(LocalDateTime.now());

        int nextDose = currentDose + 1;
        if ("seven_days".equals(reminderType)) {
            message.setTitle("下一针接种提醒 - 7天后");
            message.setContent(String.format("温馨提醒：您的宝贝%s的%s第%d针（共%d针）将于%s到期接种，请提前预约，以确保宝贝按时完成接种。",
                    childName, vaccineName, nextDose, totalDose, nextDoseDate));
        } else if ("three_days".equals(reminderType)) {
            message.setTitle("下一针接种提醒 - 3天后");
            message.setContent(String.format("温馨提醒：您的宝贝%s的%s第%d针（共%d针）将于%s到期接种，请尽快预约接种。",
                    childName, vaccineName, nextDose, totalDose, nextDoseDate));
        } else if ("one_day".equals(reminderType)) {
            message.setTitle("下一针接种提醒 - 明天");
            message.setContent(String.format("温馨提醒：您的宝贝%s的%s第%d针（共%d针）将于明天（%s）到期接种，请立即预约接种，避免错过最佳接种时间。",
                    childName, vaccineName, nextDose, totalDose, nextDoseDate));
        } else if ("today".equals(reminderType)) {
            message.setTitle("下一针接种提醒 - 今天");
            message.setContent(String.format("温馨提醒：您的宝贝%s的%s第%d针（共%d针）今天（%s）到期，请尽快前往接种点完成接种。",
                    childName, vaccineName, nextDose, totalDose, nextDoseDate));
        }

        this.save(message);
        log.info("创建下一针接种提醒消息：userId={}, recordId={}, reminderType={}", userId, recordId, reminderType);
    }

    @Override
    public void createSystemMessage(Long userId, Integer userType, String title, String content) {
        MessageNotification message = new MessageNotification();
        message.setUserId(userId);
        message.setUserType(userType);
        message.setMessageType(3); // 系统通知
        message.setRelatedType("system");
        message.setSendChannel(1);
        message.setSendStatus(1);
        message.setReadStatus(0);
        message.setSendTime(LocalDateTime.now());
        message.setTitle(title);
        message.setContent(content);

        this.save(message);
        log.info("创建系统消息：userId={}, title={}", userId, title);
    }

    @Override
    public List<MessageNotification> getUserMessages(Long userId, Integer userType) {
        // 1. 查询个人消息 (broadcast=0)
        LambdaQueryWrapper<MessageNotification> personalWrapper = new LambdaQueryWrapper<>();
        personalWrapper.eq(MessageNotification::getUserId, userId)
               .eq(MessageNotification::getUserType, userType)
               .eq(MessageNotification::getSendStatus, 1)
               .eq(MessageNotification::getBroadcast, 0)
               .orderByDesc(MessageNotification::getCreateTime);
        List<MessageNotification> personalMessages = this.list(personalWrapper);

        // 2. 查询广播消息 (broadcast=1)
        LambdaQueryWrapper<MessageNotification> broadcastWrapper = new LambdaQueryWrapper<>();
        broadcastWrapper.eq(MessageNotification::getBroadcast, 1)
               .eq(MessageNotification::getSendStatus, 1)
               .orderByDesc(MessageNotification::getCreateTime);
        List<MessageNotification> broadcastMessages = this.list(broadcastWrapper);

        // 3. 查询用户对广播消息的已读状态
        if (!broadcastMessages.isEmpty()) {
            List<Long> broadcastIds = broadcastMessages.stream()
                    .map(MessageNotification::getId).collect(Collectors.toList());
            LambdaQueryWrapper<MessageReadStatus> readWrapper = new LambdaQueryWrapper<>();
            readWrapper.eq(MessageReadStatus::getUserId, userId)
                    .in(MessageReadStatus::getMessageId, broadcastIds);
            Set<Long> readMessageIds = messageReadStatusMapper.selectList(readWrapper).stream()
                    .map(MessageReadStatus::getMessageId).collect(Collectors.toSet());

            for (MessageNotification msg : broadcastMessages) {
                if (readMessageIds.contains(msg.getId())) {
                    msg.setReadStatus(1);
                    msg.setBroadcastReadStatus(1);
                } else {
                    msg.setReadStatus(0);
                    msg.setBroadcastReadStatus(0);
                }
            }
        }

        // 4. 合并并按创建时间倒序排序
        List<MessageNotification> allMessages = new ArrayList<>(personalMessages);
        allMessages.addAll(broadcastMessages);
        allMessages.sort((a, b) -> b.getCreateTime().compareTo(a.getCreateTime()));
        return allMessages;
    }

    @Override
    public Integer getUnreadCount(Long userId, Integer userType) {
        // 个人未读 (broadcast=0)
        LambdaQueryWrapper<MessageNotification> personalWrapper = new LambdaQueryWrapper<>();
        personalWrapper.eq(MessageNotification::getUserId, userId)
               .eq(MessageNotification::getUserType, userType)
               .eq(MessageNotification::getSendStatus, 1)
               .eq(MessageNotification::getReadStatus, 0)
               .eq(MessageNotification::getBroadcast, 0);
        long personalUnread = this.count(personalWrapper);

        // 广播总数
        LambdaQueryWrapper<MessageNotification> broadcastWrapper = new LambdaQueryWrapper<>();
        broadcastWrapper.eq(MessageNotification::getBroadcast, 1)
               .eq(MessageNotification::getSendStatus, 1);
        long broadcastTotal = this.count(broadcastWrapper);

        // 用户已读广播数
        LambdaQueryWrapper<MessageReadStatus> readWrapper = new LambdaQueryWrapper<>();
        readWrapper.eq(MessageReadStatus::getUserId, userId);
        long broadcastRead = messageReadStatusMapper.selectCount(readWrapper);

        long broadcastUnread = Math.max(0, broadcastTotal - broadcastRead);
        return Math.toIntExact(personalUnread + broadcastUnread);
    }

    @Override
    public void markAsRead(Long messageId, Long userId) {
        MessageNotification message = this.getById(messageId);
        if (message == null) {
            return;
        }
        if (message.getBroadcast() != null && message.getBroadcast() == 1) {
            // 广播消息：插入 message_read_status
            LambdaQueryWrapper<MessageReadStatus> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(MessageReadStatus::getMessageId, messageId)
                    .eq(MessageReadStatus::getUserId, userId);
            if (messageReadStatusMapper.selectCount(wrapper) == 0) {
                MessageReadStatus readStatus = new MessageReadStatus();
                readStatus.setMessageId(messageId);
                readStatus.setUserId(userId);
                readStatus.setReadTime(LocalDateTime.now());
                messageReadStatusMapper.insert(readStatus);
            }
        } else {
            // 个人消息：更新原行
            if (message.getReadStatus() == 0) {
                message.setReadStatus(1);
                message.setReadTime(LocalDateTime.now());
                this.updateById(message);
            }
        }
    }

    @Override
    public void markAllAsRead(Long userId, Integer userType) {
        // 1. 个人消息标记已读 (broadcast=0)
        LambdaQueryWrapper<MessageNotification> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MessageNotification::getUserId, userId)
               .eq(MessageNotification::getUserType, userType)
               .eq(MessageNotification::getReadStatus, 0)
               .eq(MessageNotification::getBroadcast, 0);

        List<MessageNotification> unreadMessages = this.list(wrapper);
        for (MessageNotification message : unreadMessages) {
            message.setReadStatus(1);
            message.setReadTime(LocalDateTime.now());
            this.updateById(message);
        }

        // 2. 广播消息：批量插入 read_status
        LambdaQueryWrapper<MessageNotification> broadcastWrapper = new LambdaQueryWrapper<>();
        broadcastWrapper.eq(MessageNotification::getBroadcast, 1)
               .eq(MessageNotification::getSendStatus, 1);
        List<MessageNotification> broadcastMessages = this.list(broadcastWrapper);

        if (!broadcastMessages.isEmpty()) {
            // 查询用户已读的广播消息ID
            LambdaQueryWrapper<MessageReadStatus> readWrapper = new LambdaQueryWrapper<>();
            readWrapper.eq(MessageReadStatus::getUserId, userId);
            Set<Long> alreadyReadIds = messageReadStatusMapper.selectList(readWrapper).stream()
                    .map(MessageReadStatus::getMessageId).collect(Collectors.toSet());

            for (MessageNotification msg : broadcastMessages) {
                if (!alreadyReadIds.contains(msg.getId())) {
                    MessageReadStatus readStatus = new MessageReadStatus();
                    readStatus.setMessageId(msg.getId());
                    readStatus.setUserId(userId);
                    readStatus.setReadTime(LocalDateTime.now());
                    messageReadStatusMapper.insert(readStatus);
                }
            }
        }
    }

    @Override
    public IPage<MessageNotification> getAdminPage(Page<MessageNotification> page, String type, String receiverName, String startDate, String endDate) {
        LambdaQueryWrapper<MessageNotification> wrapper = new LambdaQueryWrapper<>();

        if (type != null && !type.isEmpty()) {
            wrapper.eq(MessageNotification::getRelatedType, type);
        }
        if (startDate != null && !startDate.isEmpty()) {
            wrapper.ge(MessageNotification::getSendTime, startDate + " 00:00:00");
        }
        if (endDate != null && !endDate.isEmpty()) {
            wrapper.le(MessageNotification::getSendTime, endDate + " 23:59:59");
        }

        wrapper.orderByDesc(MessageNotification::getSendTime);

        IPage<MessageNotification> result = this.page(page, wrapper);

        // 填充接收人姓名
        result.getRecords().forEach(msg -> {
            if (msg.getBroadcast() != null && msg.getBroadcast() == 1) {
                msg.setReceiverName("全部用户");
            } else if (msg.getUserType() == 1) {
                ParentUser user = parentUserMapper.selectById(msg.getUserId());
                if (user != null) {
                    msg.setReceiverName(user.getPhone());
                }
            }
        });

        return result;
    }

    @Override
    public void sendToUser(MessageSendDTO dto) {
        MessageNotification message = new MessageNotification();
        message.setRelatedType(dto.getType());
        message.setTitle(dto.getTitle());
        message.setContent(dto.getContent());
        message.setUserId(dto.getReceiverId());
        message.setUserType(1); // 1-家长用户
        message.setReadStatus(0);
        message.setSendStatus(1);
        message.setSendChannel(1);
        message.setSendTime(LocalDateTime.now());
        this.save(message);
    }

    @Override
    public void sendToAllUsers(MessageSendDTO dto) {
        // 广播消息：只插入1行，broadcast=1，userId=null
        MessageNotification message = new MessageNotification();
        message.setRelatedType(dto.getType());
        message.setMessageType(resolveMessageType(dto.getType()));
        message.setTitle(dto.getTitle());
        message.setContent(dto.getContent());
        message.setUserId(null);
        message.setUserType(1);
        message.setBroadcast(1);
        message.setReadStatus(0);
        message.setSendStatus(1);
        message.setSendChannel(1);
        message.setSendTime(LocalDateTime.now());
        this.save(message);
    }

    @Override
    public void sendToClinicUsers(MessageSendDTO dto) {
        // 广播消息：只插入1行，broadcast=1，userId=null
        MessageNotification message = new MessageNotification();
        message.setRelatedType(dto.getType());
        message.setMessageType(resolveMessageType(dto.getType()));
        message.setTitle(dto.getTitle());
        message.setContent(dto.getContent());
        message.setUserId(null);
        message.setUserType(1);
        message.setBroadcast(1);
        message.setReadStatus(0);
        message.setSendStatus(1);
        message.setSendChannel(1);
        message.setSendTime(LocalDateTime.now());
        this.save(message);
    }

    @Override
    public Object getMessageStats() {
        Map<String, Object> stats = new HashMap<>();

        // 总消息数
        long total = this.count();
        stats.put("total", total);

        // 已读 / 未读
        LambdaQueryWrapper<MessageNotification> readWrapper = new LambdaQueryWrapper<>();
        readWrapper.eq(MessageNotification::getReadStatus, 1);
        long readCount = this.count(readWrapper);
        stats.put("readCount", readCount);
        stats.put("unreadCount", total - readCount);

        // 按类型统计
        Map<String, Long> typeCounts = new HashMap<>();
        String[] types = {"system", "vaccination", "appointment", "overdue"};
        for (String type : types) {
            long count = this.count(new LambdaQueryWrapper<MessageNotification>()
                    .eq(MessageNotification::getRelatedType, type));
            typeCounts.put(type, count);
        }
        stats.put("typeCounts", typeCounts);

        // 今日发送数
        long todayCount = this.count(new LambdaQueryWrapper<MessageNotification>()
                .apply("DATE(send_time) = CURDATE()"));
        stats.put("todayCount", todayCount);

        // 今日各类型发送数
        Map<String, Long> todayTypeCounts = new HashMap<>();
        for (String type : types) {
            long count = this.count(new LambdaQueryWrapper<MessageNotification>()
                    .eq(MessageNotification::getRelatedType, type)
                    .apply("DATE(send_time) = CURDATE()"));
            todayTypeCounts.put(type, count);
        }
        stats.put("todayTypeCounts", todayTypeCounts);

        return stats;
    }

    /**
     * 根据relatedType推断messageType
     * 1-接种提醒 2-预约成功 3-预约取消 4-系统通知
     */
    private Integer resolveMessageType(String relatedType) {
        if (relatedType == null) return 4;
        switch (relatedType) {
            case "vaccination": return 1;
            case "appointment": return 2;
            case "cancel": return 3;
            default: return 4;
        }
    }
}
