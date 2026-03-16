package com.vaccine.model.dto;

import lombok.Data;

/**
 * 疫苗信息DTO
 */
@Data
public class VaccineDTO {

    /**
     * 疫苗编码
     */
    private String vaccineCode;

    /**
     * 疫苗名称
     */
    private String vaccineName;

    /**
     * 疫苗类型 1-一类疫苗 2-二类疫苗
     */
    private Integer vaccineType;

    /**
     * 生产厂家
     */
    private String manufacturer;

    /**
     * 规格
     */
    private String specification;

    /**
     * 接种剂次
     */
    private Integer doseCount;

    /**
     * 剂次间隔天数
     */
    private Integer intervalDays;

    /**
     * 适用起始月龄
     */
    private Integer suitableAgeStart;

    /**
     * 适用结束月龄
     */
    private Integer suitableAgeEnd;

    /**
     * 疫苗说明
     */
    private String description;

    /**
     * 禁忌症
     */
    private String contraindication;

    /**
     * 注意事项
     */
    private String precautions;
}




