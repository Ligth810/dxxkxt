package com.dxxkxt.ops.mapper;

import com.dxxkxt.common.mybatisPlus.mapper.BaseMapperPlus;
import com.dxxkxt.ops.entity.MessageEntity;
import org.apache.ibatis.annotations.Mapper;

/**
 * 站内消息 Mapper
 */
@Mapper
public interface MessageMapper extends BaseMapperPlus<MessageMapper, MessageEntity> {
}
