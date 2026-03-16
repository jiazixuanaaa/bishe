package com.vaccine.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vaccine.common.exception.BusinessException;
import com.vaccine.common.result.ResultCodeEnum;
import com.vaccine.mapper.VaccineInfoMapper;
import com.vaccine.model.dto.VaccineDTO;
import com.vaccine.model.entity.VaccineInfo;
import com.vaccine.service.VaccineInfoService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 疫苗信息服务实现
 */
@Service
public class VaccineInfoServiceImpl extends ServiceImpl<VaccineInfoMapper, VaccineInfo> implements VaccineInfoService {

    @Override
    public void addVaccine(VaccineDTO dto) {
        // 检查疫苗编码是否已存在
        LambdaQueryWrapper<VaccineInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(VaccineInfo::getVaccineCode, dto.getVaccineCode());
        if (this.count(wrapper) > 0) {
            throw new BusinessException(ResultCodeEnum.VACCINE_CODE_EXISTS);
        }

        VaccineInfo vaccine = new VaccineInfo();
        BeanUtils.copyProperties(dto, vaccine);
        vaccine.setStatus(1);
        this.save(vaccine);
    }

    @Override
    public void updateVaccine(Long id, VaccineDTO dto) {
        VaccineInfo vaccine = this.getById(id);
        if (vaccine == null) {
            throw new BusinessException(ResultCodeEnum.VACCINE_NOT_FOUND);
        }
        BeanUtils.copyProperties(dto, vaccine);
        this.updateById(vaccine);
    }

    @Override
    public void deleteVaccine(Long id) {
        VaccineInfo vaccine = this.getById(id);
        if (vaccine == null) {
            throw new BusinessException(ResultCodeEnum.VACCINE_NOT_FOUND);
        }
        this.removeById(id);
    }

    @Override
    public List<VaccineInfo> getEnabledVaccines() {
        LambdaQueryWrapper<VaccineInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(VaccineInfo::getStatus, 1)
               .orderByAsc(VaccineInfo::getVaccineType);
        return this.list(wrapper);
    }

    @Override
    public List<VaccineInfo> getVaccinesByType(Integer vaccineType) {
        LambdaQueryWrapper<VaccineInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(VaccineInfo::getVaccineType, vaccineType)
               .eq(VaccineInfo::getStatus, 1);
        return this.list(wrapper);
    }

    @Override
    public Page<VaccineInfo> pageQuery(Integer pageNum, Integer pageSize, String vaccineName, Integer vaccineType) {
        Page<VaccineInfo> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<VaccineInfo> wrapper = new LambdaQueryWrapper<>();
        
        if (vaccineName != null && !vaccineName.isEmpty()) {
            wrapper.like(VaccineInfo::getVaccineName, vaccineName);
        }
        if (vaccineType != null) {
            wrapper.eq(VaccineInfo::getVaccineType, vaccineType);
        }
        
        return this.page(page, wrapper);
    }
}



