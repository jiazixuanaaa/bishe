package com.vaccine.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vaccine.mapper.VaccinationPlanRuleMapper;
import com.vaccine.model.entity.VaccinationPlanRule;
import com.vaccine.service.VaccinationPlanRuleService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Vaccination Plan Rule Service Implementation
 */
@Service
public class VaccinationPlanRuleServiceImpl extends ServiceImpl<VaccinationPlanRuleMapper, VaccinationPlanRule> implements VaccinationPlanRuleService {

    @Override
    public Page<VaccinationPlanRule> pageQuery(Integer pageNum, Integer pageSize, Long vaccineId, Integer doseNumber) {
        Page<VaccinationPlanRule> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<VaccinationPlanRule> wrapper = new LambdaQueryWrapper<>();

        if (vaccineId != null) {
            wrapper.eq(VaccinationPlanRule::getVaccineId, vaccineId);
        }
        if (doseNumber != null) {
            wrapper.eq(VaccinationPlanRule::getDoseNumber, doseNumber);
        }

        wrapper.orderByAsc(VaccinationPlanRule::getPriority)
               .orderByAsc(VaccinationPlanRule::getDoseNumber);

        return this.page(page, wrapper);
    }

    @Override
    public List<VaccinationPlanRule> getByVaccineId(Long vaccineId) {
        LambdaQueryWrapper<VaccinationPlanRule> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(VaccinationPlanRule::getVaccineId, vaccineId)
               .eq(VaccinationPlanRule::getStatus, 1)
               .orderByAsc(VaccinationPlanRule::getDoseNumber);
        return this.list(wrapper);
    }
}
