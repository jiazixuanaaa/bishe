package com.vaccine.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vaccine.common.exception.BusinessException;
import com.vaccine.common.result.ResultCodeEnum;
import com.vaccine.mapper.*;
import com.vaccine.model.entity.*;
import com.vaccine.model.vo.PurchasedPlanItemVO;
import com.vaccine.model.vo.PurchasedPlanVO;
import com.vaccine.service.PurchasedPlanService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 购买的接种方案服务实现
 */
@Slf4j
@Service
public class PurchasedPlanServiceImpl extends ServiceImpl<VaccinationPlanMapper, VaccinationPlan>
        implements PurchasedPlanService {

    private static final BigDecimal BASE_PRICE = new BigDecimal("10.00");

    @Autowired
    private VaccinationPlanItemMapper planItemMapper;

    @Autowired
    private ChildProfileMapper childProfileMapper;

    @Autowired
    private VaccineInfoMapper vaccineInfoMapper;

    @Autowired
    private VaccinationPlanRuleMapper planRuleMapper;

    @Autowired
    private VaccinationRecordMapper vaccinationRecordMapper;

    @Override
    public PurchasedPlanVO previewPlan(Long childId, Boolean includeType2) {
        // 获取儿童信息
        ChildProfile child = childProfileMapper.selectById(childId);
        if (child == null) {
            throw new BusinessException(ResultCodeEnum.CHILD_NOT_FOUND);
        }

        // 计算儿童月龄
        int ageInMonths = 0;
        if (child.getBirthDate() != null) {
            Period period = Period.between(child.getBirthDate(), LocalDate.now());
            ageInMonths = period.getYears() * 12 + period.getMonths();
        }

        // 获取所有启用的疫苗
        LambdaQueryWrapper<VaccineInfo> vaccineWrapper = new LambdaQueryWrapper<>();
        vaccineWrapper.eq(VaccineInfo::getStatus, 1);
        if (!Boolean.TRUE.equals(includeType2)) {
            // 只包含一类疫苗
            vaccineWrapper.eq(VaccineInfo::getVaccineType, 1);
        }
        List<VaccineInfo> vaccines = vaccineInfoMapper.selectList(vaccineWrapper);

        // 获取儿童已接种记录
        LambdaQueryWrapper<VaccinationRecord> recordWrapper = new LambdaQueryWrapper<>();
        recordWrapper.eq(VaccinationRecord::getChildId, childId);
        List<VaccinationRecord> records = vaccinationRecordMapper.selectList(recordWrapper);

        // 生成方案详情
        List<PurchasedPlanItemVO> items = new ArrayList<>();
        BigDecimal vaccinePrice = BigDecimal.ZERO;
        int freeCount = 0;
        int paidCount = 0;

        for (VaccineInfo vaccine : vaccines) {
            // 检查疫苗适用年龄
            if (vaccine.getSuitableAgeEnd() != null && ageInMonths > vaccine.getSuitableAgeEnd()) {
                continue; // 超过适用年龄，跳过
            }

            int doseCount = vaccine.getDoseCount() != null ? vaccine.getDoseCount() : 1;

            for (int dose = 1; dose <= doseCount; dose++) {
                // 检查是否已接种
                final int currentDose = dose;
                boolean alreadyVaccinated = records.stream()
                        .anyMatch(r -> r.getVaccineId().equals(vaccine.getId())
                                && r.getDoseNumber() != null
                                && r.getDoseNumber().equals(currentDose));

                if (alreadyVaccinated) {
                    continue; // 已接种，跳过
                }

                PurchasedPlanItemVO item = new PurchasedPlanItemVO();
                item.setVaccineId(vaccine.getId());
                item.setVaccineName(vaccine.getVaccineName());
                item.setVaccineType(vaccine.getVaccineType());
                item.setVaccineTypeText(vaccine.getVaccineType() == 1 ? "免费" : "收费");
                item.setDoseNumber(dose);
                item.setStatus(0);
                item.setStatusText("待接种");

                // 计算建议接种月龄和日期
                Integer suggestedMonth = getSuggestedMonth(vaccine.getId(), dose);
                if (suggestedMonth == null) {
                    suggestedMonth = vaccine.getSuitableAgeStart();
                }
                item.setSuggestedMonth(suggestedMonth);

                if (child.getBirthDate() != null && suggestedMonth != null) {
                    LocalDate suggestedDate = child.getBirthDate().plusMonths(suggestedMonth);
                    if (suggestedDate.isBefore(LocalDate.now())) {
                        suggestedDate = LocalDate.now().plusDays(7); // 已过期的设为一周后
                    }
                    item.setSuggestedDate(suggestedDate);
                }

                // 设置价格
                BigDecimal price = BigDecimal.ZERO;
                if (vaccine.getVaccineType() == 2 && vaccine.getPrice() != null) {
                    price = vaccine.getPrice();
                    vaccinePrice = vaccinePrice.add(price);
                    paidCount++;
                } else {
                    freeCount++;
                }
                item.setVaccinePrice(price);

                items.add(item);
            }
        }

        // 按建议接种日期排序
        items.sort(Comparator.comparing(PurchasedPlanItemVO::getSuggestedDate,
                Comparator.nullsLast(Comparator.naturalOrder())));

        // 构建返回结果
        PurchasedPlanVO vo = new PurchasedPlanVO();
        vo.setChildId(childId);
        vo.setChildName(child.getChildName());
        vo.setAgeInMonths(ageInMonths);
        vo.setPlanName(child.getChildName() + "的专属接种方案");
        vo.setBasePrice(BASE_PRICE);
        vo.setVaccinePrice(vaccinePrice);
        vo.setTotalPrice(BASE_PRICE.add(vaccinePrice));
        vo.setTotalVaccines(items.size());
        vo.setCompletedVaccines(0);
        vo.setProgress(0);
        vo.setFreeVaccineCount(freeCount);
        vo.setPaidVaccineCount(paidCount);
        vo.setItems(items);

        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createPlan(Long parentId, Long childId, Boolean includeType2) {
        // 检查是否已有未完成的方案
        LambdaQueryWrapper<VaccinationPlan> existWrapper = new LambdaQueryWrapper<>();
        existWrapper.eq(VaccinationPlan::getChildId, childId)
                    .in(VaccinationPlan::getStatus, 0, 1); // 待支付或已支付
        Long count = this.count(existWrapper);
        if (count > 0) {
            throw new BusinessException("该儿童已有进行中的方案");
        }

        // 生成预览
        PurchasedPlanVO preview = previewPlan(childId, includeType2);

        if (preview.getItems().isEmpty()) {
            throw new BusinessException("没有需要接种的疫苗");
        }

        // 创建方案
        VaccinationPlan plan = new VaccinationPlan();
        plan.setPlanNo(generatePlanNo());
        plan.setChildId(childId);
        plan.setParentId(parentId);
        plan.setPlanName(preview.getPlanName());
        plan.setBasePrice(preview.getBasePrice());
        plan.setVaccinePrice(preview.getVaccinePrice());
        plan.setTotalPrice(preview.getTotalPrice());
        plan.setTotalVaccines(preview.getTotalVaccines());
        plan.setCompletedVaccines(0);
        plan.setStatus(0); // 待支付

        this.save(plan);

        // 创建方案详情
        int sortOrder = 0;
        for (PurchasedPlanItemVO itemVO : preview.getItems()) {
            VaccinationPlanItem item = new VaccinationPlanItem();
            item.setPlanId(plan.getId());
            item.setVaccineId(itemVO.getVaccineId());
            item.setVaccineName(itemVO.getVaccineName());
            item.setVaccineType(itemVO.getVaccineType());
            item.setDoseNumber(itemVO.getDoseNumber());
            item.setSuggestedMonth(itemVO.getSuggestedMonth());
            item.setSuggestedDate(itemVO.getSuggestedDate());
            item.setVaccinePrice(itemVO.getVaccinePrice());
            item.setStatus(0);
            item.setSortOrder(sortOrder++);

            planItemMapper.insert(item);
        }

        log.info("创建接种方案: planId={}, childId={}, totalPrice={}",
                plan.getId(), childId, plan.getTotalPrice());

        return plan.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void payPlan(Long planId, Long parentId) {
        VaccinationPlan plan = this.getById(planId);
        if (plan == null) {
            throw new BusinessException("方案不存在");
        }
        if (!plan.getParentId().equals(parentId)) {
            throw new BusinessException("无权操作此方案");
        }
        if (plan.getStatus() != 0) {
            throw new BusinessException("方案状态不正确");
        }

        // 模拟支付成功
        plan.setStatus(1);
        plan.setPayTime(LocalDateTime.now());
        this.updateById(plan);

        log.info("方案支付成功: planId={}, totalPrice={}", planId, plan.getTotalPrice());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelPlan(Long planId, Long parentId) {
        VaccinationPlan plan = this.getById(planId);
        if (plan == null) {
            throw new BusinessException("方案不存在");
        }
        if (!plan.getParentId().equals(parentId)) {
            throw new BusinessException("无权操作此方案");
        }
        if (plan.getStatus() != 0) {
            throw new BusinessException("只能取消待支付的方案");
        }

        plan.setStatus(2); // 已取消
        this.updateById(plan);

        log.info("方案已取消: planId={}", planId);
    }

    @Override
    public PurchasedPlanVO getPlanDetail(Long planId) {
        VaccinationPlan plan = this.getById(planId);
        if (plan == null) {
            throw new BusinessException("方案不存在");
        }

        return convertToVO(plan, true);
    }

    @Override
    public List<PurchasedPlanVO> getParentPlans(Long parentId) {
        LambdaQueryWrapper<VaccinationPlan> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(VaccinationPlan::getParentId, parentId)
               .orderByDesc(VaccinationPlan::getCreateTime);

        return this.list(wrapper).stream()
                .map(p -> convertToVO(p, false))
                .collect(Collectors.toList());
    }

    @Override
    public PurchasedPlanVO getChildActivePlan(Long childId) {
        LambdaQueryWrapper<VaccinationPlan> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(VaccinationPlan::getChildId, childId)
               .eq(VaccinationPlan::getStatus, 1) // 已支付
               .orderByDesc(VaccinationPlan::getCreateTime)
               .last("LIMIT 1");

        VaccinationPlan plan = this.getOne(wrapper);
        if (plan == null) {
            return null;
        }

        return convertToVO(plan, true);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updatePlanProgress(Long childId, Long vaccineId, Integer doseNumber) {
        // 查找儿童的有效方案
        LambdaQueryWrapper<VaccinationPlan> planWrapper = new LambdaQueryWrapper<>();
        planWrapper.eq(VaccinationPlan::getChildId, childId)
                   .eq(VaccinationPlan::getStatus, 1);

        VaccinationPlan plan = this.getOne(planWrapper);
        if (plan == null) {
            return; // 没有购买方案，不处理
        }

        // 更新对应的方案详情
        LambdaQueryWrapper<VaccinationPlanItem> itemWrapper = new LambdaQueryWrapper<>();
        itemWrapper.eq(VaccinationPlanItem::getPlanId, plan.getId())
                   .eq(VaccinationPlanItem::getVaccineId, vaccineId)
                   .eq(VaccinationPlanItem::getDoseNumber, doseNumber);

        VaccinationPlanItem item = planItemMapper.selectOne(itemWrapper);
        if (item != null && item.getStatus() == 0) {
            item.setStatus(1); // 已接种
            item.setVaccinatedDate(LocalDate.now());
            planItemMapper.updateById(item);

            // 更新方案完成进度
            plan.setCompletedVaccines(plan.getCompletedVaccines() + 1);
            if (plan.getCompletedVaccines().equals(plan.getTotalVaccines())) {
                plan.setStatus(3); // 已完成
                plan.setCompleteTime(LocalDateTime.now());
            }
            this.updateById(plan);

            log.info("更新方案进度: planId={}, completed={}/{}",
                    plan.getId(), plan.getCompletedVaccines(), plan.getTotalVaccines());
        }
    }

    private PurchasedPlanVO convertToVO(VaccinationPlan plan, boolean includeItems) {
        PurchasedPlanVO vo = new PurchasedPlanVO();
        vo.setId(plan.getId());
        vo.setPlanNo(plan.getPlanNo());
        vo.setChildId(plan.getChildId());
        vo.setPlanName(plan.getPlanName());
        vo.setBasePrice(plan.getBasePrice());
        vo.setVaccinePrice(plan.getVaccinePrice());
        vo.setTotalPrice(plan.getTotalPrice());
        vo.setTotalVaccines(plan.getTotalVaccines());
        vo.setCompletedVaccines(plan.getCompletedVaccines());
        vo.setStatus(plan.getStatus());
        vo.setStatusText(getStatusText(plan.getStatus()));
        vo.setPayTime(plan.getPayTime());
        vo.setCreateTime(plan.getCreateTime());

        // 计算进度
        if (plan.getTotalVaccines() > 0) {
            vo.setProgress(plan.getCompletedVaccines() * 100 / plan.getTotalVaccines());
        } else {
            vo.setProgress(0);
        }

        // 获取儿童信息
        ChildProfile child = childProfileMapper.selectById(plan.getChildId());
        if (child != null) {
            vo.setChildName(child.getChildName());
            if (child.getBirthDate() != null) {
                Period period = Period.between(child.getBirthDate(), LocalDate.now());
                vo.setAgeInMonths(period.getYears() * 12 + period.getMonths());
            }
        }

        if (includeItems) {
            LambdaQueryWrapper<VaccinationPlanItem> itemWrapper = new LambdaQueryWrapper<>();
            itemWrapper.eq(VaccinationPlanItem::getPlanId, plan.getId())
                       .orderByAsc(VaccinationPlanItem::getSortOrder);

            List<VaccinationPlanItem> items = planItemMapper.selectList(itemWrapper);

            int freeCount = 0;
            int paidCount = 0;
            List<PurchasedPlanItemVO> itemVOs = new ArrayList<>();

            for (VaccinationPlanItem item : items) {
                PurchasedPlanItemVO itemVO = new PurchasedPlanItemVO();
                itemVO.setId(item.getId());
                itemVO.setVaccineId(item.getVaccineId());
                itemVO.setVaccineName(item.getVaccineName());
                itemVO.setVaccineType(item.getVaccineType());
                itemVO.setVaccineTypeText(item.getVaccineType() == 1 ? "免费" : "收费");
                itemVO.setDoseNumber(item.getDoseNumber());
                itemVO.setSuggestedMonth(item.getSuggestedMonth());
                itemVO.setSuggestedDate(item.getSuggestedDate());
                itemVO.setVaccinePrice(item.getVaccinePrice());
                itemVO.setStatus(item.getStatus());
                itemVO.setStatusText(getItemStatusText(item.getStatus()));
                itemVO.setVaccinatedDate(item.getVaccinatedDate());

                if (item.getVaccineType() == 1) {
                    freeCount++;
                } else {
                    paidCount++;
                }

                itemVOs.add(itemVO);
            }

            vo.setItems(itemVOs);
            vo.setFreeVaccineCount(freeCount);
            vo.setPaidVaccineCount(paidCount);
        }

        return vo;
    }

    private String getStatusText(Integer status) {
        if (status == null) return "未知";
        switch (status) {
            case 0: return "待支付";
            case 1: return "进行中";
            case 2: return "已取消";
            case 3: return "已完成";
            default: return "未知";
        }
    }

    private String getItemStatusText(Integer status) {
        if (status == null) return "未知";
        switch (status) {
            case 0: return "待接种";
            case 1: return "已接种";
            case 2: return "已跳过";
            default: return "未知";
        }
    }

    private Integer getSuggestedMonth(Long vaccineId, Integer doseNumber) {
        LambdaQueryWrapper<VaccinationPlanRule> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(VaccinationPlanRule::getVaccineId, vaccineId)
               .eq(VaccinationPlanRule::getDoseNumber, doseNumber)
               .eq(VaccinationPlanRule::getStatus, 1)
               .orderByAsc(VaccinationPlanRule::getPriority)
               .last("LIMIT 1");

        VaccinationPlanRule rule = planRuleMapper.selectOne(wrapper);
        if (rule != null) {
            // 转换为月龄
            if (rule.getAgeType() == 1) { // 天
                return rule.getAgeValue() / 30;
            } else if (rule.getAgeType() == 2) { // 月
                return rule.getAgeValue();
            } else if (rule.getAgeType() == 3) { // 年
                return rule.getAgeValue() * 12;
            }
        }
        return null;
    }

    private String generatePlanNo() {
        return "PLAN" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
                + String.format("%04d", (int) (Math.random() * 10000));
    }
}
