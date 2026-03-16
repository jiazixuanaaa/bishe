package com.vaccine.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.vaccine.mapper.*;
import com.vaccine.model.entity.*;
import com.vaccine.model.vo.AppointmentVO;
import com.vaccine.model.vo.ChartDataVO;
import com.vaccine.model.vo.DashboardVO;
import com.vaccine.model.vo.StatisticsChartVO;
import com.vaccine.service.StatisticsService;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletResponse;
import java.net.URLEncoder;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
public class StatisticsServiceImpl implements StatisticsService {

    @Autowired
    private VaccineInfoMapper vaccineInfoMapper;

    @Autowired
    private ChildProfileMapper childProfileMapper;

    @Autowired
    private AppointmentRecordMapper appointmentRecordMapper;

    @Autowired
    private MedicalStaffMapper medicalStaffMapper;

    @Autowired
    private VaccinationRecordMapper vaccinationRecordMapper;

    @Autowired
    private ParentUserMapper parentUserMapper;

    @Autowired
    private CommunityPostMapper communityPostMapper;

    @Autowired
    private ClinicInfoMapper clinicInfoMapper;

    @Override
    public DashboardVO.AdminStatsVO getAdminStats() {
        DashboardVO.AdminStatsVO stats = new DashboardVO.AdminStatsVO();

        // 统计启用的疫苗种类
        Long vaccineCount = vaccineInfoMapper.selectCount(
                new LambdaQueryWrapper<VaccineInfo>()
                        .eq(VaccineInfo::getStatus, 1)
        );
        stats.setVaccineCount(vaccineCount);

        // 统计启用的儿童档案
        Long childCount = childProfileMapper.selectCount(
                new LambdaQueryWrapper<ChildProfile>()
                        .eq(ChildProfile::getStatus, 1)
        );
        stats.setChildCount(childCount);

        // 统计今日所有预约（不限状态）
        LocalDate today = LocalDate.now();
        Long appointmentCount = appointmentRecordMapper.selectCount(
                new LambdaQueryWrapper<AppointmentRecord>()
                        .eq(AppointmentRecord::getAppointmentDate, today)
        );
        stats.setAppointmentCount(appointmentCount);

        // 统计所有医护人员（不限状态，只要未删除）
        Long staffCount = medicalStaffMapper.selectCount(
                new LambdaQueryWrapper<MedicalStaff>()
        );
        stats.setStaffCount(staffCount);

        return stats;
    }

    @Override
    public DashboardVO.MedicalStatsVO getMedicalStats(Long clinicId) {
        DashboardVO.MedicalStatsVO stats = new DashboardVO.MedicalStatsVO();
        LocalDate today = LocalDate.now();

        Long todayAppointments = appointmentRecordMapper.selectCount(
                new LambdaQueryWrapper<AppointmentRecord>()
                        .eq(AppointmentRecord::getClinicId, clinicId)
                        .eq(AppointmentRecord::getAppointmentDate, today)
        );
        stats.setTodayAppointments(todayAppointments);

        Long todayVaccinations = vaccinationRecordMapper.selectCount(
                new LambdaQueryWrapper<VaccinationRecord>()
                        .eq(VaccinationRecord::getClinicId, clinicId)
                        .eq(VaccinationRecord::getVaccinationDate, today)
        );
        stats.setTodayVaccinations(todayVaccinations);

        Long pendingAppointments = appointmentRecordMapper.selectCount(
                new LambdaQueryWrapper<AppointmentRecord>()
                        .eq(AppointmentRecord::getClinicId, clinicId)
                        .eq(AppointmentRecord::getAppointmentDate, today)
                        .eq(AppointmentRecord::getStatus, 1)
        );
        stats.setPendingAppointments(pendingAppointments);

        Long completedAppointments = appointmentRecordMapper.selectCount(
                new LambdaQueryWrapper<AppointmentRecord>()
                        .eq(AppointmentRecord::getClinicId, clinicId)
                        .eq(AppointmentRecord::getAppointmentDate, today)
                        .eq(AppointmentRecord::getStatus, 2)
        );
        stats.setCompletedAppointments(completedAppointments);

        return stats;
    }

