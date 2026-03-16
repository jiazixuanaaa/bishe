package com.vaccine.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.vaccine.model.entity.ClinicInfo;

import java.util.List;

/**
 * 门诊信息服务接口
 */
public interface ClinicInfoService extends IService<ClinicInfo> {

    /**
     * 获取所有启用的门诊列表
     */
    List<ClinicInfo> getEnabledClinics();

    /**
     * 根据区域查询门诊
     */
    List<ClinicInfo> getClinicsByArea(String province, String city, String district);

    /**
     * 分页查询门诊
     */
    Page<ClinicInfo> pageQuery(Integer pageNum, Integer pageSize, String clinicName, String city);
}




