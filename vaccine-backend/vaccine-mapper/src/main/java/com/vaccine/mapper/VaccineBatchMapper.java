package com.vaccine.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.vaccine.model.entity.VaccineBatch;
import org.apache.ibatis.annotations.Mapper;

/**
 * 疫苗批次Mapper
 */
@Mapper
public interface VaccineBatchMapper extends BaseMapper<VaccineBatch> {
}
