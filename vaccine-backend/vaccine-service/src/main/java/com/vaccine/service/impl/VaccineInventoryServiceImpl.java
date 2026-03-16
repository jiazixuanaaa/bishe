package com.vaccine.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.vaccine.common.exception.BusinessException;
import com.vaccine.mapper.ClinicVaccineInventoryMapper;
import com.vaccine.mapper.InventoryTransactionMapper;
import com.vaccine.model.entity.ClinicVaccineInventory;
import com.vaccine.model.entity.InventoryTransaction;
import com.vaccine.model.vo.VaccineStockVO;
import com.vaccine.service.VaccineInventoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 疫苗库存服务实现
 */
@Service
public class VaccineInventoryServiceImpl implements VaccineInventoryService {

    @Autowired
    private ClinicVaccineInventoryMapper inventoryMapper;

    @Autowired
    private InventoryTransactionMapper transactionMapper;

    @Override
    public List<VaccineStockVO> getClinicStock(Long clinicId) {
        List<VaccineStockVO> stockList = inventoryMapper.selectStockByClinicId(clinicId);

        // 设置库存状态文本和其他计算字段
        for (VaccineStockVO stock : stockList) {
            enrichStockVO(stock);
        }

        return stockList;
    }

    @Override
    public VaccineStockVO getVaccineStock(Long clinicId, Long vaccineId) {
        VaccineStockVO stock = inventoryMapper.selectStockByClinicAndVaccine(clinicId, vaccineId);

        if (stock != null) {
            enrichStockVO(stock);
        }

        return stock;
    }