    @Override
    public List<DashboardVO.RecentRecordVO> getRecentRecords() {
        List<VaccinationRecord> records = vaccinationRecordMapper.selectList(
                new LambdaQueryWrapper<VaccinationRecord>()
                        .orderByDesc(VaccinationRecord::getCreateTime)
                        .last("LIMIT 5")
        );

        List<DashboardVO.RecentRecordVO> result = new ArrayList<>();
        for (VaccinationRecord record : records) {
            DashboardVO.RecentRecordVO vo = new DashboardVO.RecentRecordVO();

            ChildProfile child = childProfileMapper.selectById(record.getChildId());
            vo.setChildName(child != null ? child.getChildName() : "");

            VaccineInfo vaccine = vaccineInfoMapper.selectById(record.getVaccineId());
            vo.setVaccineName(vaccine != null ? vaccine.getVaccineName() : "");

            vo.setVaccinationDate(record.getVaccinationDate() != null ?
                record.getVaccinationDate().toString() : "");
            vo.setStatus(record.getStatus());
            vo.setStatusText(getRecordStatusText(record.getStatus()));

            result.add(vo);
        }

        return result;
    }

    @Override
    public List<DashboardVO.PendingAppointmentVO> getPendingAppointments() {
        List<AppointmentRecord> appointments = appointmentRecordMapper.selectList(
                new LambdaQueryWrapper<AppointmentRecord>()
                        .eq(AppointmentRecord::getStatus, 1)
                        .orderByAsc(AppointmentRecord::getAppointmentDate)
                        .orderByAsc(AppointmentRecord::getTimeSlot)
                        .last("LIMIT 5")
        );

        List<DashboardVO.PendingAppointmentVO> result = new ArrayList<>();
        for (AppointmentRecord appointment : appointments) {
            DashboardVO.PendingAppointmentVO vo = new DashboardVO.PendingAppointmentVO();

            ChildProfile child = childProfileMapper.selectById(appointment.getChildId());
            vo.setChildName(child != null ? child.getChildName() : "");

            VaccineInfo vaccine = vaccineInfoMapper.selectById(appointment.getVaccineId());
            vo.setVaccineName(vaccine != null ? vaccine.getVaccineName() : "");

            vo.setAppointmentDate(appointment.getAppointmentDate() != null ?
                appointment.getAppointmentDate().toString() : "");
            vo.setTimeSlot(appointment.getTimeSlot());

            result.add(vo);
        }

        return result;
    }

    @Override
    public List<AppointmentVO> getTodayAppointments(Long clinicId) {
        LocalDate today = LocalDate.now();

        List<AppointmentRecord> appointments = appointmentRecordMapper.selectList(
                new LambdaQueryWrapper<AppointmentRecord>()
                        .eq(AppointmentRecord::getClinicId, clinicId)
                        .eq(AppointmentRecord::getAppointmentDate, today)
                        .orderByAsc(AppointmentRecord::getTimeSlot)
        );

        return appointments.stream().map(appointment -> {
            AppointmentVO vo = new AppointmentVO();
            BeanUtils.copyProperties(appointment, vo);

            ChildProfile child = childProfileMapper.selectById(appointment.getChildId());
            vo.setChildName(child != null ? child.getChildName() : "");

            VaccineInfo vaccine = vaccineInfoMapper.selectById(appointment.getVaccineId());
            vo.setVaccineName(vaccine != null ? vaccine.getVaccineName() : "");

            vo.setClinicName("");

            vo.setStatusText(getAppointmentStatusText(appointment.getStatus()));

            return vo;
        }).collect(Collectors.toList());
    }

