package com.vaccine.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.vaccine.model.dto.AppointmentDTO;
import com.vaccine.model.dto.PaymentRecordDTO;
import com.vaccine.model.entity.AppointmentRecord;
import com.vaccine.model.query.AppointmentQuery;
import com.vaccine.model.vo.AppointmentVO;

import java.util.List;

/**
 * 预约服务接口
 */
public interface AppointmentService extends IService<AppointmentRecord> {

    /**
     * 创建预约
     */
    String createAppointment(Long parentId, AppointmentDTO dto);

    /**
     * 取消预约
     */
    void cancelAppointment(Long id, Long parentId, String reason);

    /**
     * 完成接种（更新预约状态）
     */
    void completeAppointment(Long id);

    /**
     * 获取预约详情
     */
    AppointmentVO getAppointmentDetail(Long id);

    /**
     * 查询家长的预约记录
     */
    List<AppointmentVO> getParentAppointments(Long parentId, Integer status);

    /**
     * 分页查询预约记录
     */
    Page<AppointmentVO> pageQuery(AppointmentQuery query);

    /**
     * 医护端查询当日预约列表
     */
    List<AppointmentVO> getTodayAppointments(Long clinicId);

    /**
     * 收费登记（线下收费后在系统中记录）
     * @param staffId 医护人员ID
     * @param dto 收费信息
     */
    void recordPayment(Long staffId, PaymentRecordDTO dto);
}




