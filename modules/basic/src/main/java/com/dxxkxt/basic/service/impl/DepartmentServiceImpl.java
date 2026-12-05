package com.dxxkxt.basic.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dxxkxt.basic.bo.department.DepartmentSaveBo;
import com.dxxkxt.basic.bo.department.SelectDepartmentBo;
import com.dxxkxt.basic.entity.DepartmentEntity;
import com.dxxkxt.basic.mapper.DepartmentMapper;
import com.dxxkxt.basic.service.DepartmentService;
import com.dxxkxt.basic.vo.DepartmentVo;
import com.dxxkxt.common.core.domain.R;
import com.dxxkxt.common.core.utils.BeanCopyUtils;
import cn.hutool.core.util.StrUtil;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Date;
import java.util.List;

/**
 * 院系服务实现
 */
@Service
@Transactional
public class DepartmentServiceImpl implements DepartmentService {

    @Resource
    private DepartmentMapper departmentMapper;

    @Override
    public Page<DepartmentEntity> selectPage(SelectDepartmentBo bo) {
        LambdaQueryWrapper<DepartmentEntity> lqw = new LambdaQueryWrapper<>();
        lqw.eq(DepartmentEntity::getDeleted, 0L);
        if (StrUtil.isNotBlank(bo.getKeyword())) {
            lqw.and(w -> w.like(DepartmentEntity::getDeptName, bo.getKeyword())
                    .or().like(DepartmentEntity::getDeptCode, bo.getKeyword()));
        }
        lqw.orderByAsc(DepartmentEntity::getId);
        return departmentMapper.selectPage(bo.build(), lqw);
    }

    @Override
    public R<String> add(DepartmentSaveBo bo) {
        // 校验编码唯一
        Long count = departmentMapper.selectCount(new LambdaQueryWrapper<DepartmentEntity>()
                .eq(DepartmentEntity::getDeptCode, bo.getDeptCode()));
        if (count != null && count > 0) {
            return R.fail("院系编码已存在");
        }
        DepartmentEntity entity = BeanCopyUtils.copy(bo, DepartmentEntity.class);
        Date now = new Date();
        entity.setCreateTime(now);
        entity.setUpdateTime(now);
        entity.setDeleted(0L);
        departmentMapper.insert(entity);
        return R.ok("新增成功");
    }

    @Override
    public R<String> update(DepartmentSaveBo bo) {
        if (bo.getId() == null) {
            return R.fail("院系id不能为空");
        }
        DepartmentEntity entity = departmentMapper.selectById(bo.getId());
        if (entity == null || (entity.getDeleted() != null && entity.getDeleted() == 1L)) {
            return R.fail("院系不存在");
        }
        Long count = departmentMapper.selectCount(new LambdaQueryWrapper<DepartmentEntity>()
                .eq(DepartmentEntity::getDeptCode, bo.getDeptCode())
                .ne(DepartmentEntity::getId, bo.getId()));
        if (count != null && count > 0) {
            return R.fail("院系编码已存在");
        }
        BeanCopyUtils.copy(bo, entity);
        entity.setUpdateTime(new Date());
        departmentMapper.updateById(entity);
        return R.ok("修改成功");
    }

    @Override
    public R<String> delete(Long id) {
        DepartmentEntity entity = departmentMapper.selectById(id);
        if (entity == null || (entity.getDeleted() != null && entity.getDeleted() == 1L)) {
            return R.fail("院系不存在");
        }
        entity.setDeleted(1L);
        entity.setUpdateTime(new Date());
        departmentMapper.updateById(entity);
        return R.ok("删除成功");
    }

    @Override
    public R<DepartmentEntity> getById(Long id) {
        DepartmentEntity entity = departmentMapper.selectById(id);
        if (entity == null || (entity.getDeleted() != null && entity.getDeleted() == 1L)) {
            return R.fail("院系不存在");
        }
        return R.ok(entity);
    }

    @Override
    public List<DepartmentVo> listAll() {
        return departmentMapper.selectVoList(new LambdaQueryWrapper<DepartmentEntity>()
                .eq(DepartmentEntity::getDeleted, 0L)
                .orderByAsc(DepartmentEntity::getId), DepartmentVo.class);
    }
}
