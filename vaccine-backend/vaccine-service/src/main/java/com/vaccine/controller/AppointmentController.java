package com.vaccine.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.vaccine.common.result.Result;
import com.vaccine.common.utils.JwtUtil;
import com.vaccine.model.dto.AppointmentDTO;
import com.vaccine.model.dto.PaymentRecordDTO;
import com.vaccine.model.query.AppointmentQuery;
import com.vaccine.model.vo.AppointmentVO;
import com.vaccine.service.AppointmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 预约管理Controller
 */
@Tag(name = "预约管理")
@RestController
@RequestMapping("/api/appointment")
public class AppointmentController {

    @Autowired
    private AppointmentService appointmentService;

    @Operation(summary = "创建预约")
    @PostMapping("/create")
    public Result<String> createAppointment(@RequestHeader("Authorization") String token,
                                             @RequestBody AppointmentDTO dto) {
        // 从token获取parentId
        String tokenStr = token.startsWith("Bearer ") ? token.substring(7) : token;
        Long parentId = JwtUtil.getUserId(tokenStr);

        String appointmentNo = appointmentService.createAppointment(parentId, dto);
        return Result.ok(appointmentNo);
    }

    @Operation(summary = "取消预约")
    @PutMapping("/cancel/{id}")
    public Result<Void> cancelAppointment(@RequestHeader("Authorization") String token,
                                          @PathVariable Long id,
                                          @RequestParam String reason) {
        // 从token获取parentId
        String tokenStr = token.startsWith("Bearer ") ? token.substring(7) : token;
        Long parentId = JwtUtil.getUserId(tokenStr);

        appointmentService.cancelAppointment(id, parentId, reason);
        return Result.ok();
    }

    @Operation(summary = "获取预约详情")
    @GetMapping("/{id}")
    public Result<AppointmentVO> getAppointmentDetail(@PathVariable Long id) {
        AppointmentVO vo = appointmentService.getAppointmentDetail(id);
        return Result.ok(vo);
    }

    @Operation(summary = "查询家长的预约记录")
    @GetMapping("/parent/{parentId}")
    public Result<List<AppointmentVO>> getParentAppointments(@PathVariable Long parentId,
                                                              @RequestParam(required = false) Integer status) {
        List<AppointmentVO> list = appointmentService.getParentAppointments(parentId, status);
        return Result.ok(list);
    }

    @Operation(summary = "分页查询预约记录")
    @PostMapping("/page")
    public Result<Page<AppointmentVO>> pageQuery(@RequestBody AppointmentQuery query) {
        Page<AppointmentVO> page = appointmentService.pageQuery(query);
        return Result.ok(page);
    }

    @Operation(summary = "医护端查询当日预约列表")
    @GetMapping("/today/{clinicId}")
    public Result<List<AppointmentVO>> getTodayAppointments(@PathVariable Long clinicId) {
        List<AppointmentVO> list = appointmentService.getTodayAppointments(clinicId);
        return Result.ok(list);
    }

    @Operation(summary = "完成接种")
    @PutMapping("/complete/{id}")
    public Result<Void> completeAppointment(@PathVariable Long id) {
        appointmentService.completeAppointment(id);
        return Result.ok();
    }

    @Operation(summary = "收费登记（线下收费后在系统中记录）")
    @PostMapping("/record-payment")
    public Result<Void> recordPayment(@RequestHeader("Authorization") String token,
                                      @RequestBody PaymentRecordDTO dto) {
        // 从token获取医护人员ID
        String tokenStr = token.startsWith("Bearer ") ? token.substring(7) : token;
        Long staffId = JwtUtil.getUserId(tokenStr);

        appointmentService.recordPayment(staffId, dto);
        return Result.ok();
    }

    @Operation(summary = "删除预约记录")
    @DeleteMapping("/{id}")
    public Result<Void> deleteAppointment(@PathVariable Long id) {
        appointmentService.removeById(id);
        return Result.ok();
    }
}



