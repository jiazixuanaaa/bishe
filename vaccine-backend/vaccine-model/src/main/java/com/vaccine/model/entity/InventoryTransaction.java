package com.vaccine.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 库存变动记录表
 */
@Data
@TableName("inventory_transaction")
public class InventoryTransaction implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 库存ID
     */
    private Long inventoryId;

    /**
     * 门诊ID
     */
    private Long clinicId;

    /**
     * 疫苗ID
     */
    private Long vaccineId;

    /**
     * 变动类型 1-入库 2-出库 3-预约占用 4-预约释放 5-盘点调整 6-过期报废
     */
    private Integer transactionType;

    /**
     * 变动数量（正数为增加，负数为减少）
     */
    private Integer quantity;

    /**
     * 变动前数量
     */
    private Integer beforeQuantity;

    /**
     * 变动后数量
     */
    private Integer afterQuantity;

    /**
     * 关联ID（预约ID、接种记录ID等）
     */
    private Long relatedId;

    /**
     * 操作人ID
     */
    private Long operatorId;

    /**
     * 操作人姓名
     */
    private String operatorName;

    /**
     * 备注
     */
    private String remark;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;
}
