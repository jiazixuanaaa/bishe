package com.vaccine.service.impl;

import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vaccine.common.exception.BusinessException;
import com.vaccine.common.result.ResultCodeEnum;
import com.vaccine.mapper.AppointmentRecordMapper;
import com.vaccine.mapper.ChildProfileMapper;
import com.vaccine.mapper.ClinicInfoMapper;
import com.vaccine.mapper.MedicalStaffMapper;
import com.vaccine.mapper.VaccineInfoMapper;
import com.vaccine.mapper.VaccinationRecordMapper;
import com.vaccine.model.dto.AppointmentDTO;
import com.vaccine.model.dto.PaymentRecordDTO;
import com.vaccine.model.entity.AppointmentRecord;
import com.vaccine.model.entity.ChildProfile;
import com.vaccine.model.entity.ClinicInfo;
import com.vaccine.model.entity.MedicalStaff;
import com.vaccine.model.entity.VaccineInfo;
import com.vaccine.model.entity.VaccinationRecord;
import com.vaccine.model.query.AppointmentQuery;
import com.vaccine.model.vo.AppointmentVO;
import com.vaccine.service.AppointmentService;
import com.vaccine.service.MessageNotificationService;
import com.vaccine.service.VaccineInventoryService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 预约服务实现
 */
@Slf4j
@Service
public class AppointmentServiceImpl extends ServiceImpl<AppointmentRecordMapper, AppointmentRecord> implements AppointmentService {

    @Autowired
    private ChildProfileMapper childProfileMapper;

    @Autowired
    private VaccineInfoMapper vaccineInfoMapper;

    @Autowired
    private ClinicInfoMapper clinicInfoMapper;

    @Autowired
    private VaccinationRecordMapper vaccinationRecordMapper;

    @Autowired
    private MedicalStaffMapper medicalStaffMapper;

    @Autowired
    private MessageNotificationService messageNotificationService;

    @Autowired
    private VaccineInventoryService inventoryService;

    @Override
    public String createAppointment(Long parentId, AppointmentDTO dto) {
        // 生成预约单号
        String appointmentNo = "APT" + IdUtil.getSnowflakeNextIdStr();

        // 获取儿童信息
        ChildProfile child = childProfileMapper.selectById(dto.getChildId());
        if (child == null) {
            throw new BusinessException(ResultCodeEnum.CHILD_NOT_FOUND);
        }

        // 检查该疫苗该剂次是否已接种
        if (dto.getDoseNumber() != null) {
            LambdaQueryWrapper<VaccinationRecord> recordWrapper = new LambdaQueryWrapper<>();
            recordWrapper.eq(VaccinationRecord::getChildId, dto.getChildId())
                        .eq(VaccinationRecord::getVaccineId, dto.getVaccineId())
                        .eq(VaccinationRecord::getDoseNumber, dto.getDoseNumber());
            Long count = vaccinationRecordMapper.selectCount(recordWrapper);
            if (count > 0) {
                throw new BusinessException(ResultCodeEnum.VACCINE_ALREADY_VACCINATED);
            }
        }

        // 检查是否已有待接种的预约（避免重复预约）
        LambdaQueryWrapper<AppointmentRecord> appointmentWrapper = new LambdaQueryWrapper<>();
        appointmentWrapper.eq(AppointmentRecord::getChildId, dto.getChildId())
                         .eq(AppointmentRecord::getVaccineId, dto.getVaccineId())
                         .eq(AppointmentRecord::getStatus, 1); // 待接种状态
        if (dto.getDoseNumber() != null) {
            appointmentWrapper.eq(AppointmentRecord::getDoseNumber, dto.getDoseNumber());
        }
        Long appointmentCount = this.baseMapper.selectCount(appointmentWrapper);
        if (appointmentCount > 0) {
            throw new BusinessException(ResultCodeEnum.APPOINTMENT_ALREADY_EXISTS);
        }

        // 获取疫苗信息
        VaccineInfo vaccine = vaccineInfoMapper.selectById(dto.getVaccineId());
        String vaccineName = vaccine != null ? vaccine.getVaccineName() : null;

        // 获取门诊信息
        ClinicInfo clinic = clinicInfoMapper.selectById(dto.getClinicId());
        if (clinic == null) {
            throw new BusinessException(ResultCodeEnum.CLINIC_NOT_FOUND);
        }

        // 检查库存是否充足
        boolean stockAvailable = inventoryService.checkStockAvailable(dto.getClinicId(), dto.getVaccineId(), 1);
        if (!stockAvailable) {
            throw new BusinessException("该疫苗库存不足，暂时无法预约");
        }

        AppointmentRecord record = new AppointmentRecord();
        record.setAppointmentNo(appointmentNo);
        record.setParentId(parentId);
        record.setChildId(dto.getChildId());
        record.setChildName(child.getChildName());
        record.setVaccineId(dto.getVaccineId());
        record.setVaccineName(vaccineName);
        record.setDoseNumber(dto.getDoseNumber());
        record.setClinicId(dto.getClinicId());
        record.setClinicName(clinic.getClinicName());
        record.setSlotId(dto.getSlotId());
        record.setAppointmentDate(dto.getAppointmentDate());
        record.setTimeSlot(dto.getTimeSlot());
        record.setAppointmentType(1);
        record.setStatus(1);
        record.setRemark(dto.getRemark());

        this.save(record);

        // 占用库存
        try {
            inventoryService.reserveStock(dto.getClinicId(), dto.getVaccineId(), 1, record.getId());
        } catch (Exception e) {
            log.error("占用库存失败", e);
            // 如果占用库存失败，删除预约记录
            this.removeById(record.getId());
            throw new BusinessException("预约失败：" + e.getMessage());
        }

        // 发送预约成功消息
        try {
            messageNotificationService.createAppointmentSuccessMessage(
                    parentId,
                    record.getId(),
                    child.getChildName(),
                    vaccineName,
                    clinic.getClinicName(),
                    dto.getAppointmentDate().toString(),
                    dto.getTimeSlot()
            );
        } catch (Exception e) {
            log.error("发送预约成功消息失败", e);
        }

        return appointmentNo;
    }

