package com.vaccine.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 疫苗信息表
 */
@Data
@TableName("vaccine_info")
public class VaccineInfo implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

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
     * 疫苗价格（元）
     */
    private java.math.BigDecimal price;

    /**
     * 推荐指数 1-5星
     */
    private Integer recommendLevel;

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

    /**
     * 各剂次批次号，JSON格式：{"1":"批次号1","2":"批次号2",...}
     */
    private String batchNumbers;

    /**
     * 状态 0-停用 1-启用
     */
    private Integer status;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    /**
     * 逻辑删除 0-未删除 1-已删除
     */
    @TableLogic
    private Integer deleted;
}




