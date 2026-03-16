package com.vaccine.task;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.vaccine.mapper.AppointmentRecordMapper;
import com.vaccine.mapper.ChildProfileMapper;
import com.vaccine.mapper.MessageNotificationMapper;
import com.vaccine.mapper.VaccinationRecordMapper;
import com.vaccine.mapper.VaccineInfoMapper;
import com.vaccine.model.entity.AppointmentRecord;
import com.vaccine.model.entity.ChildProfile;
import com.vaccine.model.entity.MessageNotification;
import com.vaccine.model.entity.VaccinationRecord;
import com.vaccine.model.entity.VaccineInfo;
import com.vaccine.service.MessageNotificationService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

/**
 * 预约提醒定时任务
 */
@Slf4j
@Component
public class AppointmentReminderTask {

    @Autowired
    private AppointmentRecordMapper appointmentRecordMapper;

    @Autowired
    private MessageNotificationMapper messageNotificationMapper;

    @Autowired
    private MessageNotificationService messageNotificationService;

    @Autowired
    private VaccinationRecordMapper vaccinationRecordMapper;

    @Autowired
    private VaccineInfoMapper vaccineInfoMapper;

    @Autowired
    private ChildProfileMapper childProfileMapper;

    /**
     * 每小时检查一次，发送前一天提醒
     * 每天早上8点检查明天的预约
     */
    @Scheduled(cron = "0 0 8 * * ?")
    public void sendOneDayReminder() {
        log.info("=== 开始执行前一天预约提醒任务 ===");

        LocalDate tomorrow = LocalDate.now().plusDays(1);

        // 查询明天的待接种预约
        LambdaQueryWrapper<AppointmentRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AppointmentRecord::getAppointmentDate, tomorrow)
               .eq(AppointmentRecord::getStatus, 1); // 待接种状态

        List<AppointmentRecord> appointments = appointmentRecordMapper.selectList(wrapper);
        log.info("找到 {} 条明日预约记录", appointments.size());

        for (AppointmentRecord appointment : appointments) {
            // 检查是否已发送过前一天提醒
            if (!hasReminder(appointment.getId(), "one_day")) {
                messageNotificationService.createVaccinationReminder(
                        appointment.getParentId(),
                        appointment.getId(),
                        appointment.getChildName(),
                        appointment.getVaccineName(),
                        appointment.getClinicName(),
                        appointment.getAppointmentDate().toString(),
                        appointment.getTimeSlot(),
                        "one_day"
                );
            }
        }

