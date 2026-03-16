package com.vaccine.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.vaccine.mapper.ChildProfileMapper;
import com.vaccine.mapper.VaccinationPlanRuleMapper;
import com.vaccine.mapper.VaccinationRecordMapper;
import com.vaccine.mapper.VaccineInfoMapper;
import com.vaccine.model.entity.ChildProfile;
import com.vaccine.model.entity.VaccinationPlanRule;
import com.vaccine.model.entity.VaccinationRecord;
import com.vaccine.model.entity.VaccineInfo;
import com.vaccine.model.vo.VaccinationPlanVO;
import com.vaccine.service.VaccinationPlanService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.Period;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 接种计划服务实现
 */
@Service
public class VaccinationPlanServiceImpl implements VaccinationPlanService {

    @Autowired
    private ChildProfileMapper childProfileMapper;

    @Autowired
    private VaccinationPlanRuleMapper vaccinationPlanRuleMapper;

    @Autowired
    private VaccinationRecordMapper vaccinationRecordMapper;

    @Autowired
    private VaccineInfoMapper vaccineInfoMapper;

    @Override
    public List<VaccinationPlanVO> generatePlan(Long childId) {
        // 获取儿童信息
        ChildProfile child = childProfileMapper.selectById(childId);
        if (child == null || child.getBirthDate() == null) {
            return new ArrayList<>();
        }

        // 计算儿童当前月龄
        int currentAgeInMonths = calculateAgeInMonths(child.getBirthDate());

        // 获取所有启用的接种规则
        LambdaQueryWrapper<VaccinationPlanRule> ruleWrapper = new LambdaQueryWrapper<>();
        ruleWrapper.eq(VaccinationPlanRule::getStatus, 1)
                   .orderByAsc(VaccinationPlanRule::getPriority);
        List<VaccinationPlanRule> rules = vaccinationPlanRuleMapper.selectList(ruleWrapper);

        // 获取该儿童的接种记录
        LambdaQueryWrapper<VaccinationRecord> recordWrapper = new LambdaQueryWrapper<>();
        recordWrapper.eq(VaccinationRecord::getChildId, childId);
        List<VaccinationRecord> records = vaccinationRecordMapper.selectList(recordWrapper);

        // 构建每个疫苗已接种的最大剂次映射
        Map<Long, Integer> vaccineMaxDoseMap = new HashMap<>();
        for (VaccinationRecord record : records) {
            Long vaccineId = record.getVaccineId();
            Integer doseNumber = record.getDoseNumber();
            if (doseNumber != null) {
                vaccineMaxDoseMap.merge(vaccineId, doseNumber, Math::max);
            }
        }

        // 构建接种计划
        List<VaccinationPlanVO> planList = new ArrayList<>();
        for (VaccinationPlanRule rule : rules) {
            // 获取疫苗信息
            VaccineInfo vaccine = vaccineInfoMapper.selectById(rule.getVaccineId());
            if (vaccine == null || vaccine.getStatus() == 0) {
                continue;
            }

            // 计算该剂次推荐接种的月龄
            int targetAgeInMonths = convertToMonths(rule.getAgeType(), rule.getAgeValue());

            // 【核心过滤逻辑】同时满足两个条件：
            // 1. 儿童当前月龄 >= 疫苗起始适用月龄（例如：0个月可以打0-6个月的疫苗）
            // 2. 儿童当前月龄 >= 该剂次推荐接种月龄（例如：0个月不能打推荐1个月接种的第二针）
            if (currentAgeInMonths < vaccine.getSuitableAgeStart()) {
                continue;  // 儿童还没到这个疫苗的适用年龄
            }
            if (currentAgeInMonths < targetAgeInMonths) {
                continue;  // 儿童还没到这一剂的推荐接种月龄
            }

            // 检查是否已接种该剂次
            boolean isVaccinated = records.stream()
                    .anyMatch(r -> r.getVaccineId().equals(rule.getVaccineId())
                            && r.getDoseNumber() != null
                            && r.getDoseNumber().equals(rule.getDoseNumber()));

            // 跳过已接种的疫苗，不再显示在计划列表中
            if (isVaccinated) {
                continue;
            }

            // 【新增】检查前置剂次是否已完成
            // 如果当前剂次 > 1，必须前一剂次已接种才能显示
            Integer currentDose = rule.getDoseNumber();
            if (currentDose != null && currentDose > 1) {
                Integer maxVaccinatedDose = vaccineMaxDoseMap.get(rule.getVaccineId());
                // 如果该疫苗从未接种，或者已接种的最大剂次 < 当前剂次-1，则不显示
                if (maxVaccinatedDose == null || maxVaccinatedDose < currentDose - 1) {
                    continue;
                }
            }

            // 构建计划VO
            VaccinationPlanVO planVO = new VaccinationPlanVO();
            planVO.setVaccineId(vaccine.getId());
            planVO.setVaccineName(vaccine.getVaccineName());
            planVO.setVaccineType(vaccine.getVaccineType());
            planVO.setDoseNumber(rule.getDoseNumber());
            planVO.setMinAge(targetAgeInMonths);
            planVO.setMaxAge(targetAgeInMonths + 3); // 允许延后3个月
            planVO.setIntervalDays(vaccine.getIntervalDays());
            planVO.setDescription(rule.getDescription());
            planVO.setPrice(vaccine.getPrice());

            // 设置状态：0-未接种
            planVO.setStatus(0);

            planList.add(planVO);
        }

        return planList;
    }

