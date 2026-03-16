package com.vaccine.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.vaccine.model.entity.VaccinationPlanRule;

import java.util.List;

/**
 * Vaccination Plan Rule Service Interface
 */
public interface VaccinationPlanRuleService extends IService<VaccinationPlanRule> {

    /**
     * Page query for vaccination plan rules
     */
    Page<VaccinationPlanRule> pageQuery(Integer pageNum, Integer pageSize, Long vaccineId, Integer doseNumber);

    /**
     * Get rules by vaccine ID
     */
    List<VaccinationPlanRule> getByVaccineId(Long vaccineId);
}
