package com.vaccine.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.vaccine.model.entity.MedicalStaff;
import org.apache.ibatis.annotations.Mapper;

/**
 * 医护人员Mapper
 */
@Mapper
public interface MedicalStaffMapper extends BaseMapper<MedicalStaff> {
}

