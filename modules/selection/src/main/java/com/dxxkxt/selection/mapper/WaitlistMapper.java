package com.dxxkxt.selection.mapper;

import com.dxxkxt.common.mybatisPlus.mapper.BaseMapperPlus;
import com.dxxkxt.selection.entity.WaitlistEntity;
import org.apache.ibatis.annotations.Mapper;

/**
 * 候补队列 Mapper
 */
@Mapper
public interface WaitlistMapper extends BaseMapperPlus<WaitlistMapper, WaitlistEntity> {
}
