package com.vaccine.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vaccine.common.exception.BusinessException;
import com.vaccine.common.result.ResultCodeEnum;
import com.vaccine.mapper.*;
import com.vaccine.model.dto.VaccinationRecordDTO;
import com.vaccine.model.entity.*;
import com.vaccine.model.query.VaccinationRecordQuery;
import com.vaccine.model.vo.NextDoseReminderVO;
import com.vaccine.model.vo.VaccinationRecordVO;
import com.vaccine.service.VaccinationRecordService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.Period;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 接种记录服务实现
 */
@Slf4j
@Service
public class VaccinationRecordServiceImpl extends ServiceImpl<VaccinationRecordMapper, VaccinationRecord> implements VaccinationRecordService {

    @Autowired
    private ChildProfileMapper childProfileMapper;

    @Autowired
    private VaccineInfoMapper vaccineInfoMapper;

    @Autowired
    private ClinicInfoMapper clinicInfoMapper;

    @Autowired
    private MedicalStaffMapper medicalStaffMapper;

    @Autowired
    private AppointmentRecordMapper appointmentRecordMapper;

    @Autowired
    private ParentUserMapper parentUserMapper;

    @Autowired
    private VaccinationPlanItemMapper vaccinationPlanItemMapper;

    @Autowired
    private VaccinationPlanMapper vaccinationPlanMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long addRecord(Long staffId, VaccinationRecordDTO dto) {
        // 获取医护信息
        MedicalStaff staff = medicalStaffMapper.selectById(staffId);
        String staffName = staff != null ? staff.getStaffName() : null;

        // 获取门诊信息
        ClinicInfo clinic = null;
        if (dto.getClinicId() != null) {
            clinic = clinicInfoMapper.selectById(dto.getClinicId());
        }

        // 获取疫苗信息
        VaccineInfo vaccine = vaccineInfoMapper.selectById(dto.getVaccineId());

        VaccinationRecord record = new VaccinationRecord();
        BeanUtils.copyProperties(dto, record);
        record.setStaffId(staffId);
        record.setStaffName(staffName);
        if (clinic != null) {
            record.setClinicName(clinic.getClinicName());
        }

        // 计算下一针接种时间（如果还需要接种下一针）
        if (vaccine != null && vaccine.getDoseCount() != null && dto.getDoseNumber() != null) {
            if (dto.getDoseNumber() < vaccine.getDoseCount()) {
                // 还需要接种下一针
                if (dto.getNextDoseDate() != null) {
                    // 使用医护人员设置的日期
                    record.setNextDoseDate(dto.getNextDoseDate());
                    log.info("使用医护设置的下一针日期: {}", dto.getNextDoseDate());
                } else if (vaccine.getIntervalDays() != null && vaccine.getIntervalDays() > 0) {
                    // 自动根据间隔天数计算
                    LocalDate nextDate = dto.getVaccinationDate().plusDays(vaccine.getIntervalDays());
                    record.setNextDoseDate(nextDate);
                    log.info("自动计算下一针日期: {} (间隔{}天)", nextDate, vaccine.getIntervalDays());
                }
            } else {
                // 已完成所有剂次
                record.setNextDoseDate(null);
                log.info("疫苗{}已完成全部{}剂次接种", vaccine.getVaccineName(), vaccine.getDoseCount());
            }
        }

        this.save(record);

        // 更新接种计划项状态为"已接种"
        updatePlanItemStatus(dto.getChildId(), dto.getVaccineId(), dto.getDoseNumber(), record.getId(), dto.getVaccinationDate());

        // 如果有预约ID，处理预约相关逻辑
        if (dto.getAppointmentId() != null) {
            log.info("=== 处理预约相关逻辑 ===");
            log.info("appointmentId: {}", dto.getAppointmentId());
            AppointmentRecord appointment = appointmentRecordMapper.selectById(dto.getAppointmentId());
            if (appointment != null) {
                log.info("找到预约记录: id={}, appointmentNo={}, status={}",
                    appointment.getId(), appointment.getAppointmentNo(), appointment.getStatus());

                // 1. 如果提供了收费金额，先登记收费
                if (dto.getPaymentAmount() != null && appointment.getPaymentStatus() != 1) {
                    log.info("同时登记收费: 金额={}", dto.getPaymentAmount());
                    appointment.setPaymentStatus(1); // 已收费
                    appointment.setPaymentAmount(dto.getPaymentAmount());
                    appointment.setPaymentTime(java.time.LocalDateTime.now());
                    appointment.setPaymentStaffId(staffId);
                    appointment.setPaymentStaffName(staffName);
                }

                // 2. 更新预约状态为"已完成"
                appointment.setStatus(2); // 2-已完成
                appointmentRecordMapper.updateById(appointment);
                log.info("预约状态已更新为已完成");
            } else {
                log.warn("未找到预约记录: appointmentId={}", dto.getAppointmentId());
            }
        } else {
            // 没有预约ID时，尝试通过childId、vaccineId、doseNumber匹配
            updateRelatedAppointment(dto.getChildId(), dto.getVaccineId(), dto.getDoseNumber());
        }

        return record.getId();
    }

