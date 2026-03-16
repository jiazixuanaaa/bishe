package com.vaccine.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.vaccine.common.exception.BusinessException;
import com.vaccine.mapper.*;
import com.vaccine.model.entity.*;
import com.vaccine.model.vo.PlanTemplateItemVO;
import com.vaccine.model.vo.PlanTemplateVO;
import com.vaccine.service.PlanTemplateService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 方案模板服务实现
 */
@Slf4j
@Service
public class PlanTemplateServiceImpl implements PlanTemplateService {

    @Autowired
    private PlanTemplateMapper planTemplateMapper;

    @Autowired
    private PlanTemplateItemMapper planTemplateItemMapper;

    @Autowired
    private ChildProfileMapper childProfileMapper;

    @Autowired
    private VaccinationPlanMapper vaccinationPlanMapper;

    @Autowired
    private VaccinationPlanItemMapper vaccinationPlanItemMapper;

    @Autowired
    private VaccinationPlanRuleMapper vaccinationPlanRuleMapper;

    @Autowired
    private VaccineInfoMapper vaccineInfoMapper;

    @Autowired
    private VaccinationRecordMapper vaccinationRecordMapper;

    @Override
    public List<PlanTemplateVO> getAllTemplates() {
        // 查询所有启用的方案模板
        LambdaQueryWrapper<PlanTemplate> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PlanTemplate::getStatus, 1)
               .eq(PlanTemplate::getDeleted, 0)
               .orderByAsc(PlanTemplate::getSortOrder);

        List<PlanTemplate> templates = planTemplateMapper.selectList(wrapper);

        // 转换为VO
        return templates.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    @Override
    public PlanTemplateVO getTemplateDetail(Long templateId) {
        PlanTemplate template = planTemplateMapper.selectById(templateId);
        if (template == null || template.getDeleted() == 1) {
            throw new BusinessException("方案模板不存在");
        }

        PlanTemplateVO vo = convertToVO(template);

        // 查询方案详情
        LambdaQueryWrapper<PlanTemplateItem> itemWrapper = new LambdaQueryWrapper<>();
        itemWrapper.eq(PlanTemplateItem::getTemplateId, templateId)
                   .orderByAsc(PlanTemplateItem::getSortOrder);

        List<PlanTemplateItem> items = planTemplateItemMapper.selectList(itemWrapper);
        vo.setItems(items.stream().map(this::convertItemToVO).collect(Collectors.toList()));

        return vo;
    }

    @Override
    public PlanTemplateVO getTemplateByCode(String templateCode) {
        LambdaQueryWrapper<PlanTemplate> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PlanTemplate::getTemplateCode, templateCode)
               .eq(PlanTemplate::getStatus, 1)
               .eq(PlanTemplate::getDeleted, 0);

        PlanTemplate template = planTemplateMapper.selectOne(wrapper);
        if (template == null) {
            throw new BusinessException("方案模板不存在");
        }

