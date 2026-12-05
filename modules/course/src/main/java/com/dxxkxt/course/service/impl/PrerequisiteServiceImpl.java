package com.dxxkxt.course.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.dxxkxt.common.core.domain.R;
import com.dxxkxt.course.bo.prerequisite.PrerequisiteSetBo;
import com.dxxkxt.course.entity.CourseEntity;
import com.dxxkxt.course.entity.PrerequisiteEntity;
import com.dxxkxt.course.mapper.CourseMapper;
import com.dxxkxt.course.mapper.PrerequisiteMapper;
import com.dxxkxt.course.service.PrerequisiteService;
import com.dxxkxt.course.vo.prerequisite.PreCourseVo;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

/**
 * 先修课服务实现
 */
@Service
@Transactional
public class PrerequisiteServiceImpl implements PrerequisiteService {

    @Resource
    private PrerequisiteMapper prerequisiteMapper;

    @Resource
    private CourseMapper courseMapper;

    @Override
    public R<String> setPrerequisites(PrerequisiteSetBo bo) {
        // 课程必须存在
        CourseEntity course = courseMapper.selectById(bo.getCourseId());
        if (course == null || (course.getDeleted() != null && course.getDeleted() == 1L)) {
            R.serviceException("课程不存在");
        }
        // 去重
        List<Long> preCourseIds = bo.getPreCourseIds().stream().distinct().toList();
        for (Long preCourseId : preCourseIds) {
            // 不能选自己
            if (preCourseId.equals(bo.getCourseId())) {
                R.serviceException("先修课不能是课程本身");
            }
            // 先修课程必须存在
            CourseEntity preCourse = courseMapper.selectById(preCourseId);
            if (preCourse == null || (preCourse.getDeleted() != null && preCourse.getDeleted() == 1L)) {
                R.serviceException("先修课程不存在：" + preCourseId);
            }
        }
        // 简单环校验：若先修课（或其先修课链路两跳内）依赖当前课程，则构成环
        Long cycleCount = prerequisiteMapper.selectCount(new LambdaQueryWrapper<PrerequisiteEntity>()
                .eq(PrerequisiteEntity::getPreCourseId, bo.getCourseId())
                .in(PrerequisiteEntity::getCourseId, preCourseIds));
        if (cycleCount != null && cycleCount > 0) {
            R.serviceException("先修关系构成循环，请检查先修课设置");
        }
        // 先删后插
        prerequisiteMapper.delete(new LambdaQueryWrapper<PrerequisiteEntity>()
                .eq(PrerequisiteEntity::getCourseId, bo.getCourseId()));
        List<PrerequisiteEntity> list = preCourseIds.stream().map(preCourseId -> {
            PrerequisiteEntity entity = new PrerequisiteEntity();
            entity.setCourseId(bo.getCourseId());
            entity.setPreCourseId(preCourseId);
            return entity;
        }).toList();
        prerequisiteMapper.insertBatch(list);
        return R.ok("先修课设置成功");
    }

    @Override
    public R<List<PreCourseVo>> getByCourse(Long courseId) {
        List<PreCourseVo> list = prerequisiteMapper.selectPreCourseList(courseId);
        return R.ok(CollUtil.isEmpty(list) ? List.of() : list);
    }
}