    /**
     * 更新接种计划项状态为"已接种"
     */
    private void updatePlanItemStatus(Long childId, Long vaccineId, Integer doseNumber, Long recordId, LocalDate vaccinatedDate) {
        log.info("=== 更新接种计划项状态 ===");
        log.info("childId: {}, vaccineId: {}, doseNumber: {}", childId, vaccineId, doseNumber);

        // 查找该儿童的接种计划项
        LambdaQueryWrapper<VaccinationPlanItem> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(VaccinationPlanItem::getVaccineId, vaccineId)
               .eq(VaccinationPlanItem::getStatus, 0); // 待接种状态

        // 通过planId关联到childId
        // 先找到该儿童的所有计划
        LambdaQueryWrapper<VaccinationPlan> planWrapper = new LambdaQueryWrapper<>();
        planWrapper.eq(VaccinationPlan::getChildId, childId)
                   .eq(VaccinationPlan::getStatus, 1) // 已生效的计划
                   .eq(VaccinationPlan::getDeleted, 0);

        List<VaccinationPlan> plans = vaccinationPlanMapper.selectList(planWrapper);
        if (plans.isEmpty()) {
            log.warn("未找到该儿童的有效接种计划");
            return;
        }

        List<Long> planIds = plans.stream().map(VaccinationPlan::getId).collect(Collectors.toList());
        wrapper.in(VaccinationPlanItem::getPlanId, planIds);

        // 如果有剂次要求，精确匹配
        if (doseNumber != null) {
            wrapper.eq(VaccinationPlanItem::getDoseNumber, doseNumber);
        }

        List<VaccinationPlanItem> items = vaccinationPlanItemMapper.selectList(wrapper);
        log.info("找到 {} 条待更新的接种计划项", items.size());

        for (VaccinationPlanItem item : items) {
            log.info("更新接种计划项: id={}, planId={}, vaccineId={}, doseNumber={} -> status=1",
                    item.getId(), item.getPlanId(), item.getVaccineId(), item.getDoseNumber());
            item.setStatus(1); // 已接种
            item.setVaccinatedDate(vaccinatedDate);
            item.setVaccinationRecordId(recordId);
            item.setUpdateTime(java.time.LocalDateTime.now());
            vaccinationPlanItemMapper.updateById(item);

            // 更新计划的已完成疫苗数量
            VaccinationPlan plan = vaccinationPlanMapper.selectById(item.getPlanId());
            if (plan != null) {
                int completed = plan.getCompletedVaccines() != null ? plan.getCompletedVaccines() : 0;
                plan.setCompletedVaccines(completed + 1);
                plan.setUpdateTime(java.time.LocalDateTime.now());
                vaccinationPlanMapper.updateById(plan);
                log.info("更新计划已完成数量: planId={}, completedVaccines={}", plan.getId(), plan.getCompletedVaccines());
            }
        }

        if (items.isEmpty()) {
            log.warn("未找到匹配的接种计划项！childId={}, vaccineId={}, doseNumber={}", childId, vaccineId, doseNumber);
        } else {
            log.info("成功更新 {} 条接种计划项状态为已接种", items.size());
        }
    }

