package com.vaccine.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.vaccine.model.entity.MessageReadStatus;
import org.apache.ibatis.annotations.Mapper;

/**
 * 广播消息已读状态Mapper
 */
@Mapper
public interface MessageReadStatusMapper extends BaseMapper<MessageReadStatus> {
}
