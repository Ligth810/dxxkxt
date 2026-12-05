package com.dxxkxt.ops.service.impl;

import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dxxkxt.common.core.domain.R;
import com.dxxkxt.common.satoken.domain.LoginUserDO;
import com.dxxkxt.common.satoken.utils.LoginHelper;
import com.dxxkxt.ops.bo.message.SelectMessageBo;
import com.dxxkxt.ops.entity.MessageEntity;
import com.dxxkxt.ops.mapper.MessageMapper;
import com.dxxkxt.ops.service.MessageService;
import com.dxxkxt.ops.vo.message.MessageVo;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 站内消息服务实现（只操作当前登录人的消息）
 */
@Service
@Transactional
public class MessageServiceImpl implements MessageService {

    @Resource
    private MessageMapper messageMapper;

    @Override
    public R<Page<MessageVo>> page(SelectMessageBo bo) {
        Long userId = currentUserId();
        LambdaQueryWrapper<MessageEntity> lqw = new LambdaQueryWrapper<MessageEntity>()
                .eq(MessageEntity::getUserId, userId)
                .eq(ObjectUtil.isNotNull(bo.getIsRead()), MessageEntity::getIsRead, bo.getIsRead())
                .orderByDesc(MessageEntity::getCreateTime);
        Page<MessageVo> page = messageMapper.selectVoPage(bo.build(), lqw, MessageVo.class);
        return R.ok(page);
    }

    @Override
    public R<String> read(Long id) {
        Long userId = currentUserId();
        MessageEntity message = messageMapper.selectOne(new LambdaQueryWrapper<MessageEntity>()
                .eq(MessageEntity::getId, id)
                .eq(MessageEntity::getUserId, userId));
        if (ObjectUtil.isNull(message)) {
            R.serviceException("消息不存在");
        }
        if (ObjectUtil.isNotNull(message.getIsRead()) && message.getIsRead() == 1L) {
            return R.ok("消息已读，请勿重复操作");
        }
        message.setIsRead(1L);
        messageMapper.updateById(message);
        return R.ok("消息已标记为已读");
    }

    @Override
    public R<String> readAll() {
        Long userId = currentUserId();
        LambdaUpdateWrapper<MessageEntity> luw = new LambdaUpdateWrapper<MessageEntity>()
                .eq(MessageEntity::getUserId, userId)
                .eq(MessageEntity::getIsRead, 0L)
                .set(MessageEntity::getIsRead, 1L);
        messageMapper.update(null, luw);
        return R.ok("全部消息已标记为已读");
    }

    @Override
    public R<Long> unreadCount() {
        Long userId = currentUserId();
        Long count = messageMapper.selectCount(new LambdaQueryWrapper<MessageEntity>()
                .eq(MessageEntity::getUserId, userId)
                .eq(MessageEntity::getIsRead, 0L));
        return R.ok(count);
    }

    /**
     * 当前登录人ID
     */
    private Long currentUserId() {
        LoginUserDO loginUser = LoginHelper.getLoginUser();
        return loginUser.getId();
    }
}