    /**
     * 更新相关预约记录的状态
     * 当接种登记后，将对应的预约状态改为"已完成"
     */
    private void updateRelatedAppointment(Long childId, Long vaccineId, Integer doseNumber) {
        log.info("=== 更新预约状态 ===");
        log.info("childId: {}, vaccineId: {}, doseNumber: {}", childId, vaccineId, doseNumber);

        // 先尝试精确匹配（包含剂次）
        LambdaQueryWrapper<AppointmentRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AppointmentRecord::getChildId, childId)
               .eq(AppointmentRecord::getVaccineId, vaccineId)
               .eq(AppointmentRecord::getStatus, 1); // 待接种状态

        // 查询符合条件的预约记录
        List<AppointmentRecord> appointments = appointmentRecordMapper.selectList(wrapper);
        log.info("找到 {} 条待更新的预约记录（基于childId和vaccineId）", appointments.size());

        // 如果有剂次要求，优先匹配剂次相同的预约
        if (doseNumber != null && !appointments.isEmpty()) {
            List<AppointmentRecord> exactMatches = appointments.stream()
                .filter(a -> doseNumber.equals(a.getDoseNumber()))
                .collect(Collectors.toList());

            if (!exactMatches.isEmpty()) {
                log.info("找到 {} 条剂次精确匹配的预约记录", exactMatches.size());
                appointments = exactMatches;
            } else {
                // 如果没有精确匹配，则匹配剂次为null的预约（兼容旧数据）
                List<AppointmentRecord> nullDoseMatches = appointments.stream()
                    .filter(a -> a.getDoseNumber() == null)
                    .collect(Collectors.toList());
                if (!nullDoseMatches.isEmpty()) {
                    log.info("未找到剂次精确匹配，使用 {} 条剂次为空的预约记录", nullDoseMatches.size());
                    appointments = nullDoseMatches;
                }
            }
        }

        // 将这些预约状态更新为"已完成"
        for (AppointmentRecord appointment : appointments) {
            log.info("更新预约记录: id={}, appointmentNo={}, childId={}, vaccineId={}, doseNumber={} -> status=2",
                appointment.getId(), appointment.getAppointmentNo(), appointment.getChildId(),
                appointment.getVaccineId(), appointment.getDoseNumber());
            appointment.setStatus(2); // 2-已完成
            appointmentRecordMapper.updateById(appointment);
        }

