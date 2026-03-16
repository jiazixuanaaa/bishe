package com.vaccine.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.vaccine.model.entity.VaccinationPlanItem;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 接种方案详情Mapper
 */
@Mapper
public interface VaccinationPlanItemMapper extends BaseMapper<VaccinationPlanItem> {

    /**
     * 查询方案详情并关联疫苗信息
     */
    @Select("SELECT vpi.*, " +
            "vi.description, vi.contraindication, vi.precautions, vi.suitable_age_end as maxMonth " +
            "FROM vaccination_plan_item vpi " +
            "LEFT JOIN vaccine_info vi ON vpi.vaccine_id = vi.id " +
            "WHERE vpi.plan_id = #{planId} " +
            "ORDER BY vpi.sort_order")
    List<VaccinationPlanItem> selectByPlanIdWithVaccineInfo(Long planId);
}
