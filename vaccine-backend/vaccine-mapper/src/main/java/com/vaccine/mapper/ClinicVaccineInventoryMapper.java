package com.vaccine.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.vaccine.model.entity.ClinicVaccineInventory;
import com.vaccine.model.vo.VaccineStockVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 门诊疫苗库存Mapper
 */
@Mapper
public interface ClinicVaccineInventoryMapper extends BaseMapper<ClinicVaccineInventory> {

    /**
     * 查询门诊的疫苗库存汇总
     */
    @Select("SELECT " +
            "cvi.clinic_id, " +
            "c.clinic_name, " +
            "cvi.vaccine_id, " +
            "cvi.vaccine_name, " +
            "vi.vaccine_type, " +
            "SUM(cvi.available_quantity) as total_available, " +
            "SUM(cvi.reserved_quantity) as total_reserved, " +
            "MIN(cvi.expiry_date) as nearest_expiry_date, " +
            "CASE " +
            "  WHEN SUM(cvi.available_quantity) = 0 THEN 0 " +
            "  WHEN SUM(cvi.available_quantity) <= MIN(cvi.low_stock_threshold) THEN 1 " +
            "  WHEN MIN(cvi.expiry_date) <= DATE_ADD(CURDATE(), INTERVAL 30 DAY) THEN 2 " +
            "  ELSE 3 " +
            "END as stock_status, " +
            "MIN(cvi.unit_price) as min_price, " +
            "MAX(cvi.unit_price) as max_price " +
            "FROM clinic_vaccine_inventory cvi " +
            "LEFT JOIN clinic_info c ON cvi.clinic_id = c.id " +
            "LEFT JOIN vaccine_info vi ON cvi.vaccine_id = vi.id " +
            "WHERE cvi.deleted = 0 AND cvi.status IN (1, 2) " +
            "AND cvi.clinic_id = #{clinicId} " +
            "GROUP BY cvi.clinic_id, c.clinic_name, cvi.vaccine_id, cvi.vaccine_name, vi.vaccine_type")
    List<VaccineStockVO> selectStockByClinicId(@Param("clinicId") Long clinicId);

    /**
     * 查询指定门诊和疫苗的库存
     */
    @Select("SELECT " +
            "cvi.clinic_id, " +
            "c.clinic_name, " +
            "cvi.vaccine_id, " +
            "cvi.vaccine_name, " +
            "vi.vaccine_type, " +
            "SUM(cvi.available_quantity) as total_available, " +
            "SUM(cvi.reserved_quantity) as total_reserved, " +
            "MIN(cvi.expiry_date) as nearest_expiry_date, " +
            "CASE " +
            "  WHEN SUM(cvi.available_quantity) = 0 THEN 0 " +
            "  WHEN SUM(cvi.available_quantity) <= MIN(cvi.low_stock_threshold) THEN 1 " +
            "  WHEN MIN(cvi.expiry_date) <= DATE_ADD(CURDATE(), INTERVAL 30 DAY) THEN 2 " +
            "  ELSE 3 " +
            "END as stock_status, " +
            "MIN(cvi.unit_price) as min_price, " +
            "MAX(cvi.unit_price) as max_price " +
            "FROM clinic_vaccine_inventory cvi " +
            "LEFT JOIN clinic_info c ON cvi.clinic_id = c.id " +
            "LEFT JOIN vaccine_info vi ON cvi.vaccine_id = vi.id " +
            "WHERE cvi.deleted = 0 AND cvi.status IN (1, 2) " +
            "AND cvi.clinic_id = #{clinicId} AND cvi.vaccine_id = #{vaccineId} " +
            "GROUP BY cvi.clinic_id, c.clinic_name, cvi.vaccine_id, cvi.vaccine_name, vi.vaccine_type")
    VaccineStockVO selectStockByClinicAndVaccine(@Param("clinicId") Long clinicId, @Param("vaccineId") Long vaccineId);

    /**
     * 查询所有门诊的库存汇总
     */
    @Select("SELECT * FROM v_clinic_vaccine_stock ORDER BY clinic_id, vaccine_id")
    List<VaccineStockVO> selectAllStock();
}