    @Override
    public boolean checkStockAvailable(Long clinicId, Long vaccineId, Integer quantity) {
        VaccineStockVO stock = getVaccineStock(clinicId, vaccineId);

        if (stock == null) {
            return false;
        }

        return stock.getTotalAvailable() != null && stock.getTotalAvailable() >= quantity;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean reserveStock(Long clinicId, Long vaccineId, Integer quantity, Long appointmentId) {
        // 1. 查询可用库存（按过期日期排序，先进先出）
        LambdaQueryWrapper<ClinicVaccineInventory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ClinicVaccineInventory::getClinicId, clinicId)
               .eq(ClinicVaccineInventory::getVaccineId, vaccineId)
               .eq(ClinicVaccineInventory::getDeleted, 0)
               .in(ClinicVaccineInventory::getStatus, 1, 2) // 正常或即将过期
               .gt(ClinicVaccineInventory::getAvailableQuantity, 0)
               .orderByAsc(ClinicVaccineInventory::getExpiryDate);

        List<ClinicVaccineInventory> inventories = inventoryMapper.selectList(wrapper);

        if (inventories.isEmpty()) {
            throw new BusinessException("该疫苗库存不足");
        }

        // 2. 计算总可用数量
        int totalAvailable = inventories.stream()
                .mapToInt(ClinicVaccineInventory::getAvailableQuantity)
                .sum();

        if (totalAvailable < quantity) {
            throw new BusinessException("该疫苗库存不足，当前可用：" + totalAvailable + "，需要：" + quantity);
        }

        // 3. 从库存中扣减（先进先出）
        int remainingQuantity = quantity;
        for (ClinicVaccineInventory inventory : inventories) {
            if (remainingQuantity <= 0) {
                break;
            }

            int availableInBatch = inventory.getAvailableQuantity();
            int toReserve = Math.min(availableInBatch, remainingQuantity);

            // 更新库存
            int beforeAvailable = inventory.getAvailableQuantity();
            int beforeReserved = inventory.getReservedQuantity();

            inventory.setAvailableQuantity(beforeAvailable - toReserve);
            inventory.setReservedQuantity(beforeReserved + toReserve);
            inventory.setUpdateTime(LocalDateTime.now());
            inventoryMapper.updateById(inventory);

            // 记录变动
            InventoryTransaction transaction = new InventoryTransaction();
            transaction.setInventoryId(inventory.getId());
            transaction.setClinicId(clinicId);
            transaction.setVaccineId(vaccineId);
            transaction.setTransactionType(3); // 预约占用
            transaction.setQuantity(-toReserve);
            transaction.setBeforeQuantity(beforeAvailable);
            transaction.setAfterQuantity(beforeAvailable - toReserve);
            transaction.setRelatedId(appointmentId);
            transaction.setRemark("预约占用库存");
            transaction.setCreateTime(LocalDateTime.now());
            transactionMapper.insert(transaction);

            remainingQuantity -= toReserve;
        }

        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean releaseStock(Long clinicId, Long vaccineId, Integer quantity, Long appointmentId) {
        // 1. 查询有预约占用的库存
        LambdaQueryWrapper<ClinicVaccineInventory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ClinicVaccineInventory::getClinicId, clinicId)
               .eq(ClinicVaccineInventory::getVaccineId, vaccineId)
               .eq(ClinicVaccineInventory::getDeleted, 0)
               .gt(ClinicVaccineInventory::getReservedQuantity, 0)
               .orderByDesc(ClinicVaccineInventory::getUpdateTime);

        List<ClinicVaccineInventory> inventories = inventoryMapper.selectList(wrapper);

        if (inventories.isEmpty()) {
            throw new BusinessException("未找到预约占用的库存");
        }

        // 2. 释放库存
        int remainingQuantity = quantity;
        for (ClinicVaccineInventory inventory : inventories) {
            if (remainingQuantity <= 0) {
                break;
            }

            int reservedInBatch = inventory.getReservedQuantity();
            int toRelease = Math.min(reservedInBatch, remainingQuantity);

            // 更新库存
            int beforeReserved = inventory.getReservedQuantity();
            int beforeAvailable = inventory.getAvailableQuantity();

            inventory.setReservedQuantity(beforeReserved - toRelease);
            inventory.setAvailableQuantity(beforeAvailable + toRelease);
            inventory.setUpdateTime(LocalDateTime.now());
            inventoryMapper.updateById(inventory);

            // 记录变动
            InventoryTransaction transaction = new InventoryTransaction();
            transaction.setInventoryId(inventory.getId());
            transaction.setClinicId(clinicId);
            transaction.setVaccineId(vaccineId);
            transaction.setTransactionType(4); // 预约释放
            transaction.setQuantity(toRelease);
            transaction.setBeforeQuantity(beforeAvailable);
            transaction.setAfterQuantity(beforeAvailable + toRelease);
            transaction.setRelatedId(appointmentId);
            transaction.setRemark("取消预约释放库存");
            transaction.setCreateTime(LocalDateTime.now());
            transactionMapper.insert(transaction);

            remainingQuantity -= toRelease;
        }

        return true;
    }

    @Override
    public List<VaccineStockVO> getAllStock() {
        List<VaccineStockVO> stockList = inventoryMapper.selectAllStock();

        for (VaccineStockVO stock : stockList) {
            enrichStockVO(stock);
        }

        return stockList;
    }

    /**
     * 丰富库存VO信息
     */
    private void enrichStockVO(VaccineStockVO stock) {
        // 设置库存状态文本
        if (stock.getStockStatus() != null) {
            switch (stock.getStockStatus()) {
                case 0:
                    stock.setStockStatusText("缺货");
                    stock.setInStock(false);
                    stock.setStockLevel(0);
                    break;
                case 1:
                    stock.setStockStatusText("低库存");
                    stock.setInStock(true);
                    stock.setStockLevel(30);
                    break;
                case 2:
                    stock.setStockStatusText("即将过期");
                    stock.setInStock(true);
                    stock.setStockLevel(50);
                    break;
                case 3:
                    stock.setStockStatusText("正常");
                    stock.setInStock(true);
                    stock.setStockLevel(100);
                    break;
                default:
                    stock.setStockStatusText("未知");
                    stock.setInStock(false);
                    stock.setStockLevel(0);
            }
        } else {
            stock.setStockStatusText("未知");
            stock.setInStock(false);
            stock.setStockLevel(0);
        }
    }
}
