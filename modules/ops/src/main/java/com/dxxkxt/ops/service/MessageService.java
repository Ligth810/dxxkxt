package com.dxxkxt.ops.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dxxkxt.common.core.domain.R;
import com.dxxkxt.ops.bo.message.SelectMessageBo;
import com.dxxkxt.ops.vo.message.MessageVo;

/**
 * 站内消息服务
 */
public interface MessageService {

    /**
     * 分页查询当前登录人的消息（按创建时间倒序）
     */
    R<Page<MessageVo>> page(SelectMessageBo bo);

    /**
     * 标记单条消息已读
     */
    R<String> read(Long id);

    /**
     * 全部标记已读
     */
    R<String> readAll();

    /**
     * 当前登录人未读消息数
     */
    R<Long> unreadCount();
}
