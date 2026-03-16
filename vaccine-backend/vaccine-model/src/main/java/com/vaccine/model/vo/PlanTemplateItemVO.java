package com.vaccine.model.vo;

import lombok.Data;

/**
 * 方案模板详情VO
 */
@Data
public class PlanTemplateItemVO {

    private Long id;

    /**
     * 疫苗类别
     */
    private String category;

    /**
     * 接种策略描述
     */
    private String strategy;

    /**
     * 是否必需
     */
    private Boolean isRequired;

    /**
     * 关联的疫苗ID列表
     */
    private String vaccineIds;
}