    @Override
    public DashboardVO.AdminTodoStatsVO getAdminTodoStats() {
        DashboardVO.AdminTodoStatsVO todo = new DashboardVO.AdminTodoStatsVO();
        LocalDate today = LocalDate.now();

        // 今日新注册家长数
        Long newUsersToday = parentUserMapper.selectCount(
                new LambdaQueryWrapper<ParentUser>()
                        .apply("DATE(create_time) = {0}", today)
        );
        todo.setNewUsersToday(newUsersToday);

        // 今日新帖数
        Long newPostsToday = communityPostMapper.selectCount(
                new LambdaQueryWrapper<CommunityPost>()
                        .apply("DATE(create_time) = {0}", today)
        );
        todo.setNewPostsToday(newPostsToday);

        // 注册家长总数
        Long parentCount = parentUserMapper.selectCount(
                new LambdaQueryWrapper<ParentUser>()
        );
        todo.setParentCount(parentCount);

        // 门诊数量（启用状态）
        Long clinicCount = clinicInfoMapper.selectCount(
                new LambdaQueryWrapper<ClinicInfo>()
                        .eq(ClinicInfo::getStatus, 1)
        );
        todo.setClinicCount(clinicCount);

        return todo;
    }

    @Override
    public StatisticsChartVO getChartData() {
        StatisticsChartVO chartVO = new StatisticsChartVO();
        int currentYear = LocalDate.now().getYear();

        // 1. 按月统计接种趋势
        ChartDataVO monthlyTrend = new ChartDataVO();
        List<String> monthLabels = new ArrayList<>();
        List<Long> monthValues = new ArrayList<>();
        for (int m = 1; m <= 12; m++) {
            monthLabels.add(m + "月");
            String monthStr = String.format("%d-%02d", currentYear, m);
            Long count = vaccinationRecordMapper.selectCount(
                    new LambdaQueryWrapper<VaccinationRecord>()
                            .apply("DATE_FORMAT(vaccination_date, '%Y-%m') = {0}", monthStr)
            );
            monthValues.add(count);
        }
        monthlyTrend.setLabels(monthLabels);
        monthlyTrend.setValues(monthValues);
        chartVO.setMonthlyTrend(monthlyTrend);

        // 2. 按疫苗类型统计
        ChartDataVO vaccineTypeDist = new ChartDataVO();
        List<String> vaccineLabels = new ArrayList<>();
        List<Long> vaccineValues = new ArrayList<>();
        QueryWrapper<VaccinationRecord> vaccineWrapper = new QueryWrapper<>();
        vaccineWrapper.select("vaccine_id, COUNT(*) as cnt")
                .groupBy("vaccine_id")
                .orderByDesc("cnt")
                .last("LIMIT 10");
        List<Map<String, Object>> vaccineStats = vaccinationRecordMapper.selectMaps(vaccineWrapper);
        for (Map<String, Object> map : vaccineStats) {
            Long vaccineId = ((Number) map.get("vaccine_id")).longValue();
            Long cnt = ((Number) map.get("cnt")).longValue();
            VaccineInfo vaccine = vaccineInfoMapper.selectById(vaccineId);
            vaccineLabels.add(vaccine != null ? vaccine.getVaccineName() : "未知疫苗");
            vaccineValues.add(cnt);
        }
        vaccineTypeDist.setLabels(vaccineLabels);
        vaccineTypeDist.setValues(vaccineValues);
        chartVO.setVaccineTypeDist(vaccineTypeDist);

        // 3. 按预约状态统计
        ChartDataVO appointmentStatusDist = new ChartDataVO();
        List<String> statusLabels = new ArrayList<>();
        List<Long> statusValues = new ArrayList<>();
        QueryWrapper<AppointmentRecord> statusWrapper = new QueryWrapper<>();
        statusWrapper.select("status, COUNT(*) as cnt").groupBy("status");
        List<Map<String, Object>> statusStats = appointmentRecordMapper.selectMaps(statusWrapper);
        for (Map<String, Object> map : statusStats) {
            Integer status = ((Number) map.get("status")).intValue();
            Long cnt = ((Number) map.get("cnt")).longValue();
            statusLabels.add(getAppointmentStatusText(status));
            statusValues.add(cnt);
        }
        appointmentStatusDist.setLabels(statusLabels);
        appointmentStatusDist.setValues(statusValues);
        chartVO.setAppointmentStatusDist(appointmentStatusDist);

        // 4. 汇总数据
        chartVO.setTotalRecords(vaccinationRecordMapper.selectCount(new LambdaQueryWrapper<>()));
        chartVO.setTotalChildren(childProfileMapper.selectCount(new LambdaQueryWrapper<>()));
        chartVO.setTotalAppointments(appointmentRecordMapper.selectCount(new LambdaQueryWrapper<>()));

        return chartVO;
    }

