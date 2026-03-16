package com.vaccine.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.vaccine.model.entity.InventoryTransaction;
import org.apache.ibatis.annotations.Mapper;

/**
 * 库存变动记录Mapper
 */
@Mapper
public interface InventoryTransactionMapper extends BaseMapper<InventoryTransaction> {
}
