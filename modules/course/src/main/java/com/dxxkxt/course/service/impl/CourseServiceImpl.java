package com.dxxkxt.course.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dxxkxt.common.core.domain.R;
import com.dxxkxt.common.core.utils.BeanCopyUtils;
import com.dxxkxt.course.bo.course.CoursePageBo;
import com.dxxkxt.course.bo.course.CourseSaveBo;
import com.dxxkxt.course.entity.CourseEntity;
import com.dxxkxt.course.mapper.CourseMapper;
import com.dxxkxt.course.service.CourseService;
import com.dxxkxt.course.vo.course.CourseListVo;
import com.dxxkxt.course.vo.course.CoursePageVo;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Date;
import java.util.List;

/**
 * 课程库服务实现
 */
@Service
@Transactional
public class CourseServiceImpl implements CourseService {

    @Resource
    private CourseMapper courseMapper;

    @Override
    public Page<CoursePageVo> selectPage(CoursePageBo bo) {
        return courseMapper.selectCoursePage(bo.build(), bo);
    }

    @Override
    public R<CoursePageVo> getById(Long id) {
        CoursePageVo vo = courseMapper.selectCourseById(id);
        if (vo == null) {
            return R.fail("课程不存在");
        }
        return R.ok(vo);
    }

    @Override
    public R<String> add(CourseSaveBo bo) {
        // 校验编码唯一
        Long count = courseMapper.selectCount(new LambdaQueryWrapper<CourseEntity>()
                .eq(CourseEntity::getCourseCode, bo.getCourseCode()));
        if (count != null && count > 0) {
            return R.fail("课程编码已存在");
        }
        CourseEntity entity = BeanCopyUtils.copy(bo, CourseEntity.class);
        Date now = new Date();
        entity.setCreateTime(now);
        entity.setUpdateTime(now);
        entity.setDeleted(0L);
        courseMapper.insert(entity);
        return R.ok("新增成功");
    }

    @Override
    public R<String> update(CourseSaveBo bo) {
        if (bo.getId() == null) {
            return R.fail("课程id不能为空");
        }
        CourseEntity entity = courseMapper.selectById(bo.getId());
        if (entity == null || (entity.getDeleted() != null && entity.getDeleted() == 1L)) {
            return R.fail("课程不存在");
        }
        Long count = courseMapper.selectCount(new LambdaQueryWrapper<CourseEntity>()
                .eq(CourseEntity::getCourseCode, bo.getCourseCode())
                .ne(CourseEntity::getId, bo.getId()));
        if (count != null && count > 0) {
            return R.fail("课程编码已存在");
        }
        BeanCopyUtils.copy(bo, entity);
        entity.setUpdateTime(new Date());
        courseMapper.updateById(entity);
        return R.ok("修改成功");
    }

    @Override
    public R<String> delete(Long id) {
        CourseEntity entity = courseMapper.selectById(id);
        if (entity == null || (entity.getDeleted() != null && entity.getDeleted() == 1L)) {
            return R.fail("课程不存在");
        }
        entity.setDeleted(1L);
        entity.setUpdateTime(new Date());
        courseMapper.updateById(entity);
        return R.ok("删除成功");
    }

    @Override
    public List<CourseListVo> listAll() {
        return courseMapper.selectVoList(new LambdaQueryWrapper<CourseEntity>()
                .eq(CourseEntity::getDeleted, 0L)
                .orderByAsc(CourseEntity::getId), CourseListVo.class);
    }
}
