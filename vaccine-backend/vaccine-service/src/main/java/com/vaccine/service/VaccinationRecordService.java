package com.vaccine.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.vaccine.model.dto.VaccinationRecordDTO;
import com.vaccine.model.entity.VaccinationRecord;
import com.vaccine.model.query.VaccinationRecordQuery;
import com.vaccine.model.vo.NextDoseReminderVO;
import com.vaccine.model.vo.VaccinationRecordVO;

import java.time.LocalDate;
import java.util.List;

/**
 * 接种记录服务接口
 */
public interface VaccinationRecordService extends IService<VaccinationRecord> {

    /**
     * 登记接种记录
     */
    Long addRecord(Long staffId, VaccinationRecordDTO dto);

    /**
     * 获取儿童的接种记录
     */
    List<VaccinationRecordVO> getChildRecords(Long childId);

    /**
     * 获取儿童的接种记录（分组显示：按方案分组）
     * @param childId 儿童ID
     * @return 包含方案分组的接种记录
     */
    java.util.Map<String, Object> getChildRecordsGrouped(Long childId);

    /**
     * 获取家长所有儿童的接种记录
     */
    List<VaccinationRecordVO> getParentChildrenRecords(Long parentId);

    /**
     * 分页查询接种记录
     */
    Page<VaccinationRecordVO> pageQuery(VaccinationRecordQuery query);

    /**
     * 获取接种记录详情
     */
    VaccinationRecordVO getRecordDetail(Long id);

    /**
     * 设置下一针提醒日期
     */
    void setNextDoseDate(Long recordId, LocalDate nextDoseDate);

    /**
     * 获取下一针接种提醒列表
     * @param clinicId 门诊ID（可选，用于筛选本门诊的记录）
     * @param status 状态筛选：all-全部, upcoming-即将到期, today-今天, overdue-已逾期
     */
    List<NextDoseReminderVO> getNextDoseReminders(Long clinicId, String status);

    /**
     * 修复旧数据的下一针日期（为没有设置next_dose_date的记录自动计算）
     * @return 修复的记录数
     */
    int fixNextDoseDates();

    /**
     * 删除/忽略接种提醒
     * @param reminderType 提醒类型：next_dose-下一针提醒, appointment-预约逾期
     * @param recordId 接种记录ID（next_dose类型时使用）
     * @param appointmentId 预约记录ID（appointment类型时使用）
     */
    void dismissReminder(String reminderType, Long recordId, Long appointmentId);
}