        log.info("=== 前一天预约提醒任务执行完成 ===");
    }

    /**
     * 每小时检查一次，发送前3小时提醒
     */
    @Scheduled(cron = "0 0 * * * ?")
    public void sendThreeHoursReminder() {
        log.info("=== 开始执行前3小时预约提醒任务 ===");

        LocalDate today = LocalDate.now();
        LocalTime now = LocalTime.now();

        // 查询今天的待接种预约
        LambdaQueryWrapper<AppointmentRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AppointmentRecord::getAppointmentDate, today)
               .eq(AppointmentRecord::getStatus, 1);

        List<AppointmentRecord> appointments = appointmentRecordMapper.selectList(wrapper);
        log.info("找到 {} 条今日预约记录", appointments.size());

        for (AppointmentRecord appointment : appointments) {
            // 解析时间段的开始时间
            String timeSlot = appointment.getTimeSlot();
            if (timeSlot != null && timeSlot.contains("-")) {
                String startTimeStr = timeSlot.split("-")[0].trim();
                try {
                    LocalTime appointmentTime = LocalTime.parse(startTimeStr);
                    // 计算与当前时间的差距（小时）
                    long hoursUntil = java.time.Duration.between(now, appointmentTime).toHours();

                    // 如果距离预约时间还有2-4小时，发送提醒
                    if (hoursUntil >= 2 && hoursUntil <= 4) {
                        if (!hasReminder(appointment.getId(), "three_hours")) {
                            messageNotificationService.createVaccinationReminder(
                                    appointment.getParentId(),
                                    appointment.getId(),
                                    appointment.getChildName(),
                                    appointment.getVaccineName(),
                                    appointment.getClinicName(),
                                    appointment.getAppointmentDate().toString(),
                                    appointment.getTimeSlot(),
                                    "three_hours"
                            );
                        }
                    }
                } catch (Exception e) {
                    log.error("解析时间段失败: {}", timeSlot, e);
                }
            }
        }

        log.info("=== 前3小时预约提醒任务执行完成 ===");
    }

    /**
     * 每分钟检查过期预约，更新状态为已过期
     * 一旦过了预约时间段的结束时间，立即标记为逾期并发送逾期通知
     */
    @Scheduled(cron = "0 * * * * ?")
    public void updateExpiredAppointments() {
        LocalDate today = LocalDate.now();
        LocalTime now = LocalTime.now();

        // 1. 查询今天之前的待接种预约（这些肯定已逾期）
        LambdaQueryWrapper<AppointmentRecord> pastWrapper = new LambdaQueryWrapper<>();
        pastWrapper.lt(AppointmentRecord::getAppointmentDate, today)
                   .eq(AppointmentRecord::getStatus, 1);

        List<AppointmentRecord> pastAppointments = appointmentRecordMapper.selectList(pastWrapper);
        for (AppointmentRecord appointment : pastAppointments) {
            appointment.setStatus(5); // 5-已过期
            appointmentRecordMapper.updateById(appointment);

            // 发送逾期提醒消息
            if (!hasOverdueReminder(appointment.getId())) {
                messageNotificationService.createOverdueReminder(
                        appointment.getParentId(),
                        appointment.getId(),
                        appointment.getChildName(),
                        appointment.getVaccineName(),
                        appointment.getAppointmentDate().toString()
                );
            }
            log.info("预约 {} 已标记为过期（过期日期）", appointment.getId());
        }

        // 2. 查询今天的待接种预约，检查是否已过预约时间
        LambdaQueryWrapper<AppointmentRecord> todayWrapper = new LambdaQueryWrapper<>();
        todayWrapper.eq(AppointmentRecord::getAppointmentDate, today)
                    .eq(AppointmentRecord::getStatus, 1);

        List<AppointmentRecord> todayAppointments = appointmentRecordMapper.selectList(todayWrapper);
        for (AppointmentRecord appointment : todayAppointments) {
            String timeSlot = appointment.getTimeSlot();
            if (timeSlot != null && timeSlot.contains("-")) {
                try {
                    // 解析时间段的结束时间
                    String endTimeStr = timeSlot.split("-")[1].trim();
                    LocalTime endTime = LocalTime.parse(endTimeStr);

                    // 如果当前时间已过预约结束时间，标记为逾期
                    if (now.isAfter(endTime)) {
                        appointment.setStatus(5); // 5-已过期
                        appointmentRecordMapper.updateById(appointment);

                        // 发送逾期提醒消息
                        if (!hasOverdueReminder(appointment.getId())) {
                            messageNotificationService.createOverdueReminder(
                                    appointment.getParentId(),
                                    appointment.getId(),
                                    appointment.getChildName(),
                                    appointment.getVaccineName(),
                                    appointment.getAppointmentDate().toString()
                            );
                        }
                        log.info("预约 {} 已标记为过期（过期时间点: {}）", appointment.getId(), endTimeStr);
                    }
                } catch (Exception e) {
                    log.error("解析时间段失败: {}", timeSlot, e);
                }
            }
        }
    }

    /**
     * 检查是否已发送过逾期提醒
     */
    private boolean hasOverdueReminder(Long appointmentId) {
        LambdaQueryWrapper<MessageNotification> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MessageNotification::getRelatedId, appointmentId)
               .eq(MessageNotification::getRelatedType, "appointment")
               .like(MessageNotification::getTitle, "逾期");
        return messageNotificationMapper.selectCount(wrapper) > 0;
    }

    /**
     * 检查是否已发送过该类型的提醒
     */
    private boolean hasReminder(Long appointmentId, String reminderType) {
        LambdaQueryWrapper<MessageNotification> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MessageNotification::getRelatedId, appointmentId)
               .eq(MessageNotification::getRelatedType, "appointment")
               .eq(MessageNotification::getMessageType, 1);

        if ("one_day".equals(reminderType)) {
            wrapper.like(MessageNotification::getTitle, "明日预约");
        } else if ("three_hours".equals(reminderType)) {
            wrapper.like(MessageNotification::getTitle, "即将接种");
        }

        return messageNotificationMapper.selectCount(wrapper) > 0;
    }

    /**
     * 每天早上8点检查下一针接种提醒
     * 提前7天、3天、1天、当天发送提醒
     */
    @Scheduled(cron = "0 0 8 * * ?")
    public void sendNextDoseReminder() {
        log.info("=== 开始执行下一针接种提醒任务 ===");

        LocalDate today = LocalDate.now();
        LocalDate sevenDaysLater = today.plusDays(7);
        LocalDate threeDaysLater = today.plusDays(3);
        LocalDate oneDayLater = today.plusDays(1);

        // 查询所有有下一针日期的接种记录
        LambdaQueryWrapper<VaccinationRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.isNotNull(VaccinationRecord::getNextDoseDate)
               .ge(VaccinationRecord::getNextDoseDate, today); // 只查询未过期的

        List<VaccinationRecord> records = vaccinationRecordMapper.selectList(wrapper);
        log.info("找到 {} 条有下一针日期的接种记录", records.size());

        for (VaccinationRecord record : records) {
            LocalDate nextDoseDate = record.getNextDoseDate();

            // 获取儿童信息
            ChildProfile child = childProfileMapper.selectById(record.getChildId());
            if (child == null) {
                log.warn("未找到儿童信息: childId={}", record.getChildId());
                continue;
            }

            // 获取疫苗信息
            VaccineInfo vaccine = vaccineInfoMapper.selectById(record.getVaccineId());
            if (vaccine == null) {
                log.warn("未找到疫苗信息: vaccineId={}", record.getVaccineId());
                continue;
            }

            String childName = child.getChildName();
            String vaccineName = vaccine.getVaccineName();
            Integer currentDose = record.getDoseNumber();
            Integer totalDose = vaccine.getDoseCount();
            Long parentId = child.getParentId();

            // 根据距离下一针的天数发送不同类型的提醒
            if (nextDoseDate.equals(today)) {
                // 当天提醒
                if (!hasNextDoseReminder(record.getId(), "today")) {
                    messageNotificationService.createNextDoseReminder(
                            parentId, record.getId(), childName, vaccineName,
                            currentDose, totalDose, nextDoseDate.toString(), "today"
                    );
                    log.info("发送当天下一针提醒: childName={}, vaccineName={}", childName, vaccineName);
                }
            } else if (nextDoseDate.equals(oneDayLater)) {
                // 提前1天提醒
                if (!hasNextDoseReminder(record.getId(), "one_day")) {
                    messageNotificationService.createNextDoseReminder(
                            parentId, record.getId(), childName, vaccineName,
                            currentDose, totalDose, nextDoseDate.toString(), "one_day"
                    );
                    log.info("发送提前1天下一针提醒: childName={}, vaccineName={}", childName, vaccineName);
                }
            } else if (nextDoseDate.equals(threeDaysLater)) {
                // 提前3天提醒
                if (!hasNextDoseReminder(record.getId(), "three_days")) {
                    messageNotificationService.createNextDoseReminder(
                            parentId, record.getId(), childName, vaccineName,
                            currentDose, totalDose, nextDoseDate.toString(), "three_days"
                    );
                    log.info("发送提前3天下一针提醒: childName={}, vaccineName={}", childName, vaccineName);
                }
            } else if (nextDoseDate.equals(sevenDaysLater)) {
                // 提前7天提醒
                if (!hasNextDoseReminder(record.getId(), "seven_days")) {
                    messageNotificationService.createNextDoseReminder(
                            parentId, record.getId(), childName, vaccineName,
                            currentDose, totalDose, nextDoseDate.toString(), "seven_days"
                    );
                    log.info("发送提前7天下一针提醒: childName={}, vaccineName={}", childName, vaccineName);
                }
            }
        }

        log.info("=== 下一针接种提醒任务执行完成 ===");
    }

    /**
     * 检查是否已发送过下一针提醒
     */
    private boolean hasNextDoseReminder(Long recordId, String reminderType) {
        LambdaQueryWrapper<MessageNotification> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MessageNotification::getRelatedId, recordId)
               .eq(MessageNotification::getRelatedType, "vaccination_record")
               .eq(MessageNotification::getMessageType, 1);

        if ("seven_days".equals(reminderType)) {
            wrapper.like(MessageNotification::getTitle, "7天后");
        } else if ("three_days".equals(reminderType)) {
            wrapper.like(MessageNotification::getTitle, "3天后");
        } else if ("one_day".equals(reminderType)) {
            wrapper.like(MessageNotification::getTitle, "明天");
        } else if ("today".equals(reminderType)) {
            wrapper.like(MessageNotification::getTitle, "今天");
        }

        return messageNotificationMapper.selectCount(wrapper) > 0;
    }
}