    @Override
    public List<VaccinationPlanVO> getChildPlan(Long childId) {
        return generatePlan(childId);
    }

    @Override
    public Map<Long, List<VaccinationPlanVO>> getParentChildrenPlans(Long parentId) {
        Map<Long, List<VaccinationPlanVO>> result = new HashMap<>();

        // 获取该家长的所有儿童
        LambdaQueryWrapper<ChildProfile> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ChildProfile::getParentId, parentId);
        List<ChildProfile> children = childProfileMapper.selectList(wrapper);

        if (children == null || children.isEmpty()) {
            return result;
        }

        // 为每个儿童获取接种计划
        for (ChildProfile child : children) {
            List<VaccinationPlanVO> plans = getChildPlan(child.getId());
            result.put(child.getId(), plans);
        }

        return result;
    }

    @Override
    public List<VaccinationPlanVO> getUpcomingPlans(Long childId, Integer days) {
        List<VaccinationPlanVO> allPlans = getChildPlan(childId);

        // 获取儿童信息
        ChildProfile child = childProfileMapper.selectById(childId);
        if (child == null) {
            return new ArrayList<>();
        }

        int currentAgeInMonths = calculateAgeInMonths(child.getBirthDate());
        LocalDate birthDate = child.getBirthDate();
        LocalDate now = LocalDate.now();

        // 筛选即将到期的计划（未接种且在月龄范围内的）
        List<VaccinationPlanVO> upcomingPlans = allPlans.stream()
                .filter(plan -> plan.getStatus() == 0) // 未接种
                .filter(plan -> currentAgeInMonths >= plan.getMinAge()
                        && currentAgeInMonths <= plan.getMaxAge())
                .collect(Collectors.toList());

        // 为每个计划设置计划接种日期
        for (VaccinationPlanVO plan : upcomingPlans) {
            // 计划接种日期 = 出生日期 + 最小接种月龄
            LocalDate plannedDate = birthDate.plusMonths(plan.getMinAge());
            plan.setPlannedDate(plannedDate);
        }

        // 按照紧急程度排序：
        // 1. 已逾期的优先（计划日期 < 今天）
        // 2. 按计划接种日期从近到远排序
        upcomingPlans.sort((p1, p2) -> {
            LocalDate date1 = p1.getPlannedDate();
            LocalDate date2 = p2.getPlannedDate();

            if (date1 == null && date2 == null) return 0;
            if (date1 == null) return 1;
            if (date2 == null) return -1;

            // 按日期从近到远排序（越早的越靠前）
            return date1.compareTo(date2);
        });

        return upcomingPlans;
    }

    /**
     * 计算儿童月龄
     */
    private int calculateAgeInMonths(LocalDate birthDate) {
        LocalDate now = LocalDate.now();
        Period period = Period.between(birthDate, now);
        return period.getYears() * 12 + period.getMonths();
    }

    /**
     * 将年龄类型和值转换为月数
     */
    private int convertToMonths(Integer ageType, Integer ageValue) {
        switch (ageType) {
            case 1: // 天
                return ageValue / 30;
            case 2: // 月
                return ageValue;
            case 3: // 年
                return ageValue * 12;
            default:
                return 0;
        }
    }
}

