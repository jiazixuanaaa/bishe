package com.vaccine.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.vaccine.model.dto.VaccineDTO;
import com.vaccine.model.entity.VaccineInfo;

import java.util.List;

/**
 * 疫苗信息服务接口
 */
public interface VaccineInfoService extends IService<VaccineInfo> {

    /**
     * 添加疫苗
     */
    void addVaccine(VaccineDTO dto);

    /**
     * 更新疫苗信息
     */
    void updateVaccine(Long id, VaccineDTO dto);

    /**
     * 删除疫苗
     */
    void deleteVaccine(Long id);

    /**
     * 获取所有启用的疫苗列表
     */
    List<VaccineInfo> getEnabledVaccines();

    /**
     * 根据疫苗类型查询
     */
    List<VaccineInfo> getVaccinesByType(Integer vaccineType);

    /**
     * 分页查询疫苗
     */
    Page<VaccineInfo> pageQuery(Integer pageNum, Integer pageSize, String vaccineName, Integer vaccineType);
}