        if (appointments.isEmpty()) {
            log.warn("未找到匹配的预约记录！childId={}, vaccineId={}, doseNumber={}", childId, vaccineId, doseNumber);
        } else {
            log.info("成功更新 {} 条预约记录状态为已完成", appointments.size());
        }
    }

    @Override
    public List<VaccinationRecordVO> getChildRecords(Long childId) {
        LambdaQueryWrapper<VaccinationRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(VaccinationRecord::getChildId, childId)
               .orderByDesc(VaccinationRecord::getVaccinationDate);

        return this.list(wrapper).stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    @Override
    public List<VaccinationRecordVO> getParentChildrenRecords(Long parentId) {
        // 获取该家长的所有儿童
        LambdaQueryWrapper<ChildProfile> childWrapper = new LambdaQueryWrapper<>();
        childWrapper.eq(ChildProfile::getParentId, parentId);
        List<ChildProfile> children = childProfileMapper.selectList(childWrapper);

        if (children == null || children.isEmpty()) {
            return new ArrayList<>();
        }

        // 获取所有儿童的ID列表
        List<Long> childIds = children.stream()
                .map(ChildProfile::getId)
                .collect(Collectors.toList());

        // 查询这些儿童的所有接种记录
        LambdaQueryWrapper<VaccinationRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(VaccinationRecord::getChildId, childIds)
               .orderByDesc(VaccinationRecord::getVaccinationDate);

        return this.list(wrapper).stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    @Override
    public Page<VaccinationRecordVO> pageQuery(VaccinationRecordQuery query) {
        Page<VaccinationRecord> page = new Page<>(query.getPageNum(), query.getPageSize());
        LambdaQueryWrapper<VaccinationRecord> wrapper = new LambdaQueryWrapper<>();

        // 按儿童姓名模糊查询：先查出匹配的childId列表
        if (query.getChildName() != null && !query.getChildName().isEmpty()) {
            LambdaQueryWrapper<ChildProfile> childWrapper = new LambdaQueryWrapper<>();
            childWrapper.like(ChildProfile::getChildName, query.getChildName());
            List<Long> childIds = childProfileMapper.selectList(childWrapper)
                    .stream().map(ChildProfile::getId).collect(Collectors.toList());
            if (childIds.isEmpty()) {
                // 没有匹配的儿童，直接返回空
                Page<VaccinationRecordVO> emptyPage = new Page<>(query.getPageNum(), query.getPageSize(), 0);
                emptyPage.setRecords(new java.util.ArrayList<>());
                return emptyPage;
            }
            wrapper.in(VaccinationRecord::getChildId, childIds);
        }
        if (query.getChildId() != null) {
            wrapper.eq(VaccinationRecord::getChildId, query.getChildId());
        }
        if (query.getVaccineId() != null) {
            wrapper.eq(VaccinationRecord::getVaccineId, query.getVaccineId());
        }
        if (query.getClinicId() != null) {
            wrapper.eq(VaccinationRecord::getClinicId, query.getClinicId());
        }
        if (query.getVaccinationDateStart() != null) {
            wrapper.ge(VaccinationRecord::getVaccinationDate, query.getVaccinationDateStart());
        }
        if (query.getVaccinationDateEnd() != null) {
            wrapper.le(VaccinationRecord::getVaccinationDate, query.getVaccinationDateEnd());
        }

        wrapper.orderByDesc(VaccinationRecord::getVaccinationDate);
        
        Page<VaccinationRecord> result = this.page(page, wrapper);
        Page<VaccinationRecordVO> voPage = new Page<>(result.getCurrent(), result.getSize(), result.getTotal());
        voPage.setRecords(result.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList()));
        return voPage;
    }

    @Override
    public VaccinationRecordVO getRecordDetail(Long id) {
        VaccinationRecord record = this.getById(id);
        if (record == null) {
            throw new BusinessException(ResultCodeEnum.VACCINATION_RECORD_NOT_FOUND);
        }
        return convertToVO(record);
    }

    private VaccinationRecordVO convertToVO(VaccinationRecord record) {
        VaccinationRecordVO vo = new VaccinationRecordVO();
        BeanUtils.copyProperties(record, vo);
        
        // 获取儿童姓名
        ChildProfile child = childProfileMapper.selectById(record.getChildId());
        if (child != null) {
            vo.setChildName(child.getChildName());
        }
        
        // 获取疫苗名称
        VaccineInfo vaccine = vaccineInfoMapper.selectById(record.getVaccineId());
        if (vaccine != null) {
            vo.setVaccineName(vaccine.getVaccineName());
        }
        
        vo.setStatusText(getStatusText(record.getStatus()));
        return vo;
    }

    private String getStatusText(Integer status) {
        switch (status) {
            case 1: return "正常";
            case 2: return "补种";
            case 3: return "加强";
            default: return "未知";
        }
    }

    @Override
    public void setNextDoseDate(Long recordId, LocalDate nextDoseDate) {
        VaccinationRecord record = this.getById(recordId);
        if (record == null) {
            throw new BusinessException(ResultCodeEnum.VACCINATION_RECORD_NOT_FOUND);
        }
        record.setNextDoseDate(nextDoseDate);
        this.updateById(record);
    }

    @Override
    public List<NextDoseReminderVO> getNextDoseReminders(Long clinicId, String status) {
        LocalDate today = LocalDate.now();
        List<NextDoseReminderVO> result = new ArrayList<>();

        // ========== 1. 查询预约逾期的记录 ==========
        LambdaQueryWrapper<AppointmentRecord> appointmentWrapper = new LambdaQueryWrapper<>();
        appointmentWrapper.eq(AppointmentRecord::getStatus, 5); // 已过期状态

        // 如果指定了门诊ID，只查询该门诊的记录
        if (clinicId != null) {
            appointmentWrapper.eq(AppointmentRecord::getClinicId, clinicId);
        }

        // 根据状态筛选（预约逾期只在 overdue 和 all 时显示）
        if ("today".equals(status) || "upcoming".equals(status)) {
            // 预约逾期不包含在"今天到期"和"即将到期"中
        } else {
            List<AppointmentRecord> overdueAppointments = appointmentRecordMapper.selectList(appointmentWrapper);
            log.info("找到 {} 条预约逾期记录", overdueAppointments.size());

            for (AppointmentRecord appointment : overdueAppointments) {
                NextDoseReminderVO vo = new NextDoseReminderVO();
                vo.setReminderType("appointment");
                vo.setReminderTypeText("预约逾期");
                vo.setAppointmentId(appointment.getId());
                vo.setChildId(appointment.getChildId());
                vo.setChildName(appointment.getChildName());
                vo.setVaccineId(appointment.getVaccineId());
                vo.setVaccineName(appointment.getVaccineName());
                vo.setNextDose(appointment.getDoseNumber());
                vo.setAppointmentDate(appointment.getAppointmentDate());
                vo.setTimeSlot(appointment.getTimeSlot());
                vo.setNextDoseDate(appointment.getAppointmentDate());
                vo.setClinicName(appointment.getClinicName());
                vo.setParentId(appointment.getParentId());

                // 获取儿童详细信息
                ChildProfile child = childProfileMapper.selectById(appointment.getChildId());
                if (child != null) {
                    vo.setGenderText(child.getGender() == 1 ? "男" : "女");
                    if (child.getBirthDate() != null) {
                        Period period = Period.between(child.getBirthDate(), today);
                        vo.setAgeInMonths(period.getYears() * 12 + period.getMonths());
                    }
                }

                // 获取家长信息
                ParentUser parent = parentUserMapper.selectById(appointment.getParentId());
                if (parent != null) {
                    vo.setParentName(parent.getRealName() != null ? parent.getRealName() : parent.getNickname());
                    vo.setParentPhone(parent.getPhone());
                }

                // 获取疫苗总剂次
                VaccineInfo vaccine = vaccineInfoMapper.selectById(appointment.getVaccineId());
                if (vaccine != null) {
                    vo.setTotalDose(vaccine.getDoseCount());
                }

                // 计算逾期天数
                long daysUntil = ChronoUnit.DAYS.between(today, appointment.getAppointmentDate());
                vo.setDaysUntilNextDose((int) daysUntil);
                vo.setStatus("overdue");
                vo.setStatusText("预约逾期" + Math.abs(daysUntil) + "天");

                result.add(vo);
            }
        }

        // ========== 2. 查询下一针逾期/即将到期的记录 ==========
        LambdaQueryWrapper<VaccinationRecord> recordWrapper = new LambdaQueryWrapper<>();
        recordWrapper.isNotNull(VaccinationRecord::getNextDoseDate);

        if (clinicId != null) {
            recordWrapper.eq(VaccinationRecord::getClinicId, clinicId);
        }

        // 根据状态筛选
        if ("overdue".equals(status)) {
            recordWrapper.lt(VaccinationRecord::getNextDoseDate, today);
        } else if ("today".equals(status)) {
            recordWrapper.eq(VaccinationRecord::getNextDoseDate, today);
        } else if ("upcoming".equals(status)) {
            recordWrapper.ge(VaccinationRecord::getNextDoseDate, today)
                         .le(VaccinationRecord::getNextDoseDate, today.plusDays(7));
        }

        recordWrapper.orderByAsc(VaccinationRecord::getNextDoseDate);

        List<VaccinationRecord> records = this.list(recordWrapper);
        log.info("找到 {} 条下一针提醒记录", records.size());

        for (VaccinationRecord record : records) {
            NextDoseReminderVO vo = new NextDoseReminderVO();
            vo.setReminderType("next_dose");
            vo.setReminderTypeText("下一针");
            vo.setRecordId(record.getId());
            vo.setChildId(record.getChildId());
            vo.setVaccineId(record.getVaccineId());
            vo.setCurrentDose(record.getDoseNumber());
            vo.setLastVaccinationDate(record.getVaccinationDate());
            vo.setNextDoseDate(record.getNextDoseDate());
            vo.setClinicName(record.getClinicName());

            // 获取儿童信息
            ChildProfile child = childProfileMapper.selectById(record.getChildId());
            if (child != null) {
                vo.setChildName(child.getChildName());
                vo.setGenderText(child.getGender() == 1 ? "男" : "女");
                vo.setParentId(child.getParentId());

                if (child.getBirthDate() != null) {
                    Period period = Period.between(child.getBirthDate(), today);
                    vo.setAgeInMonths(period.getYears() * 12 + period.getMonths());
                }

                ParentUser parent = parentUserMapper.selectById(child.getParentId());
                if (parent != null) {
                    vo.setParentName(parent.getRealName() != null ? parent.getRealName() : parent.getNickname());
                    vo.setParentPhone(parent.getPhone());
                }
            }

            // 获取疫苗信息
            VaccineInfo vaccine = vaccineInfoMapper.selectById(record.getVaccineId());
            if (vaccine != null) {
                vo.setVaccineName(vaccine.getVaccineName());
                vo.setTotalDose(vaccine.getDoseCount());
                vo.setNextDose(record.getDoseNumber() + 1);
            }

            // 计算距离下一针的天数
            long daysUntil = ChronoUnit.DAYS.between(today, record.getNextDoseDate());
            vo.setDaysUntilNextDose((int) daysUntil);

            // 设置状态
            if (daysUntil < 0) {
                vo.setStatus("overdue");
                vo.setStatusText("逾期" + Math.abs(daysUntil) + "天");
            } else if (daysUntil == 0) {
                vo.setStatus("today");
                vo.setStatusText("今天到期");
            } else if (daysUntil <= 3) {
                vo.setStatus("urgent");
                vo.setStatusText(daysUntil + "天后到期");
            } else if (daysUntil <= 7) {
                vo.setStatus("upcoming");
                vo.setStatusText(daysUntil + "天后到期");
            } else {
                vo.setStatus("normal");
                vo.setStatusText(daysUntil + "天后到期");
            }

            result.add(vo);
        }

        // 按紧急程度排序：逾期 > 今天 > 即将到期
        result.sort(Comparator.comparingInt(NextDoseReminderVO::getDaysUntilNextDose));

        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int fixNextDoseDates() {
        log.info("=== 开始修复旧数据的下一针日期 ===");

        // 查询所有没有设置 next_dose_date 的接种记录
        LambdaQueryWrapper<VaccinationRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.isNull(VaccinationRecord::getNextDoseDate);

        List<VaccinationRecord> records = this.list(wrapper);
        log.info("找到 {} 条没有设置下一针日期的记录", records.size());

        int fixedCount = 0;
        for (VaccinationRecord record : records) {
            // 获取疫苗信息
            VaccineInfo vaccine = vaccineInfoMapper.selectById(record.getVaccineId());
            if (vaccine == null) {
                log.warn("疫苗不存在: vaccineId={}", record.getVaccineId());
                continue;
            }

            // 检查是否还需要下一针
            if (vaccine.getDoseCount() == null || record.getDoseNumber() == null) {
                continue;
            }

            if (record.getDoseNumber() >= vaccine.getDoseCount()) {
                // 已完成所有剂次，不需要下一针
                continue;
            }

            // 计算下一针日期
            if (vaccine.getIntervalDays() != null && vaccine.getIntervalDays() > 0 && record.getVaccinationDate() != null) {
                LocalDate nextDate = record.getVaccinationDate().plusDays(vaccine.getIntervalDays());
                record.setNextDoseDate(nextDate);
                this.updateById(record);
                fixedCount++;
                log.info("修复记录: id={}, childId={}, vaccineId={}, nextDoseDate={}",
                        record.getId(), record.getChildId(), record.getVaccineId(), nextDate);
            }
        }

        log.info("=== 修复完成，共修复 {} 条记录 ===", fixedCount);
        return fixedCount;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void dismissReminder(String reminderType, Long recordId, Long appointmentId) {
        log.info("=== 删除/忽略接种提醒 ===");
        log.info("reminderType: {}, recordId: {}, appointmentId: {}", reminderType, recordId, appointmentId);

        if ("next_dose".equals(reminderType) && recordId != null) {
            // 使用 LambdaUpdateWrapper 明确将 next_dose_date 设置为 null
            // 因为 updateById 默认会忽略 null 值字段
            LambdaQueryWrapper<VaccinationRecord> updateWrapper = new LambdaQueryWrapper<>();
            updateWrapper.eq(VaccinationRecord::getId, recordId);

            VaccinationRecord updateRecord = new VaccinationRecord();
            updateRecord.setId(recordId);

            // 使用原生SQL更新，确保能设置null值
            boolean success = this.lambdaUpdate()
                    .eq(VaccinationRecord::getId, recordId)
                    .set(VaccinationRecord::getNextDoseDate, null)
                    .update();

            log.info("已清除接种记录的下一针日期: recordId={}, success={}", recordId, success);
        } else if ("appointment".equals(reminderType) && appointmentId != null) {
            // 取消预约（设置状态为已取消）
            AppointmentRecord appointment = appointmentRecordMapper.selectById(appointmentId);
            if (appointment != null) {
                appointment.setStatus(3); // 3-已取消
                appointmentRecordMapper.updateById(appointment);
                log.info("已取消预约记录: appointmentId={}", appointmentId);
            }
        } else {
            log.warn("无效的提醒类型或ID: reminderType={}, recordId={}, appointmentId={}",
                    reminderType, recordId, appointmentId);
        }
    }

    @Override
    public java.util.Map<String, Object> getChildRecordsGrouped(Long childId) {
        log.info("=== 获取儿童的接种记录（按方案分组） ===");
        log.info("childId: {}", childId);

        java.util.Map<String, Object> result = new java.util.HashMap<>();
        List<java.util.Map<String, Object>> planGroups = new ArrayList<>();
        List<java.util.Map<String, Object>> outsideRecords = new ArrayList<>();

        // 1. 获取该儿童的所有接种记录
        LambdaQueryWrapper<VaccinationRecord> recordWrapper = new LambdaQueryWrapper<>();
        recordWrapper.eq(VaccinationRecord::getChildId, childId)
                .orderByDesc(VaccinationRecord::getVaccinationDate);
        List<VaccinationRecord> allRecords = this.list(recordWrapper);
        log.info("找到 {} 条接种记录", allRecords.size());

        // 2. 获取该儿童的所有有效接种计划
        LambdaQueryWrapper<VaccinationPlan> planWrapper = new LambdaQueryWrapper<>();
        planWrapper.eq(VaccinationPlan::getChildId, childId)
                .eq(VaccinationPlan::getStatus, 1) // 已生效的计划
                .eq(VaccinationPlan::getDeleted, 0)
                .orderByDesc(VaccinationPlan::getCreateTime);
        List<VaccinationPlan> plans = vaccinationPlanMapper.selectList(planWrapper);
        log.info("找到 {} 个有效接种计划", plans.size());

        // 3. 为每个计划创建分组
        for (VaccinationPlan plan : plans) {
            java.util.Map<String, Object> planGroup = new java.util.HashMap<>();
            planGroup.put("planId", plan.getId());
            planGroup.put("planName", plan.getPlanName());
            planGroup.put("totalPrice", plan.getTotalPrice());

            // 获取该计划的所有疫苗项
            List<VaccinationPlanItem> planItems = vaccinationPlanItemMapper.selectByPlanIdWithVaccineInfo(plan.getId());

            // 计算完成进度
            int completedCount = (int) planItems.stream().filter(item -> item.getStatus() == 1).count();
            int totalCount = planItems.size();
            planGroup.put("completedCount", completedCount);
            planGroup.put("totalCount", totalCount);

            // 找出属于该计划的接种记录
            List<java.util.Map<String, Object>> planRecords = new ArrayList<>();
            for (VaccinationRecord record : allRecords) {
                boolean inPlan = planItems.stream()
                        .anyMatch(item ->
                                item.getVaccineId().equals(record.getVaccineId()) &&
                                item.getDoseNumber().equals(record.getDoseNumber())
                        );

                if (inPlan) {
                    java.util.Map<String, Object> recordMap = new java.util.HashMap<>();
                    recordMap.put("id", record.getId());
                    recordMap.put("vaccineId", record.getVaccineId());
                    recordMap.put("doseNumber", record.getDoseNumber());
                    recordMap.put("vaccinationDate", record.getVaccinationDate());
                    recordMap.put("clinicName", record.getClinicName());
                    recordMap.put("batchNumber", record.getBatchNumber());

                    // 获取疫苗信息
                    VaccineInfo vaccine = vaccineInfoMapper.selectById(record.getVaccineId());
                    if (vaccine != null) {
                        recordMap.put("vaccineName", vaccine.getVaccineName());
                        recordMap.put("vaccineType", vaccine.getVaccineType());
                        recordMap.put("vaccineTypeText", vaccine.getVaccineType() == 1 ? "一类疫苗" : "二类疫苗");
                        recordMap.put("totalDoses", vaccine.getDoseCount());
                        recordMap.put("price", vaccine.getPrice());
                    }

                    planRecords.add(recordMap);
                }
            }

            planGroup.put("records", planRecords);
            planGroups.add(planGroup);
            log.info("计划 {} 包含 {} 条接种记录", plan.getPlanName(), planRecords.size());
        }

        // 4. 找出方案外的接种记录
        for (VaccinationRecord record : allRecords) {
            boolean inAnyPlan = false;

            // 检查是否属于任何一个计划
            for (VaccinationPlan plan : plans) {
                List<VaccinationPlanItem> planItems = vaccinationPlanItemMapper.selectByPlanIdWithVaccineInfo(plan.getId());
                boolean inThisPlan = planItems.stream()
                        .anyMatch(item ->
                                item.getVaccineId().equals(record.getVaccineId()) &&
                                item.getDoseNumber().equals(record.getDoseNumber())
                        );
                if (inThisPlan) {
                    inAnyPlan = true;
                    break;
                }
            }

            if (!inAnyPlan) {
                java.util.Map<String, Object> recordMap = new java.util.HashMap<>();
                recordMap.put("id", record.getId());
                recordMap.put("vaccineId", record.getVaccineId());
                recordMap.put("doseNumber", record.getDoseNumber());
                recordMap.put("vaccinationDate", record.getVaccinationDate());
                recordMap.put("clinicName", record.getClinicName());
                recordMap.put("batchNumber", record.getBatchNumber());

                // 获取疫苗信息
                VaccineInfo vaccine = vaccineInfoMapper.selectById(record.getVaccineId());
                if (vaccine != null) {
                    recordMap.put("vaccineName", vaccine.getVaccineName());
                    recordMap.put("vaccineType", vaccine.getVaccineType());
                    recordMap.put("vaccineTypeText", vaccine.getVaccineType() == 1 ? "一类疫苗" : "二类疫苗");
                    recordMap.put("totalDoses", vaccine.getDoseCount());
                    recordMap.put("price", vaccine.getPrice());
                }

                outsideRecords.add(recordMap);
            }
        }

        result.put("plans", planGroups);
        result.put("outsideRecords", outsideRecords);
        log.info("方案内记录分为 {} 个计划组，方案外记录 {} 条", planGroups.size(), outsideRecords.size());

        return result;
    }
}



