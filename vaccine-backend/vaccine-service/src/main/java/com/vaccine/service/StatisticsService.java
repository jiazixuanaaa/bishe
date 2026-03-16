package com.vaccine.service;

import com.vaccine.model.vo.DashboardVO;
import com.vaccine.model.vo.StatisticsChartVO;

import javax.servlet.http.HttpServletResponse;
import java.util.List;

/**
 * 统计服务
 */
public interface StatisticsService {

    /**
     * 获取管理员统计数据
     */
    DashboardVO.AdminStatsVO getAdminStats();

    /**
     * 获取医护人员统计数据
     * @param clinicId 门诊ID
     */
    DashboardVO.MedicalStatsVO getMedicalStats(Long clinicId);

    /**
     * 获取最近接种记录
     */
    List<DashboardVO.RecentRecordVO> getRecentRecords();

    /**
     * 获取管理员运营概览统计
     */
    DashboardVO.AdminTodoStatsVO getAdminTodoStats();

    /**
     * 获取待处理预约
     */
    List<DashboardVO.PendingAppointmentVO> getPendingAppointments();

    /**
     * 获取今日预约列表
     * @param clinicId 门诊ID
     */
    List<com.vaccine.model.vo.AppointmentVO> getTodayAppointments(Long clinicId);

    /**
     * 获取图表数据
     */
    StatisticsChartVO getChartData();

    /**
     * 导出Excel
     */
    void exportExcel(HttpServletResponse response) throws Exception;
}
