package com.dxxkxt.basic.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dxxkxt.basic.bo.classroom.ClassroomSaveBo;
import com.dxxkxt.basic.bo.classroom.SelectClassroomBo;
import com.dxxkxt.basic.entity.ClassroomEntity;
import com.dxxkxt.basic.mapper.ClassroomMapper;
import com.dxxkxt.basic.service.ClassroomService;
import com.dxxkxt.basic.vo.ClassroomVo;
import com.dxxkxt.common.core.domain.R;
import com.dxxkxt.common.core.utils.BeanCopyUtils;
import cn.hutool.core.util.StrUtil;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Date;
import java.util.List;

/**
 * 教室服务实现
 */
@Service
@Transactional
public class ClassroomServiceImpl implements ClassroomService {

    @Resource
    private ClassroomMapper classroomMapper;

    @Override
    public Page<ClassroomEntity> selectPage(SelectClassroomBo bo) {
        LambdaQueryWrapper<ClassroomEntity> lqw = new LambdaQueryWrapper<>();
        lqw.eq(ClassroomEntity::getDeleted, 0L);
        if (StrUtil.isNotBlank(bo.getKeyword())) {
            lqw.and(w -> w.like(ClassroomEntity::getRoomName, bo.getKeyword())
                    .or().like(ClassroomEntity::getBuilding, bo.getKeyword()));
        }
        lqw.orderByAsc(ClassroomEntity::getId);
        return classroomMapper.selectPage(bo.build(), lqw);
    }

    @Override
    public R<String> add(ClassroomSaveBo bo) {
        ClassroomEntity entity = BeanCopyUtils.copy(bo, ClassroomEntity.class);
        Date now = new Date();
        entity.setCreateTime(now);
        entity.setUpdateTime(now);
        entity.setDeleted(0L);
        classroomMapper.insert(entity);
        return R.ok("新增成功");
    }

    @Override
    public R<String> update(ClassroomSaveBo bo) {
        if (bo.getId() == null) {
            return R.fail("教室id不能为空");
        }
        ClassroomEntity entity = classroomMapper.selectById(bo.getId());
        if (entity == null || (entity.getDeleted() != null && entity.getDeleted() == 1L)) {
            return R.fail("教室不存在");
        }
        BeanCopyUtils.copy(bo, entity);
        entity.setUpdateTime(new Date());
        classroomMapper.updateById(entity);
        return R.ok("修改成功");
    }

    @Override
    public R<String> delete(Long id) {
        ClassroomEntity entity = classroomMapper.selectById(id);
        if (entity == null || (entity.getDeleted() != null && entity.getDeleted() == 1L)) {
            return R.fail("教室不存在");
        }
        entity.setDeleted(1L);
        entity.setUpdateTime(new Date());
        classroomMapper.updateById(entity);
        return R.ok("删除成功");
    }

    @Override
    public R<ClassroomEntity> getById(Long id) {
        ClassroomEntity entity = classroomMapper.selectById(id);
        if (entity == null || (entity.getDeleted() != null && entity.getDeleted() == 1L)) {
            return R.fail("教室不存在");
        }
        return R.ok(entity);
    }

    @Override
    public List<ClassroomVo> listAll() {
        return classroomMapper.selectVoList(new LambdaQueryWrapper<ClassroomEntity>()
                .eq(ClassroomEntity::getDeleted, 0L)
                .orderByAsc(ClassroomEntity::getId), ClassroomVo.class);
    }
}
