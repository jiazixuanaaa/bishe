package com.vaccine.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.vaccine.model.entity.ParentUser;
import org.apache.ibatis.annotations.Mapper;

/**
 * 家长用户Mapper
 */
@Mapper
public interface ParentUserMapper extends BaseMapper<ParentUser> {
}
