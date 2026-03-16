package com.vaccine.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.vaccine.common.annotation.RequireRole;
import com.vaccine.common.result.Result;
import com.vaccine.model.dto.MessageSendDTO;
import com.vaccine.model.entity.MessageNotification;
import com.vaccine.service.MessageNotificationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 管理员端 - 消息管理Controller
 */
@RequireRole({"admin"})
@Slf4j
@Tag(name = "管理员端-消息管理")
@RestController
@RequestMapping("/admin/message")
public class AdminMessageController {

    @Autowired
    private MessageNotificationService messageNotificationService;

    @Operation(summary = "分页查询消息列表")
    @GetMapping("/page")
    public Result<IPage<MessageNotification>> getPage(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String receiverName,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        Page<MessageNotification> page = new Page<>(pageNum, pageSize);
        IPage<MessageNotification> result = messageNotificationService.getAdminPage(
                page, type, receiverName, startDate, endDate);
        return Result.ok(result);
    }

    @Operation(summary = "发送消息（单个用户）")
    @PostMapping("/send")
    public Result<Void> sendMessage(@RequestBody MessageSendDTO dto) {
        messageNotificationService.sendToUser(dto);
        return Result.ok();
    }

    @Operation(summary = "批量发送消息")
    @PostMapping("/send-batch")
    public Result<Void> sendBatchMessage(@RequestBody MessageSendDTO dto) {
        if ("all".equals(dto.getSendType())) {
            // 发送给所有用户
            messageNotificationService.sendToAllUsers(dto);
        } else if ("clinic".equals(dto.getSendType())) {
            // 发送给指定门诊的用户
            messageNotificationService.sendToClinicUsers(dto);
        }
        return Result.ok();
    }

    @Operation(summary = "删除消息")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        boolean success = messageNotificationService.removeById(id);
        return success ? Result.ok() : Result.fail("删除失败");
    }

    @Operation(summary = "获取消息统计")
    @GetMapping("/stats")
    public Result<Object> getStats() {
        Object stats = messageNotificationService.getMessageStats();
        return Result.ok(stats);
    }
}
