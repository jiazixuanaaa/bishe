package com.vaccine.model.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 方案模板VO
 */
@Data
public class PlanTemplateVO {

    private Long id;

    /**
     * 方案编码
     */
    private String templateCode;

    /**
     * 方案名称
     */
    private String templateName;

    /**
     * 目标人群
     */
    private String targetAudience;

    /**
     * 方案描述
     */
    private String description;

    /**
     * 最少针次
     */
    private Integer totalShotsMin;

    /**
     * 最多针次
     */
    private Integer totalShotsMax;

    /**
     * 针次显示文本（如：12-15针）
     */
    private String shotsText;

    /**
     * 最低价格
     */
    private BigDecimal priceMin;

    /**
     * 最高价格
     */
    private BigDecimal priceMax;

    /**
     * 价格显示文本（如：¥5000-8000）
     */
    private String priceText;

    /**
     * 推荐指数
     */
    private Integer recommendLevel;

    /**
     * 图标
     */
    private String icon;

    /**
     * 主题色
     */
    private String color;

    /**
     * 方案详情（疫苗策略列表）
     */
    private List<PlanTemplateItemVO> items;
}
