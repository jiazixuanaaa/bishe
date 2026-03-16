package com.vaccine.service;

import com.vaccine.model.vo.VaccinationPlanVO;

import java.util.List;
import java.util.Map;

/**
 * 接种计划服务接口
 */
public interface VaccinationPlanService {

    /**
     * 生成儿童的接种计划
     */
    List<VaccinationPlanVO> generatePlan(Long childId);

    /**
     * 获取儿童的接种计划（含接种状态）
     */
    List<VaccinationPlanVO> getChildPlan(Long childId);

    /**
     * 获取家长所有儿童的接种计划
     * 返回 Map<儿童ID, 接种计划列表>
     */
    Map<Long, List<VaccinationPlanVO>> getParentChildrenPlans(Long parentId);

    /**
     * 获取即将到期的接种计划（用于提醒）
     */
    List<VaccinationPlanVO> getUpcomingPlans(Long childId, Integer days);
}




