package com.vaccine.model.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 疫苗库存信息VO
 */
@Data
public class VaccineStockVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 门诊ID
     */
    private Long clinicId;

    /**
     * 门诊名称
     */
    private String clinicName;

    /**
     * 疫苗ID
     */
    private Long vaccineId;

    /**
     * 疫苗名称
     */
    private String vaccineName;

    /**
     * 疫苗类型 1-一类疫苗 2-二类疫苗
     */
    private Integer vaccineType;

    /**
     * 总可用数量
     */
    private Integer totalAvailable;

    /**
     * 总预约占用数量
     */
    private Integer totalReserved;

    /**
     * 最近过期日期
     */
    private LocalDate nearestExpiryDate;

    /**
     * 库存状态 0-缺货 1-低库存 2-即将过期 3-正常
     */
    private Integer stockStatus;

    /**
     * 库存状态文本
     */
    private String stockStatusText;

    /**
     * 最低价格
     */
    private BigDecimal minPrice;

    /**
     * 最高价格
     */
    private BigDecimal maxPrice;

    /**
     * 是否有货
     */
    private Boolean inStock;

    /**
     * 库存充足度 0-100
     */
    private Integer stockLevel;
}
