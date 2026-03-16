package com.vaccine.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.vaccine.common.result.Result;
import com.vaccine.common.utils.JwtUtil;
import com.vaccine.model.dto.VaccinationRecordDTO;
import com.vaccine.model.query.VaccinationRecordQuery;
import com.vaccine.model.vo.NextDoseReminderVO;
import com.vaccine.model.vo.VaccinationRecordVO;
import com.vaccine.service.MessageNotificationService;
import com.vaccine.service.VaccinationRecordService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 接种记录Controller
 */
@Slf4j
@Tag(name = "接种记录管理")
@RestController
@RequestMapping("/api/record")
public class VaccinationRecordController {

    @Autowired
    private VaccinationRecordService vaccinationRecordService;

    @Autowired
    private MessageNotificationService messageNotificationService;

    @Operation(summary = "登记接种记录")
    @PostMapping("/add")
    public Result<Long> addRecord(@RequestHeader("Authorization") String token,
                                   @RequestBody VaccinationRecordDTO dto) {
        // 从token获取医护人员ID
        String tokenStr = token.startsWith("Bearer ") ? token.substring(7) : token;
        Long staffId = JwtUtil.getUserId(tokenStr);

        Long recordId = vaccinationRecordService.addRecord(staffId, dto);
        return Result.ok(recordId);
    }

    @Operation(summary = "获取儿童的接种记录")
    @GetMapping("/child/{childId}")
    public Result<List<VaccinationRecordVO>> getChildRecords(@PathVariable Long childId) {
        List<VaccinationRecordVO> list = vaccinationRecordService.getChildRecords(childId);
        return Result.ok(list);
    }

    @Operation(summary = "获取儿童的接种记录（按方案分组）")
    @GetMapping("/child/{childId}/grouped")
    public Result<Map<String, Object>> getChildRecordsGrouped(@PathVariable Long childId) {
        Map<String, Object> result = vaccinationRecordService.getChildRecordsGrouped(childId);
        return Result.ok(result);
    }

    @Operation(summary = "获取家长所有儿童的接种记录")
    @GetMapping("/parent/{parentId}")
    public Result<List<VaccinationRecordVO>> getParentChildrenRecords(@PathVariable Long parentId) {
        List<VaccinationRecordVO> list = vaccinationRecordService.getParentChildrenRecords(parentId);
        return Result.ok(list);
    }

    @Operation(summary = "获取接种记录详情")
    @GetMapping("/{id}")
    public Result<VaccinationRecordVO> getRecordDetail(@PathVariable Long id) {
        VaccinationRecordVO vo = vaccinationRecordService.getRecordDetail(id);
        return Result.ok(vo);
    }

    @Operation(summary = "分页查询接种记录")
    @PostMapping("/page")
    public Result<Page<VaccinationRecordVO>> pageQuery(@RequestBody VaccinationRecordQuery query) {
        Page<VaccinationRecordVO> page = vaccinationRecordService.pageQuery(query);
        return Result.ok(page);
    }

    @Operation(summary = "获取下一针接种提醒列表")
    @GetMapping("/next-dose-reminders")
    public Result<List<NextDoseReminderVO>> getNextDoseReminders(
            @RequestParam(required = false) Long clinicId,
            @RequestParam(required = false, defaultValue = "all") String status) {
        List<NextDoseReminderVO> list = vaccinationRecordService.getNextDoseReminders(clinicId, status);
        return Result.ok(list);
    }

    @Operation(summary = "修复旧数据的下一针日期")
    @PostMapping("/fix-next-dose-dates")
    public Result<Integer> fixNextDoseDates() {
        int count = vaccinationRecordService.fixNextDoseDates();
        return Result.ok(count);
    }

    @Operation(summary = "医护人员发送接种提醒")
    @PostMapping("/send-reminder")
    public Result<Void> sendReminder(@RequestBody Map<String, Object> params) {
        Long parentId = Long.valueOf(params.get("parentId").toString());
        String childName = (String) params.get("childName");
        String vaccineName = (String) params.get("vaccineName");
        String nextDoseDate = (String) params.get("nextDoseDate");
        String reminderType = (String) params.get("reminderType"); // timely(及时接种) 或 overdue(逾期重新预约)
        Integer nextDose = params.get("nextDose") != null ? Integer.valueOf(params.get("nextDose").toString()) : 1;
        Integer totalDose = params.get("totalDose") != null ? Integer.valueOf(params.get("totalDose").toString()) : 1;

        String title;
        String content;

        if ("overdue".equals(reminderType)) {
            // 逾期提醒
            title = "接种逾期提醒";
            content = String.format("尊敬的家长，您的宝贝%s的%s第%d针（共%d针）已逾期（应接种日期：%s），请尽快重新预约接种，以免影响宝贝的免疫保护。",
                    childName, vaccineName, nextDose, totalDose, nextDoseDate);
        } else {
            // 及时接种提醒
            title = "接种提醒";
            content = String.format("尊敬的家长，您的宝贝%s的%s第%d针（共%d针）即将到期（应接种日期：%s），请及时预约接种。",
                    childName, vaccineName, nextDose, totalDose, nextDoseDate);
        }

        messageNotificationService.createSystemMessage(parentId, 1, title, content);
        return Result.ok();
    }

    @Operation(summary = "删除/忽略接种提醒")
    @PostMapping("/dismiss-reminder")
    public Result<Void> dismissReminder(@RequestBody Map<String, Object> params) {
        log.info("=== Controller收到删除提醒请求 ===");
        log.info("接收到的原始参数: {}", params);

        String reminderType = (String) params.get("reminderType");
        Long recordId = params.get("recordId") != null ? Long.valueOf(params.get("recordId").toString()) : null;
        Long appointmentId = params.get("appointmentId") != null ? Long.valueOf(params.get("appointmentId").toString()) : null;

        log.info("解析后参数: reminderType={}, recordId={}, appointmentId={}", reminderType, recordId, appointmentId);

        vaccinationRecordService.dismissReminder(reminderType, recordId, appointmentId);
        log.info("=== Controller调用Service完成 ===");
        return Result.ok();
    }

    @Operation(summary = "删除接种记录")
    @DeleteMapping("/{id}")
    public Result<Void> deleteRecord(@PathVariable Long id) {
        vaccinationRecordService.removeById(id);
        return Result.ok();
    }
}



