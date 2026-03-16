package com.vaccine.service;

import com.vaccine.model.vo.VaccineStockVO;

import java.util.List;

/**
 * 疫苗库存服务
 */
public interface VaccineInventoryService {

    /**
     * 查询门诊的疫苗库存列表
     * @param clinicId 门诊ID
     * @return 库存列表
     */
    List<VaccineStockVO> getClinicStock(Long clinicId);

    /**
     * 查询指定门诊和疫苗的库存
     * @param clinicId 门诊ID
     * @param vaccineId 疫苗ID
     * @return 库存信息
     */
    VaccineStockVO getVaccineStock(Long clinicId, Long vaccineId);

    /**
     * 检查库存是否充足
     * @param clinicId 门诊ID
     * @param vaccineId 疫苗ID
     * @param quantity 需要数量
     * @return 是否充足
     */
    boolean checkStockAvailable(Long clinicId, Long vaccineId, Integer quantity);

    /**
     * 预约占用库存
     * @param clinicId 门诊ID
     * @param vaccineId 疫苗ID
     * @param quantity 数量
     * @param appointmentId 预约ID
     * @return 是否成功
     */
    boolean reserveStock(Long clinicId, Long vaccineId, Integer quantity, Long appointmentId);

    /**
     * 释放预约占用的库存
     * @param clinicId 门诊ID
     * @param vaccineId 疫苗ID
     * @param quantity 数量
     * @param appointmentId 预约ID
     * @return 是否成功
     */
    boolean releaseStock(Long clinicId, Long vaccineId, Integer quantity, Long appointmentId);

    /**
     * 查询所有门诊的库存汇总
     * @return 库存列表
     */
    List<VaccineStockVO> getAllStock();
}
