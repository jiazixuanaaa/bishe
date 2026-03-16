package com.vaccine.controller;

import com.vaccine.common.result.Result;
import com.vaccine.common.utils.JwtUtil;
import com.vaccine.model.entity.MessageNotification;
import com.vaccine.service.MessageNotificationService;
import com.vaccine.task.AppointmentReminderTask;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 消息通知Controller
 */
@Slf4j
@Tag(name = "消息通知")
@RestController
@RequestMapping("/api/message")
public class MessageNotificationController {

    @Autowired
    private MessageNotificationService messageNotificationService;

    @Autowired
    private AppointmentReminderTask appointmentReminderTask;

    @Operation(summary = "获取用户消息列表")
    @GetMapping("/list")
    public Result<List<MessageNotification>> getUserMessages(
            @RequestHeader("Authorization") String token) {
        String tokenStr = token.startsWith("Bearer ") ? token.substring(7) : token;
        Long userId = JwtUtil.getUserId(tokenStr);
        String userType = JwtUtil.getUserType(tokenStr);

        Integer type = "parent".equals(userType) ? 1 : ("medical".equals(userType) ? 2 : 3);
        List<MessageNotification> messages = messageNotificationService.getUserMessages(userId, type);
        return Result.ok(messages);
    }

    @Operation(summary = "获取未读消息数量")
    @GetMapping("/unread-count")
    public Result<Map<String, Integer>> getUnreadCount(
            @RequestHeader("Authorization") String token) {
        String tokenStr = token.startsWith("Bearer ") ? token.substring(7) : token;
        Long userId = JwtUtil.getUserId(tokenStr);
        String userType = JwtUtil.getUserType(tokenStr);

        Integer type = "parent".equals(userType) ? 1 : ("medical".equals(userType) ? 2 : 3);
        Integer count = messageNotificationService.getUnreadCount(userId, type);

        Map<String, Integer> result = new HashMap<>();
        result.put("count", count);
        return Result.ok(result);
    }

    @Operation(summary = "标记消息为已读")
    @PostMapping("/read/{id}")
    public Result<Void> markAsRead(@PathVariable Long id,
                                   @RequestHeader("Authorization") String token) {
        String tokenStr = token.startsWith("Bearer ") ? token.substring(7) : token;
        Long userId = JwtUtil.getUserId(tokenStr);
        messageNotificationService.markAsRead(id, userId);
        return Result.ok();
    }

    @Operation(summary = "标记所有消息为已读")
    @PostMapping("/read-all")
    public Result<Void> markAllAsRead(@RequestHeader("Authorization") String token) {
        String tokenStr = token.startsWith("Bearer ") ? token.substring(7) : token;
        Long userId = JwtUtil.getUserId(tokenStr);
        String userType = JwtUtil.getUserType(tokenStr);

        Integer type = "parent".equals(userType) ? 1 : ("medical".equals(userType) ? 2 : 3);
        messageNotificationService.markAllAsRead(userId, type);
        return Result.ok();
    }

    /**
     * 手动触发提醒任务（测试用）
     */
    @Operation(summary = "手动触发提醒检查（测试用）")
    @PostMapping("/trigger-reminder")
    public Result<String> triggerReminder() {
        log.info("手动触发提醒任务");
        try {
            // 触发前一天提醒
            appointmentReminderTask.sendOneDayReminder();
            // 触发3小时前提醒
            appointmentReminderTask.sendThreeHoursReminder();
            // 触发下一针提醒
            appointmentReminderTask.sendNextDoseReminder();
            return Result.ok("提醒任务已执行，请查看消息列表");
        } catch (Exception e) {
            log.error("执行提醒任务失败", e);
            return Result.fail("执行失败：" + e.getMessage());
        }
    }
}
