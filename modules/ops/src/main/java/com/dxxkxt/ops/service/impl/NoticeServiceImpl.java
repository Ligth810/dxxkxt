package com.dxxkxt.ops.service.impl;

import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dxxkxt.common.core.domain.R;
import com.dxxkxt.common.satoken.domain.LoginUserDO;
import com.dxxkxt.common.satoken.utils.LoginHelper;
import com.dxxkxt.ops.bo.notice.SaveNoticeBo;
import com.dxxkxt.ops.bo.notice.SelectNoticeBo;
import com.dxxkxt.ops.entity.NoticeEntity;
import com.dxxkxt.ops.mapper.NoticeMapper;
import com.dxxkxt.ops.service.NoticeService;
import com.dxxkxt.ops.vo.notice.NoticeVo;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;

/**
 * 公告服务实现
 */
@Service
@Transactional
public class NoticeServiceImpl implements NoticeService {

    @Resource
    private NoticeMapper noticeMapper;

    @Override
    public R<Page<NoticeVo>> page(SelectNoticeBo bo) {
        return R.ok(selectNoticePage(bo));
    }

    @Override
    public R<Page<NoticeVo>> list(SelectNoticeBo bo) {
        return R.ok(selectNoticePage(bo));
    }

    @Override
    public R<NoticeVo> getById(Long id) {
        NoticeEntity notice = noticeMapper.selectOne(new LambdaQueryWrapper<NoticeEntity>()
                .eq(NoticeEntity::getId, id)
                .eq(NoticeEntity::getDeleted, 0L));
        if (ObjectUtil.isNull(notice)) {
            R.serviceException("公告不存在或已删除");
        }
        return R.ok(toVo(notice));
    }

    @Override
    public R<String> add(SaveNoticeBo bo) {
        // 发布人取当前登录人
        LoginUserDO loginUser = LoginHelper.getLoginUser();
        Date now = new Date();
        NoticeEntity notice = new NoticeEntity();
        notice.setTitle(bo.getTitle());
        notice.setContent(bo.getContent());
        notice.setPublisherId(loginUser.getId());
        notice.setPublisher(loginUser.getName());
        notice.setTopFlag(normalizeTopFlag(bo.getTopFlag()));
        notice.setCreateTime(now);
        notice.setUpdateTime(now);
        notice.setDeleted(0L);
        noticeMapper.insert(notice);
        return R.ok("公告发布成功");
    }

    @Override
    public R<String> update(SaveNoticeBo bo) {
        if (ObjectUtil.isNull(bo.getId())) {
            R.serviceException("公告ID不能为空");
        }
        NoticeEntity notice = noticeMapper.selectOne(new LambdaQueryWrapper<NoticeEntity>()
                .eq(NoticeEntity::getId, bo.getId())
                .eq(NoticeEntity::getDeleted, 0L));
        if (ObjectUtil.isNull(notice)) {
            R.serviceException("公告不存在或已删除");
        }
        notice.setTitle(bo.getTitle());
        notice.setContent(bo.getContent());
        notice.setTopFlag(normalizeTopFlag(bo.getTopFlag()));
        notice.setUpdateTime(new Date());
        noticeMapper.updateById(notice);
        return R.ok("公告修改成功");
    }

    @Override
    public R<String> delete(Long id) {
        NoticeEntity notice = noticeMapper.selectOne(new LambdaQueryWrapper<NoticeEntity>()
                .eq(NoticeEntity::getId, id)
                .eq(NoticeEntity::getDeleted, 0L));
        if (ObjectUtil.isNull(notice)) {
            R.serviceException("公告不存在或已删除");
        }
        // 逻辑删除
        notice.setDeleted(1L);
        notice.setUpdateTime(new Date());
        noticeMapper.updateById(notice);
        return R.ok("公告删除成功");
    }

    @Override
    public R<String> top(Long id, Long topFlag) {
        Long flag = normalizeTopFlag(topFlag);
        NoticeEntity notice = noticeMapper.selectOne(new LambdaQueryWrapper<NoticeEntity>()
                .eq(NoticeEntity::getId, id)
                .eq(NoticeEntity::getDeleted, 0L));
        if (ObjectUtil.isNull(notice)) {
            R.serviceException("公告不存在或已删除");
        }
        notice.setTopFlag(flag);
        notice.setUpdateTime(new Date());
        noticeMapper.updateById(notice);
        return R.ok(flag == 1L ? "公告置顶成功" : "公告取消置顶成功");
    }

    /**
     * 公告分页查询：置顶优先，创建时间倒序，标题模糊可选
     */
    private Page<NoticeVo> selectNoticePage(SelectNoticeBo bo) {
        LambdaQueryWrapper<NoticeEntity> lqw = new LambdaQueryWrapper<NoticeEntity>()
                .eq(NoticeEntity::getDeleted, 0L)
                .like(ObjectUtil.isNotNull(bo.getTitle()) && !bo.getTitle().isBlank(),
                        NoticeEntity::getTitle, bo.getTitle())
                .orderByDesc(NoticeEntity::getTopFlag)
                .orderByDesc(NoticeEntity::getCreateTime);
        return noticeMapper.selectVoPage(bo.build(), lqw, NoticeVo.class);
    }

    /**
     * 置顶标识规范化：非1一律按0处理
     */
    private Long normalizeTopFlag(Long topFlag) {
        return ObjectUtil.isNotNull(topFlag) && topFlag == 1L ? 1L : 0L;
    }

    /**
     * 实体转 VO
     */
    private NoticeVo toVo(NoticeEntity notice) {
        NoticeVo vo = new NoticeVo();
        vo.setId(notice.getId());
        vo.setTitle(notice.getTitle());
        vo.setContent(notice.getContent());
        vo.setPublisherId(notice.getPublisherId());
        vo.setPublisher(notice.getPublisher());
        vo.setTopFlag(notice.getTopFlag());
        vo.setCreateTime(notice.getCreateTime());
        vo.setUpdateTime(notice.getUpdateTime());
        return vo;
    }
}
