package com.vaccine.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.vaccine.model.entity.VaccinationPlan;
import org.apache.ibatis.annotations.Mapper;

/**
 * 接种方案Mapper
 */
@Mapper
public interface VaccinationPlanMapper extends BaseMapper<VaccinationPlan> {
}