    @Override
    public void cancelAppointment(Long id, Long parentId, String reason) {
        AppointmentRecord record = this.getById(id);
        if (record == null) {
            throw new BusinessException(ResultCodeEnum.APPOINTMENT_NOT_FOUND);
        }
        if (!record.getParentId().equals(parentId)) {
            throw new BusinessException(ResultCodeEnum.APPOINTMENT_NOT_BELONG_TO_USER);
        }
        if (record.getStatus() == 3) {
            throw new BusinessException(ResultCodeEnum.APPOINTMENT_ALREADY_CANCELLED);
        }

        record.setStatus(3);
        record.setCancelReason(reason);
        this.updateById(record);

        // 释放库存
        try {
            inventoryService.releaseStock(record.getClinicId(), record.getVaccineId(), 1, record.getId());
        } catch (Exception e) {
            log.error("释放库存失败", e);
        }
    }

    @Override
    public void completeAppointment(Long id) {
        AppointmentRecord record = this.getById(id);
        if (record == null) {
            throw new BusinessException(ResultCodeEnum.APPOINTMENT_NOT_FOUND);
        }
        record.setStatus(2);
        this.updateById(record);

        // 发送接种完成消息
        try {
            messageNotificationService.createVaccinationCompleteMessage(
                    record.getParentId(),
                    record.getId(),
                    record.getChildName(),
                    record.getVaccineName()
            );
        } catch (Exception e) {
            log.error("发送接种完成消息失败", e);
        }
    }

    @Override
    public AppointmentVO getAppointmentDetail(Long id) {
        AppointmentRecord record = this.getById(id);
        if (record == null) {
            throw new BusinessException(ResultCodeEnum.APPOINTMENT_NOT_FOUND);
        }
        return convertToVO(record);
    }

    @Override
    public List<AppointmentVO> getParentAppointments(Long parentId, Integer status) {
        LambdaQueryWrapper<AppointmentRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AppointmentRecord::getParentId, parentId);
        if (status != null) {
            wrapper.eq(AppointmentRecord::getStatus, status);
        }
        wrapper.orderByDesc(AppointmentRecord::getCreateTime);
        
