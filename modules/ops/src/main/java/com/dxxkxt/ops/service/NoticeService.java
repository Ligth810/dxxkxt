package com.dxxkxt.ops.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dxxkxt.common.core.domain.R;
import com.dxxkxt.ops.bo.notice.SaveNoticeBo;
import com.dxxkxt.ops.bo.notice.SelectNoticeBo;
import com.dxxkxt.ops.vo.notice.NoticeVo;

/**
 * 公告服务
 */
public interface NoticeService {

    /**
     * 分页查询公告（管理端，标题模糊）
     */
    R<Page<NoticeVo>> page(SelectNoticeBo bo);

    /**
     * 分页查询公告（所有登录用户，置顶优先，创建时间倒序）
     */
    R<Page<NoticeVo>> list(SelectNoticeBo bo);

    /**
     * 根据ID查询公告详情
     */
    R<NoticeVo> getById(Long id);

    /**
     * 新增公告（发布人为当前登录人）
     */
    R<String> add(SaveNoticeBo bo);

    /**
     * 修改公告
     */
    R<String> update(SaveNoticeBo bo);

    /**
     * 逻辑删除公告
     */
    R<String> delete(Long id);

    /**
     * 置顶/取消置顶切换
     */
    R<String> top(Long id, Long topFlag);
}
