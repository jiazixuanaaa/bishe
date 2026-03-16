package com.vaccine.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.vaccine.model.entity.VaccineKnowledge;
import org.apache.ibatis.annotations.Mapper;

/**
 * 疫苗知识库Mapper
 */
@Mapper
public interface VaccineKnowledgeMapper extends BaseMapper<VaccineKnowledge> {
}