        return this.list(wrapper).stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    @Override
    public Page<AppointmentVO> pageQuery(AppointmentQuery query) {
        Page<AppointmentRecord> page = new Page<>(query.getPageNum(), query.getPageSize());
        LambdaQueryWrapper<AppointmentRecord> wrapper = new LambdaQueryWrapper<>();
        
        if (query.getParentId() != null) {
            wrapper.eq(AppointmentRecord::getParentId, query.getParentId());
        }
        if (query.getChildId() != null) {
            wrapper.eq(AppointmentRecord::getChildId, query.getChildId());
        }
        if (query.getChildName() != null && !query.getChildName().isEmpty()) {
            wrapper.like(AppointmentRecord::getChildName, query.getChildName());
        }
        if (query.getStatus() != null) {
            wrapper.eq(AppointmentRecord::getStatus, query.getStatus());
        }
        if (query.getClinicId() != null) {
            wrapper.eq(AppointmentRecord::getClinicId, query.getClinicId());
        }
        if (query.getAppointmentDateStart() != null) {
            wrapper.ge(AppointmentRecord::getAppointmentDate, query.getAppointmentDateStart());
        }
        if (query.getAppointmentDateEnd() != null) {
            wrapper.le(AppointmentRecord::getAppointmentDate, query.getAppointmentDateEnd());
        }

        wrapper.orderByDesc(AppointmentRecord::getCreateTime);

        Page<AppointmentRecord> result = this.page(page, wrapper);
        Page<AppointmentVO> voPage = new Page<>(result.getCurrent(), result.getSize(), result.getTotal());
        voPage.setRecords(result.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList()));
        return voPage;
    }

    @Override
    public List<AppointmentVO> getTodayAppointments(Long clinicId) {
        log.info("=== 查询今日预约 ===");
        log.info("门诊ID: {}", clinicId);
        log.info("今日日期: {}", LocalDate.now());

        LambdaQueryWrapper<AppointmentRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AppointmentRecord::getClinicId, clinicId)
               .eq(AppointmentRecord::getAppointmentDate, LocalDate.now())
               .orderByAsc(AppointmentRecord::getTimeSlot);

        List<AppointmentRecord> records = this.list(wrapper);
        log.info("查询到 {} 条预约记录", records.size());

        // 打印所有记录的详细信息
        for (AppointmentRecord record : records) {
            log.info("预约记录: id={}, clinicId={}, date={}, status={}, childName={}, vaccineName={}",
                record.getId(), record.getClinicId(), record.getAppointmentDate(),
                record.getStatus(), record.getChildName(), record.getVaccineName());
        }

        return records.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    private AppointmentVO convertToVO(AppointmentRecord record) {
        AppointmentVO vo = new AppointmentVO();
        BeanUtils.copyProperties(record, vo);
        vo.setStatusText(getStatusText(record.getStatus()));
        return vo;
    }

    private String getStatusText(Integer status) {
        switch (status) {
            case 1: return "待接种";
            case 2: return "已完成";
            case 3: return "已取消";
            case 4: return "已改期";
            case 5: return "已过期";
            default: return "未知";
        }
    }

    @Override
    public void recordPayment(Long staffId, PaymentRecordDTO dto) {
        log.info("=== 收费登记 ===");
        log.info("医护人员ID: {}, 预约ID: {}, 收费金额: {}", staffId, dto.getAppointmentId(), dto.getPaymentAmount());

        // 1. 查询预约记录
        AppointmentRecord appointment = this.getById(dto.getAppointmentId());
        if (appointment == null) {
            throw new BusinessException(ResultCodeEnum.APPOINTMENT_NOT_FOUND);
        }

        // 2. 检查预约状态
        if (appointment.getStatus() != 1) {
            throw new BusinessException(ResultCodeEnum.APPOINTMENT_STATUS_ERROR);
        }

        // 3. 检查是否已收费
        if (appointment.getPaymentStatus() != null && appointment.getPaymentStatus() == 1) {
            throw new BusinessException(ResultCodeEnum.PAYMENT_ALREADY_RECORDED);
        }

        // 4. 获取医护人员信息
        MedicalStaff staff = medicalStaffMapper.selectById(staffId);
        String staffName = staff != null ? staff.getStaffName() : null;

        // 5. 更新收费信息
        appointment.setPaymentStatus(1); // 已收费
        appointment.setPaymentAmount(dto.getPaymentAmount());
        appointment.setPaymentTime(java.time.LocalDateTime.now());
        appointment.setPaymentStaffId(staffId);
        appointment.setPaymentStaffName(staffName);

        if (dto.getRemark() != null && !dto.getRemark().isEmpty()) {
            String currentRemark = appointment.getRemark();
            String newRemark = currentRemark != null ? currentRemark + "; " + dto.getRemark() : dto.getRemark();
            appointment.setRemark(newRemark);
        }

        this.updateById(appointment);

        log.info("收费登记成功: 预约ID={}, 金额={}, 登记人={}", dto.getAppointmentId(), dto.getPaymentAmount(), staffName);
    }
}