        return getTemplateDetail(template.getId());
    }

    /**
     * 转换为VO
     */
    private PlanTemplateVO convertToVO(PlanTemplate template) {
        PlanTemplateVO vo = new PlanTemplateVO();
        vo.setId(template.getId());
        vo.setTemplateCode(template.getTemplateCode());
        vo.setTemplateName(template.getTemplateName());
        vo.setTargetAudience(template.getTargetAudience());
        vo.setDescription(template.getDescription());
        vo.setTotalShotsMin(template.getTotalShotsMin());
        vo.setTotalShotsMax(template.getTotalShotsMax());
        vo.setPriceMin(template.getPriceMin());
        vo.setPriceMax(template.getPriceMax());
        vo.setRecommendLevel(template.getRecommendLevel());
        vo.setIcon(template.getIcon());
        vo.setColor(template.getColor());

        // 生成显示文本
        vo.setShotsText(template.getTotalShotsMin() + "-" + template.getTotalShotsMax() + "针");
        vo.setPriceText("¥" + template.getPriceMin().intValue() + "-" + template.getPriceMax().intValue());

        vo.setItems(new ArrayList<>());
        return vo;
    }

    /**
     * 转换详情为VO
     */
    private PlanTemplateItemVO convertItemToVO(PlanTemplateItem item) {
        PlanTemplateItemVO vo = new PlanTemplateItemVO();
        vo.setId(item.getId());
        vo.setCategory(item.getCategory());
        vo.setStrategy(item.getStrategy());
        vo.setIsRequired(item.getIsRequired() == 1);
        vo.setVaccineIds(item.getVaccineIds());
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public VaccinationPlan applyTemplateToChild(Long childId, String templateCode) {
        // 1. 获取儿童信息
        ChildProfile child = childProfileMapper.selectById(childId);
        if (child == null) {
            throw new BusinessException("儿童不存在");
        }
        if (child.getBirthDate() == null) {
            throw new BusinessException("儿童出生日期未设置");
        }

        // 2. 获取方案模板
        PlanTemplateVO template = getTemplateByCode(templateCode);
        if (template == null) {
            throw new BusinessException("方案模板不存在");
        }

        // 3. 检查是否已购买过该方案（已支付或已完成状态）
        LambdaQueryWrapper<VaccinationPlan> checkWrapper = new LambdaQueryWrapper<>();
        checkWrapper.eq(VaccinationPlan::getChildId, childId)
                   .eq(VaccinationPlan::getTemplateCode, templateCode)
                   .in(VaccinationPlan::getStatus, 1, 3) // 已支付或已完成
                   .eq(VaccinationPlan::getDeleted, 0);
        Long count = vaccinationPlanMapper.selectCount(checkWrapper);
        if (count > 0) {
            throw new BusinessException("该儿童已购买过此方案，不可重复购买");
        }

        // 4. 删除儿童现有的待支付计划（如果有）
        LambdaQueryWrapper<VaccinationPlan> existPlanWrapper = new LambdaQueryWrapper<>();
        existPlanWrapper.eq(VaccinationPlan::getChildId, childId)
                       .eq(VaccinationPlan::getStatus, 0) // 只删除待支付的
                       .eq(VaccinationPlan::getDeleted, 0);
        List<VaccinationPlan> existingPlans = vaccinationPlanMapper.selectList(existPlanWrapper);
        for (VaccinationPlan existPlan : existingPlans) {
            // 删除计划项
            LambdaQueryWrapper<VaccinationPlanItem> itemWrapper = new LambdaQueryWrapper<>();
            itemWrapper.eq(VaccinationPlanItem::getPlanId, existPlan.getId());
            vaccinationPlanItemMapper.delete(itemWrapper);
            // 删除计划
            vaccinationPlanMapper.deleteById(existPlan.getId());
        }

        // 5. 创建新的接种计划
        VaccinationPlan plan = new VaccinationPlan();
        plan.setPlanNo(generatePlanNo());
        plan.setChildId(childId);
        plan.setParentId(child.getParentId());
        plan.setPlanName(template.getTemplateName());
        plan.setTemplateCode(templateCode); // 保存模板编码
        plan.setBasePrice(BigDecimal.ZERO);
        plan.setVaccinePrice(BigDecimal.ZERO);
        plan.setTotalPrice(BigDecimal.ZERO);
        plan.setTotalVaccines(0);
        plan.setCompletedVaccines(0);
        plan.setStatus(0); // 待支付
        plan.setRemark("根据方案模板【" + template.getTemplateName() + "】生成");
        plan.setCreateTime(LocalDateTime.now());
        plan.setUpdateTime(LocalDateTime.now());
        plan.setDeleted(0);
        vaccinationPlanMapper.insert(plan);

        // 5. 解析模板中的疫苗，生成接种计划项
        List<VaccinationPlanItem> planItems = new ArrayList<>();
        BigDecimal totalVaccinePrice = BigDecimal.ZERO;
        int totalVaccines = 0;
        int sortOrder = 1;

        // 获取所有接种规则
        LambdaQueryWrapper<VaccinationPlanRule> ruleWrapper = new LambdaQueryWrapper<>();
        ruleWrapper.eq(VaccinationPlanRule::getStatus, 1);
        List<VaccinationPlanRule> allRules = vaccinationPlanRuleMapper.selectList(ruleWrapper);
        Map<String, VaccinationPlanRule> ruleMap = new HashMap<>();
        for (VaccinationPlanRule rule : allRules) {
            // key: vaccineId_doseNumber
            ruleMap.put(rule.getVaccineId() + "_" + rule.getDoseNumber(), rule);
        }

        // 遍历模板中的每个策略项
        for (PlanTemplateItemVO templateItem : template.getItems()) {
            String vaccineIdsStr = templateItem.getVaccineIds();
            if (vaccineIdsStr == null || vaccineIdsStr.isEmpty()) {
                continue;
            }

            // 解析疫苗ID列表
            String[] vaccineIdArray = vaccineIdsStr.split(",");
            for (String vaccineIdStr : vaccineIdArray) {
                Long vaccineId;
                try {
                    vaccineId = Long.parseLong(vaccineIdStr.trim());
                } catch (NumberFormatException e) {
                    continue;
                }

                // 获取疫苗信息
                VaccineInfo vaccine = vaccineInfoMapper.selectById(vaccineId);
                if (vaccine == null || vaccine.getStatus() == 0) {
                    continue;
                }

                // 获取该疫苗的接种规则，生成每个剂次的计划
                int doseCount = vaccine.getDoseCount() != null ? vaccine.getDoseCount() : 1;
                for (int doseNum = 1; doseNum <= doseCount; doseNum++) {
                    VaccinationPlanRule rule = ruleMap.get(vaccineId + "_" + doseNum);

                    VaccinationPlanItem planItem = new VaccinationPlanItem();
                    planItem.setPlanId(plan.getId());
                    planItem.setVaccineId(vaccineId);
                    planItem.setVaccineName(vaccine.getVaccineName());
                    planItem.setVaccineType(vaccine.getVaccineType());
                    planItem.setDoseNumber(doseNum);

                    // 计算建议接种月龄和日期
                    int suggestedMonth = 0;
                    if (rule != null) {
                        suggestedMonth = convertToMonths(rule.getAgeType(), rule.getAgeValue());
                    } else if (vaccine.getSuitableAgeStart() != null) {
                        // 如果没有规则，使用疫苗的建议起始月龄
                        suggestedMonth = vaccine.getSuitableAgeStart() + (doseNum - 1) *
                            (vaccine.getIntervalDays() != null ? vaccine.getIntervalDays() / 30 : 1);
                    }
                    planItem.setSuggestedMonth(suggestedMonth);

                    // 根据出生日期计算建议接种日期
                    LocalDate suggestedDate = child.getBirthDate().plusMonths(suggestedMonth);
                    planItem.setSuggestedDate(suggestedDate);

                    // 设置价格（一类疫苗免费，二类疫苗有价格）
                    BigDecimal price = vaccine.getVaccineType() == 1 ? BigDecimal.ZERO :
                        (vaccine.getPrice() != null ? vaccine.getPrice() : BigDecimal.ZERO);
                    planItem.setVaccinePrice(price);
                    totalVaccinePrice = totalVaccinePrice.add(price);

                    planItem.setStatus(0); // 待接种
                    planItem.setSortOrder(sortOrder++);
                    planItem.setCreateTime(LocalDateTime.now());
                    planItem.setUpdateTime(LocalDateTime.now());

                    vaccinationPlanItemMapper.insert(planItem);
                    planItems.add(planItem);
                    totalVaccines++;
                }
            }
        }

        // 6. 更新计划的统计信息
        plan.setTotalVaccines(totalVaccines);
        plan.setVaccinePrice(totalVaccinePrice);
        plan.setTotalPrice(totalVaccinePrice);
        plan.setUpdateTime(LocalDateTime.now());
        vaccinationPlanMapper.updateById(plan);

        // 7. 同步已接种的疫苗记录到计划项
        syncExistingVaccinationRecords(plan.getId(), childId);

        return plan;
    }

    /**
     * 同步已接种的疫苗记录到计划项
     * 当用户购买方案时，如果之前已经接种过某些疫苗，需要将这些记录同步到计划项中
     */
    private void syncExistingVaccinationRecords(Long planId, Long childId) {
        log.info("=== 同步已接种记录到计划项 ===");
        log.info("planId: {}, childId: {}", planId, childId);

        // 1. 查询该儿童的所有接种记录
        LambdaQueryWrapper<VaccinationRecord> recordWrapper = new LambdaQueryWrapper<>();
        recordWrapper.eq(VaccinationRecord::getChildId, childId);
        List<VaccinationRecord> records = vaccinationRecordMapper.selectList(recordWrapper);

        if (records.isEmpty()) {
            log.info("该儿童没有接种记录，无需同步");
            return;
        }

        log.info("找到 {} 条接种记录", records.size());

        // 2. 查询该计划的所有计划项
        LambdaQueryWrapper<VaccinationPlanItem> itemWrapper = new LambdaQueryWrapper<>();
        itemWrapper.eq(VaccinationPlanItem::getPlanId, planId);
        List<VaccinationPlanItem> planItems = vaccinationPlanItemMapper.selectList(itemWrapper);

        int syncedCount = 0;

        // 3. 遍历接种记录，匹配计划项并更新状态
        for (VaccinationRecord record : records) {
            // 查找匹配的计划项
            VaccinationPlanItem matchedItem = planItems.stream()
                .filter(item ->
                    item.getVaccineId().equals(record.getVaccineId()) &&
                    item.getDoseNumber().equals(record.getDoseNumber()) &&
                    item.getStatus() == 0  // 只更新待接种状态的
                )
                .findFirst()
                .orElse(null);

            if (matchedItem != null) {
                log.info("匹配到计划项: itemId={}, vaccineId={}, doseNumber={}",
                    matchedItem.getId(), matchedItem.getVaccineId(), matchedItem.getDoseNumber());

                // 更新计划项状态为已接种
                matchedItem.setStatus(1);
                matchedItem.setVaccinatedDate(record.getVaccinationDate());
                matchedItem.setVaccinationRecordId(record.getId());
                matchedItem.setUpdateTime(LocalDateTime.now());
                vaccinationPlanItemMapper.updateById(matchedItem);

                syncedCount++;
            }
        }

        log.info("成功同步 {} 条接种记录到计划项", syncedCount);

        // 4. 更新计划的已完成数量
        if (syncedCount > 0) {
            VaccinationPlan plan = vaccinationPlanMapper.selectById(planId);
            if (plan != null) {
                plan.setCompletedVaccines(syncedCount);
                plan.setUpdateTime(LocalDateTime.now());
                vaccinationPlanMapper.updateById(plan);
                log.info("更新计划已完成数量: planId={}, completedVaccines={}", planId, syncedCount);
            }
        }
    }

    @Override
    public List<VaccinationPlan> getChildrenPurchasedPlans(Long parentId) {
        // 获取家长所有儿童的已购买方案（已支付或已完成）
        LambdaQueryWrapper<VaccinationPlan> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(VaccinationPlan::getParentId, parentId)
               .in(VaccinationPlan::getStatus, 1, 3) // 已支付或已完成
               .eq(VaccinationPlan::getDeleted, 0)
               .orderByDesc(VaccinationPlan::getCreateTime);
        return vaccinationPlanMapper.selectList(wrapper);
    }

    @Override
    public List<Map<String, Object>> getChildrenPurchasedPlansWithChildren(Long parentId) {
        // 1. 获取家长的所有儿童
        LambdaQueryWrapper<ChildProfile> childWrapper = new LambdaQueryWrapper<>();
        childWrapper.eq(ChildProfile::getParentId, parentId)
                   .eq(ChildProfile::getDeleted, 0);
        List<ChildProfile> children = childProfileMapper.selectList(childWrapper);

        List<Map<String, Object>> result = new ArrayList<>();

        for (ChildProfile child : children) {
            Map<String, Object> childData = new HashMap<>();

            // 构建儿童信息
            Map<String, Object> childInfo = new HashMap<>();
            childInfo.put("id", child.getId());
            childInfo.put("childName", child.getChildName());
            childInfo.put("gender", child.getGender());
            childInfo.put("birthDate", child.getBirthDate());

            // 计算月龄
            if (child.getBirthDate() != null) {
                long months = java.time.temporal.ChronoUnit.MONTHS.between(
                    child.getBirthDate().atStartOfDay(),
                    LocalDateTime.now()
                );
                childInfo.put("ageInMonths", (int) months);
            } else {
                childInfo.put("ageInMonths", 0);
            }

            childData.put("child", childInfo);

            // 2. 获取该儿童的所有方案
            LambdaQueryWrapper<VaccinationPlan> planWrapper = new LambdaQueryWrapper<>();
            planWrapper.eq(VaccinationPlan::getChildId, child.getId())
                       .eq(VaccinationPlan::getDeleted, 0)
                       .orderByDesc(VaccinationPlan::getCreateTime);
            List<VaccinationPlan> plans = vaccinationPlanMapper.selectList(planWrapper);

            childData.put("plans", plans);
            result.add(childData);
        }

        return result;
    }

    @Override
    public VaccinationPlan getPlanDetail(Long planId) {
        VaccinationPlan plan = vaccinationPlanMapper.selectById(planId);
        if (plan == null || plan.getDeleted() == 1) {
            throw new BusinessException("方案不存在");
        }
        return plan;
    }

    @Override
    public List<VaccinationPlanItem> getPlanItems(Long planId) {
        // 获取方案的所有疫苗项，关联疫苗详细信息
        return vaccinationPlanItemMapper.selectByPlanIdWithVaccineInfo(planId);
    }

    @Override
    public Map<String, Object> getPlanDetailWithItems(Long planId) {
        Map<String, Object> result = new HashMap<>();

        // 1. 获取方案基本信息
        VaccinationPlan plan = vaccinationPlanMapper.selectById(planId);
        if (plan == null || plan.getDeleted() == 1) {
            throw new BusinessException("方案不存在");
        }
        result.put("plan", plan);

        // 2. 获取方案内的疫苗项
        List<VaccinationPlanItem> planItems = vaccinationPlanItemMapper.selectByPlanIdWithVaccineInfo(planId);
        result.put("items", planItems);

        // 3. 获取该儿童的所有接种记录
        LambdaQueryWrapper<VaccinationRecord> recordWrapper = new LambdaQueryWrapper<>();
        recordWrapper.eq(VaccinationRecord::getChildId, plan.getChildId())
                    .orderByDesc(VaccinationRecord::getVaccinationDate);
        List<VaccinationRecord> allRecords = vaccinationRecordMapper.selectList(recordWrapper);

        // 4. 找出方案外的接种记录（不在方案疫苗列表中的记录）
        List<Map<String, Object>> outsideRecords = new ArrayList<>();

        for (VaccinationRecord record : allRecords) {
            // 检查这条记录是否在方案中
            boolean inPlan = planItems.stream()
                .anyMatch(item ->
                    item.getVaccineId().equals(record.getVaccineId()) &&
                    item.getDoseNumber().equals(record.getDoseNumber())
                );

            if (!inPlan) {
                // 这是方案外的接种记录
                Map<String, Object> outsideRecord = new HashMap<>();
                outsideRecord.put("id", record.getId());
                outsideRecord.put("vaccineId", record.getVaccineId());
                outsideRecord.put("doseNumber", record.getDoseNumber());
                outsideRecord.put("vaccinationDate", record.getVaccinationDate());
                outsideRecord.put("clinicName", record.getClinicName());
                outsideRecord.put("batchNumber", record.getBatchNumber());
                outsideRecord.put("staffName", record.getStaffName());

                // 获取疫苗信息
                VaccineInfo vaccine = vaccineInfoMapper.selectById(record.getVaccineId());
                if (vaccine != null) {
                    outsideRecord.put("vaccineName", vaccine.getVaccineName());
                    outsideRecord.put("vaccineType", vaccine.getVaccineType());
                    outsideRecord.put("totalDoses", vaccine.getDoseCount());
                }

                outsideRecords.add(outsideRecord);
            }
        }

        result.put("outsideRecords", outsideRecords);
        log.info("方案ID: {}, 方案内疫苗: {}, 方案外接种记录: {}", planId, planItems.size(), outsideRecords.size());

        return result;
    }

    /**
     * 生成方案编号
     */
    private String generatePlanNo() {
        return "PLAN" + System.currentTimeMillis();
    }

    /**
     * 将年龄类型和值转换为月数
     */
    private int convertToMonths(Integer ageType, Integer ageValue) {
        if (ageType == null || ageValue == null) {
            return 0;
        }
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

    @Override
    @Transactional(rollbackFor = Exception.class)
    public VaccinationPlan payPlan(Long planId) {
        // 1. 获取计划
        VaccinationPlan plan = vaccinationPlanMapper.selectById(planId);
        if (plan == null) {
            throw new BusinessException("接种计划不存在");
        }

        // 2. 检查状态
        if (plan.getStatus() != 0) {
            throw new BusinessException("该计划状态不允许支付");
        }

        // 3. 模拟支付成功，更新状态
        plan.setStatus(1); // 已支付/已生效
        plan.setPayTime(LocalDateTime.now());
        plan.setUpdateTime(LocalDateTime.now());
        vaccinationPlanMapper.updateById(plan);

        return plan;
    }
}
