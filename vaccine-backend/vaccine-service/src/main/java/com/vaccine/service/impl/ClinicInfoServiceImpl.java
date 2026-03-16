package com.vaccine.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vaccine.mapper.ClinicInfoMapper;
import com.vaccine.model.entity.ClinicInfo;
import com.vaccine.service.ClinicInfoService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 门诊信息服务实现
 */
@Service
public class ClinicInfoServiceImpl extends ServiceImpl<ClinicInfoMapper, ClinicInfo> implements ClinicInfoService {

    @Override
    public List<ClinicInfo> getEnabledClinics() {
        LambdaQueryWrapper<ClinicInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ClinicInfo::getStatus, 1)
               .orderByAsc(ClinicInfo::getProvince, ClinicInfo::getCity);
        return this.list(wrapper);
    }

    @Override
    public List<ClinicInfo> getClinicsByArea(String province, String city, String district) {
        LambdaQueryWrapper<ClinicInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ClinicInfo::getStatus, 1);
        
        if (province != null && !province.isEmpty()) {
            wrapper.eq(ClinicInfo::getProvince, province);
        }
        if (city != null && !city.isEmpty()) {
            wrapper.eq(ClinicInfo::getCity, city);
        }
        if (district != null && !district.isEmpty()) {
            wrapper.eq(ClinicInfo::getDistrict, district);
        }
        
        return this.list(wrapper);
    }

    @Override
    public Page<ClinicInfo> pageQuery(Integer pageNum, Integer pageSize, String clinicName, String city) {
        Page<ClinicInfo> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<ClinicInfo> wrapper = new LambdaQueryWrapper<>();
        
        if (clinicName != null && !clinicName.isEmpty()) {
            wrapper.like(ClinicInfo::getClinicName, clinicName);
        }
        if (city != null && !city.isEmpty()) {
            wrapper.eq(ClinicInfo::getCity, city);
        }
        
        return this.page(page, wrapper);
    }
}



