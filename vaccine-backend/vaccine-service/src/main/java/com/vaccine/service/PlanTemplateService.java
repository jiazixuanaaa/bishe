package com.vaccine.service;

import com.vaccine.model.entity.VaccinationPlan;
import com.vaccine.model.entity.VaccinationPlanItem;
import com.vaccine.model.vo.PlanTemplateVO;

import java.util.List;
import java.util.Map;

/**
 * 方案模板服务接口
 */
public interface PlanTemplateService {

    /**
     * 获取所有启用的方案模板列表
     */
    List<PlanTemplateVO> getAllTemplates();

    /**
     * 获取方案模板详情
     */
    PlanTemplateVO getTemplateDetail(Long templateId);

    /**
     * 根据编码获取方案模板
     */
    PlanTemplateVO getTemplateByCode(String templateCode);

    /**
     * 将方案模板应用到儿童，生成个性化接种计划
     * @param childId 儿童ID
     * @param templateCode 方案模板编码
     * @return 生成的接种计划
     */
    VaccinationPlan applyTemplateToChild(Long childId, String templateCode);

    /**
     * 模拟支付接种计划
     * @param planId 计划ID
     * @return 支付后的计划
     */
    VaccinationPlan payPlan(Long planId);

    /**
     * 获取家长所有儿童的已购买方案列表
     * @param parentId 家长ID
     * @return 已购买的方案列表
     */
    List<VaccinationPlan> getChildrenPurchasedPlans(Long parentId);

    /**
     * 获取家长所有儿童的已购买方案列表（包含儿童信息）
     * @param parentId 家长ID
     * @return 包含儿童信息和方案列表的数据
     */
    List<Map<String, Object>> getChildrenPurchasedPlansWithChildren(Long parentId);

    /**
     * 获取方案详情（包含所有疫苗，不受年龄限制）
     * @param planId 方案ID
     * @return 方案详情
     */
    VaccinationPlan getPlanDetail(Long planId);

    /**
     * 获取方案的疫苗列表
     * @param planId 方案ID
     * @return 疫苗列表
     */
    List<VaccinationPlanItem> getPlanItems(Long planId);

    /**
     * 获取方案详情（包含方案内和方案外的接种记录）
     * @param planId 方案ID
     * @return 包含plan、items、outsideRecords的Map
     */
    Map<String, Object> getPlanDetailWithItems(Long planId);
}
 