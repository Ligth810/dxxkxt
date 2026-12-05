package com.dxxkxt.basic.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dxxkxt.basic.bo.semester.SelectSemesterBo;
import com.dxxkxt.basic.bo.semester.SemesterSaveBo;
import com.dxxkxt.basic.entity.SemesterEntity;
import com.dxxkxt.basic.mapper.SemesterMapper;
import com.dxxkxt.basic.service.SemesterService;
import com.dxxkxt.basic.vo.SemesterVo;
import com.dxxkxt.common.core.domain.R;
import com.dxxkxt.common.core.utils.BeanCopyUtils;
import cn.hutool.core.util.StrUtil;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Date;
import java.util.List;

/**
 * 学期服务实现
 */
@Service
@Transactional
public class SemesterServiceImpl implements SemesterService {

    @Resource
    private SemesterMapper semesterMapper;

    @Override
    public Page<SemesterEntity> selectPage(SelectSemesterBo bo) {
        LambdaQueryWrapper<SemesterEntity> lqw = new LambdaQueryWrapper<>();
        lqw.eq(SemesterEntity::getDeleted, 0L);
        if (StrUtil.isNotBlank(bo.getKeyword())) {
            lqw.like(SemesterEntity::getName, bo.getKeyword());
        }
        lqw.orderByAsc(SemesterEntity::getId);
        return semesterMapper.selectPage(bo.build(), lqw);
    }

    @Override
    public R<String> add(SemesterSaveBo bo) {
        SemesterEntity entity = BeanCopyUtils.copy(bo, SemesterEntity.class);
        Date now = new Date();
        entity.setCreateTime(now);
        entity.setUpdateTime(now);
        entity.setDeleted(0L);
        entity.setIsCurrent(0L);
        semesterMapper.insert(entity);
        return R.ok("新增成功");
    }

    @Override
    public R<String> update(SemesterSaveBo bo) {
        if (bo.getId() == null) {
            return R.fail("学期id不能为空");
        }
        SemesterEntity entity = semesterMapper.selectById(bo.getId());
        if (entity == null || (entity.getDeleted() != null && entity.getDeleted() == 1L)) {
            return R.fail("学期不存在");
        }
        BeanCopyUtils.copy(bo, entity);
        entity.setUpdateTime(new Date());
        semesterMapper.updateById(entity);
        return R.ok("修改成功");
    }

    @Override
    public R<String> delete(Long id) {
        SemesterEntity entity = semesterMapper.selectById(id);
        if (entity == null || (entity.getDeleted() != null && entity.getDeleted() == 1L)) {
            return R.fail("学期不存在");
        }
        if (entity.getIsCurrent() != null && entity.getIsCurrent() == 1L) {
            return R.fail("当前学期不允许删除");
        }
        entity.setDeleted(1L);
        entity.setUpdateTime(new Date());
        semesterMapper.updateById(entity);
        return R.ok("删除成功");
    }

    @Override
    public R<SemesterEntity> getById(Long id) {
        SemesterEntity entity = semesterMapper.selectById(id);
        if (entity == null || (entity.getDeleted() != null && entity.getDeleted() == 1L)) {
            return R.fail("学期不存在");
        }
        return R.ok(entity);
    }

    @Override
    public List<SemesterVo> listAll() {
        return semesterMapper.selectVoList(new LambdaQueryWrapper<SemesterEntity>()
                .eq(SemesterEntity::getDeleted, 0L)
                .orderByAsc(SemesterEntity::getId), SemesterVo.class);
    }

    @Override
    public R<String> setCurrent(Long id) {
        SemesterEntity entity = semesterMapper.selectById(id);
        if (entity == null || (entity.getDeleted() != null && entity.getDeleted() == 1L)) {
            return R.fail("学期不存在");
        }
        // 先把所有学期 is_current 置0
        SemesterEntity clear = new SemesterEntity();
        clear.setIsCurrent(0L);
        semesterMapper.update(clear, new LambdaUpdateWrapper<SemesterEntity>()
                .eq(SemesterEntity::getDeleted, 0L)
                .eq(SemesterEntity::getIsCurrent, 1L));
        // 再置该条为当前学期
        entity.setIsCurrent(1L);
        entity.setUpdateTime(new Date());
        semesterMapper.updateById(entity);
        return R.ok("设置成功");
    }
}
