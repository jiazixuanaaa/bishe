package com.vaccine.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vaccine.model.entity.VaccinationPlan;
import com.vaccine.model.vo.PurchasedPlanVO;

import java.util.List;

/**
 * 购买的接种方案服务接口
 */
public interface PurchasedPlanService extends IService<VaccinationPlan> {

    /**
     * 预览方案（不保存，用于展示价格和疫苗列表）
     * @param childId 儿童ID
     * @param includeType2 是否包含二类疫苗（收费）
     * @return 方案预览
     */
    PurchasedPlanVO previewPlan(Long childId, Boolean includeType2);

    /**
     * 创建方案（待支付状态）
     * @param parentId 家长ID
     * @param childId 儿童ID
     * @param includeType2 是否包含二类疫苗
     * @return 方案ID
     */
    Long createPlan(Long parentId, Long childId, Boolean includeType2);

    /**
     * 支付方案（模拟支付）
     * @param planId 方案ID
     * @param parentId 家长ID
     */
    void payPlan(Long planId, Long parentId);

    /**
     * 取消方案
     * @param planId 方案ID
     * @param parentId 家长ID
     */
    void cancelPlan(Long planId, Long parentId);

    /**
     * 获取方案详情
     * @param planId 方案ID
     * @return 方案详情
     */
    PurchasedPlanVO getPlanDetail(Long planId);

    /**
     * 获取家长的方案列表
     * @param parentId 家长ID
     * @return 方案列表
     */
    List<PurchasedPlanVO> getParentPlans(Long parentId);

    /**
     * 获取儿童的有效方案（已支付未完成）
     * @param childId 儿童ID
     * @return 方案详情
     */
    PurchasedPlanVO getChildActivePlan(Long childId);

    /**
     * 更新方案完成进度（接种完成后调用）
     * @param childId 儿童ID
     * @param vaccineId 疫苗ID
     * @param doseNumber 剂次
     */
    void updatePlanProgress(Long childId, Long vaccineId, Integer doseNumber);
}