    @Override
    public void exportExcel(HttpServletResponse response) throws Exception {
        Workbook workbook = new XSSFWorkbook();

        // Sheet1: 最近接种记录
        Sheet sheet1 = workbook.createSheet("接种记录");
        String[] headers1 = {"儿童姓名", "疫苗名称", "接种日期", "状态"};
        Row headerRow1 = sheet1.createRow(0);
        for (int i = 0; i < headers1.length; i++) {
            headerRow1.createCell(i).setCellValue(headers1[i]);
        }
        List<VaccinationRecord> records = vaccinationRecordMapper.selectList(
                new LambdaQueryWrapper<VaccinationRecord>()
                        .orderByDesc(VaccinationRecord::getCreateTime)
                        .last("LIMIT 500")
        );
        int rowIdx = 1;
        for (VaccinationRecord record : records) {
            Row row = sheet1.createRow(rowIdx++);
            ChildProfile child = childProfileMapper.selectById(record.getChildId());
            VaccineInfo vaccine = vaccineInfoMapper.selectById(record.getVaccineId());
            row.createCell(0).setCellValue(child != null ? child.getChildName() : "");
            row.createCell(1).setCellValue(vaccine != null ? vaccine.getVaccineName() : "");
            row.createCell(2).setCellValue(record.getVaccinationDate() != null ? record.getVaccinationDate().toString() : "");
            row.createCell(3).setCellValue(getRecordStatusText(record.getStatus()));
        }

        // Sheet2: 预约记录
        Sheet sheet2 = workbook.createSheet("预约记录");
        String[] headers2 = {"儿童姓名", "疫苗名称", "预约日期", "时段", "状态"};
        Row headerRow2 = sheet2.createRow(0);
        for (int i = 0; i < headers2.length; i++) {
            headerRow2.createCell(i).setCellValue(headers2[i]);
        }
        List<AppointmentRecord> appointments = appointmentRecordMapper.selectList(
                new LambdaQueryWrapper<AppointmentRecord>()
                        .orderByDesc(AppointmentRecord::getCreateTime)
                        .last("LIMIT 500")
        );
        rowIdx = 1;
        for (AppointmentRecord appt : appointments) {
            Row row = sheet2.createRow(rowIdx++);
            row.createCell(0).setCellValue(appt.getChildName() != null ? appt.getChildName() : "");
            row.createCell(1).setCellValue(appt.getVaccineName() != null ? appt.getVaccineName() : "");
            row.createCell(2).setCellValue(appt.getAppointmentDate() != null ? appt.getAppointmentDate().toString() : "");
            row.createCell(3).setCellValue(appt.getTimeSlot() != null ? appt.getTimeSlot() : "");
            row.createCell(4).setCellValue(getAppointmentStatusText(appt.getStatus()));
        }

        // 设置响应头
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        String fileName = URLEncoder.encode("疫苗统计数据.xlsx", "UTF-8");
        response.setHeader("Content-Disposition", "attachment; filename=" + fileName);
        response.setHeader("Access-Control-Expose-Headers", "Content-Disposition");

        workbook.write(response.getOutputStream());
        workbook.close();
    }

    private String getRecordStatusText(Integer status) {
        if (status == null) {
            return "";
        }
        switch (status) {
            case 1:
                return "已完成";
            case 2:
                return "有反应";
            case 3:
                return "已取消";
            default:
                return "";
        }
    }

    private String getAppointmentStatusText(Integer status) {
        if (status == null) {
            return "";
        }
        switch (status) {
            case 1:
                return "待接种";
            case 2:
                return "已完成";
            case 3:
                return "已取消";
            case 4:
                return "已改期";
            case 5:
                return "已过期";
            default:
                return "";
        }
    }
}