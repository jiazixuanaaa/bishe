package com.vaccine.controller;

import com.vaccine.common.exception.BusinessException;
import com.vaccine.common.result.Result;
import com.vaccine.common.result.ResultCodeEnum;
import com.vaccine.common.utils.JwtUtil;
import com.vaccine.mapper.MedicalStaffMapper;
import com.vaccine.model.entity.MedicalStaff;
import com.vaccine.model.vo.AppointmentVO;
import com.vaccine.model.vo.DashboardVO;
import com.vaccine.model.vo.StatisticsChartVO;
import com.vaccine.service.StatisticsService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 统计Controller
 */
@Slf4j
@RestController
@RequestMapping("/api/statistics")
public class StatisticsController {

    @Autowired
    private StatisticsService statisticsService;

    @Autowired
    private MedicalStaffMapper medicalStaffMapper;

    /**
     * 从Token中获取医护人员的门诊ID
     */
    private Long getClinicIdFromToken(String token) {
        String tokenStr = token.startsWith("Bearer ") ? token.substring(7) : token;
        Long staffId = JwtUtil.getUserId(tokenStr);
        log.info("从Token解析staffId: {}", staffId);

        if (staffId != null) {
            MedicalStaff staff = medicalStaffMapper.selectById(staffId);
            if (staff != null && staff.getClinicId() != null) {
                log.info("医护人员: {}, 门诊ID: {}", staff.getStaffName(), staff.getClinicId());
                return staff.getClinicId();
            }
        }
        log.warn("无法获取门诊ID");
        throw new BusinessException(ResultCodeEnum.NO_PERMISSION.getCode(), "无法获取门诊信息，请重新登录");
    }

    /**
     * 管理员统计
     */
    @GetMapping("/admin")
    public Result<DashboardVO.AdminStatsVO> getAdminStats() {
        DashboardVO.AdminStatsVO stats = statisticsService.getAdminStats();
        return Result.ok(stats);
    }

    /**
     * 医护端统计
     */
    @GetMapping("/medical")
    public Result<DashboardVO.MedicalStatsVO> getMedicalStats(@RequestHeader("Authorization") String token) {
        Long clinicId = getClinicIdFromToken(token);
        DashboardVO.MedicalStatsVO stats = statisticsService.getMedicalStats(clinicId);
        return Result.ok(stats);
    }

    /**
     * 管理员仪表盘（统计+最近记录+待处理）
     */
    @GetMapping("/admin/dashboard")
    public Result<Map<String, Object>> getAdminDashboard() {
        Map<String, Object> data = new HashMap<>();
        data.put("stats", statisticsService.getAdminStats());
        data.put("recentRecords", statisticsService.getRecentRecords());
        data.put("pendingAppointments", statisticsService.getPendingAppointments());
        data.put("todoStats", statisticsService.getAdminTodoStats());
        return Result.ok(data);
    }

    /**
     * 医护端仪表盘（统计+今日预约列表）
     */
    @GetMapping("/medical/dashboard")
    public Result<Map<String, Object>> getMedicalDashboard(@RequestHeader("Authorization") String token) {
        Long clinicId = getClinicIdFromToken(token);
        log.info("医护端仪表盘查询，门诊ID: {}", clinicId);

        Map<String, Object> data = new HashMap<>();
        data.put("stats", statisticsService.getMedicalStats(clinicId));
        data.put("appointmentList", statisticsService.getTodayAppointments(clinicId));
        return Result.ok(data);
    }

    /**
     * 最近接种记录
     */
    @GetMapping("/recent-records")
    public Result<List<DashboardVO.RecentRecordVO>> getRecentRecords() {
        List<DashboardVO.RecentRecordVO> records = statisticsService.getRecentRecords();
        return Result.ok(records);
    }

    /**
     * 待接种预约
     */
    @GetMapping("/pending-appointments")
    public Result<List<DashboardVO.PendingAppointmentVO>> getPendingAppointments() {
        List<DashboardVO.PendingAppointmentVO> appointments = statisticsService.getPendingAppointments();
        return Result.ok(appointments);
    }

    /**
     * 图表数据
     */
    @GetMapping("/chart-data")
    public Result<StatisticsChartVO> getChartData() {
        StatisticsChartVO chartData = statisticsService.getChartData();
        return Result.ok(chartData);
    }

    /**
     * 导出Excel
     */
    @GetMapping("/export")
    public void exportExcel(HttpServletResponse response) throws Exception {
        statisticsService.exportExcel(response);
    }

    /**
     * 今日预约列表
     */
    @GetMapping("/today-appointments")
    public Result<List<AppointmentVO>> getTodayAppointments(@RequestHeader("Authorization") String token) {
        Long clinicId = getClinicIdFromToken(token);
        log.info("今日预约列表查询，门诊ID: {}", clinicId);

        List<AppointmentVO> appointments = statisticsService.getTodayAppointments(clinicId);
        return Result.ok(appointments);
    }
}
