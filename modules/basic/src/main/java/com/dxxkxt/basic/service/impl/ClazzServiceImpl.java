package com.dxxkxt.basic.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dxxkxt.basic.bo.clazz.ClazzSaveBo;
import com.dxxkxt.basic.bo.clazz.SelectClazzBo;
import com.dxxkxt.basic.entity.ClazzEntity;
import com.dxxkxt.basic.mapper.ClazzMapper;
import com.dxxkxt.basic.service.ClazzService;
import com.dxxkxt.basic.vo.ClazzVo;
import com.dxxkxt.common.core.domain.R;
import com.dxxkxt.common.core.utils.BeanCopyUtils;
import cn.hutool.core.util.StrUtil;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Date;
import java.util.List;

/**
 * 班级服务实现
 */
@Service
@Transactional
public class ClazzServiceImpl implements ClazzService {

    @Resource
    private ClazzMapper clazzMapper;

    @Override
    public Page<ClazzEntity> selectPage(SelectClazzBo bo) {
        LambdaQueryWrapper<ClazzEntity> lqw = new LambdaQueryWrapper<>();
        lqw.eq(ClazzEntity::getDeleted, 0L);
        if (StrUtil.isNotBlank(bo.getKeyword())) {
            lqw.and(w -> w.like(ClazzEntity::getClazzName, bo.getKeyword())
                    .or().like(ClazzEntity::getGrade, bo.getKeyword()));
        }
        lqw.orderByAsc(ClazzEntity::getId);
        return clazzMapper.selectPage(bo.build(), lqw);
    }

    @Override
    public R<String> add(ClazzSaveBo bo) {
        ClazzEntity entity = BeanCopyUtils.copy(bo, ClazzEntity.class);
        Date now = new Date();
        entity.setCreateTime(now);
        entity.setUpdateTime(now);
        entity.setDeleted(0L);
        clazzMapper.insert(entity);
        return R.ok("新增成功");
    }

    @Override
    public R<String> update(ClazzSaveBo bo) {
        if (bo.getId() == null) {
            return R.fail("班级id不能为空");
        }
        ClazzEntity entity = clazzMapper.selectById(bo.getId());
        if (entity == null || (entity.getDeleted() != null && entity.getDeleted() == 1L)) {
            return R.fail("班级不存在");
        }
        BeanCopyUtils.copy(bo, entity);
        entity.setUpdateTime(new Date());
        clazzMapper.updateById(entity);
        return R.ok("修改成功");
    }

    @Override
    public R<String> delete(Long id) {
        ClazzEntity entity = clazzMapper.selectById(id);
        if (entity == null || (entity.getDeleted() != null && entity.getDeleted() == 1L)) {
            return R.fail("班级不存在");
        }
        // 校验无学生引用
        if (clazzMapper.countUserByClazzId(id) > 0) {
            R.serviceException("该班级下存在学生，无法删除");
        }
        entity.setDeleted(1L);
        entity.setUpdateTime(new Date());
        clazzMapper.updateById(entity);
        return R.ok("删除成功");
    }

    @Override
    public R<ClazzEntity> getById(Long id) {
        ClazzEntity entity = clazzMapper.selectById(id);
        if (entity == null || (entity.getDeleted() != null && entity.getDeleted() == 1L)) {
            return R.fail("班级不存在");
        }
        return R.ok(entity);
    }

    @Override
    public List<ClazzVo> listAll() {
        return clazzMapper.selectClazzVoList();
    }
}
