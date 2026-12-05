package com.dxxkxt.basic.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dxxkxt.basic.bo.major.MajorSaveBo;
import com.dxxkxt.basic.bo.major.SelectMajorBo;
import com.dxxkxt.basic.entity.MajorEntity;
import com.dxxkxt.basic.mapper.MajorMapper;
import com.dxxkxt.basic.service.MajorService;
import com.dxxkxt.basic.vo.MajorVo;
import com.dxxkxt.common.core.domain.R;
import com.dxxkxt.common.core.utils.BeanCopyUtils;
import cn.hutool.core.util.StrUtil;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Date;
import java.util.List;

/**
 * 专业服务实现
 */
@Service
@Transactional
public class MajorServiceImpl implements MajorService {

    @Resource
    private MajorMapper majorMapper;

    @Override
    public Page<MajorEntity> selectPage(SelectMajorBo bo) {
        LambdaQueryWrapper<MajorEntity> lqw = new LambdaQueryWrapper<>();
        lqw.eq(MajorEntity::getDeleted, 0L);
        if (StrUtil.isNotBlank(bo.getKeyword())) {
            lqw.and(w -> w.like(MajorEntity::getMajorName, bo.getKeyword())
                    .or().like(MajorEntity::getMajorCode, bo.getKeyword()));
        }
        lqw.orderByAsc(MajorEntity::getId);
        return majorMapper.selectPage(bo.build(), lqw);
    }

    @Override
    public R<String> add(MajorSaveBo bo) {
        // 校验编码唯一
        Long count = majorMapper.selectCount(new LambdaQueryWrapper<MajorEntity>()
                .eq(MajorEntity::getMajorCode, bo.getMajorCode()));
        if (count != null && count > 0) {
            return R.fail("专业编码已存在");
        }
        MajorEntity entity = BeanCopyUtils.copy(bo, MajorEntity.class);
        Date now = new Date();
        entity.setCreateTime(now);
        entity.setUpdateTime(now);
        entity.setDeleted(0L);
        majorMapper.insert(entity);
        return R.ok("新增成功");
    }

    @Override
    public R<String> update(MajorSaveBo bo) {
        if (bo.getId() == null) {
            return R.fail("专业id不能为空");
        }
        MajorEntity entity = majorMapper.selectById(bo.getId());
        if (entity == null || (entity.getDeleted() != null && entity.getDeleted() == 1L)) {
            return R.fail("专业不存在");
        }
        Long count = majorMapper.selectCount(new LambdaQueryWrapper<MajorEntity>()
                .eq(MajorEntity::getMajorCode, bo.getMajorCode())
                .ne(MajorEntity::getId, bo.getId()));
        if (count != null && count > 0) {
            return R.fail("专业编码已存在");
        }
        BeanCopyUtils.copy(bo, entity);
        entity.setUpdateTime(new Date());
        majorMapper.updateById(entity);
        return R.ok("修改成功");
    }

    @Override
    public R<String> delete(Long id) {
        MajorEntity entity = majorMapper.selectById(id);
        if (entity == null || (entity.getDeleted() != null && entity.getDeleted() == 1L)) {
            return R.fail("专业不存在");
        }
        // 校验无子数据引用
        if (majorMapper.countClazzByMajorId(id) > 0) {
            R.serviceException("该专业下存在班级，无法删除");
        }
        if (majorMapper.countUserByMajorId(id) > 0) {
            R.serviceException("该专业下存在学生，无法删除");
        }
        if (majorMapper.countPlanByMajorId(id) > 0) {
            R.serviceException("该专业下存在培养方案，无法删除");
        }
        entity.setDeleted(1L);
        entity.setUpdateTime(new Date());
        majorMapper.updateById(entity);
        return R.ok("删除成功");
    }

    @Override
    public R<MajorEntity> getById(Long id) {
        MajorEntity entity = majorMapper.selectById(id);
        if (entity == null || (entity.getDeleted() != null && entity.getDeleted() == 1L)) {
            return R.fail("专业不存在");
        }
        return R.ok(entity);
    }

    @Override
    public List<MajorVo> listAll() {
        return majorMapper.selectMajorVoList();
    }
}
