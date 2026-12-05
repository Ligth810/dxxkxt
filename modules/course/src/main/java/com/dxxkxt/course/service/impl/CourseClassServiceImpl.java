package com.dxxkxt.course.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dxxkxt.common.core.domain.R;
import com.dxxkxt.common.core.utils.BeanCopyUtils;
import com.dxxkxt.common.satoken.domain.LoginUserDO;
import com.dxxkxt.common.satoken.utils.LoginHelper;
import com.dxxkxt.course.bo.courseClass.CourseClassApplyBo;
import com.dxxkxt.course.bo.courseClass.CourseClassPageBo;
import com.dxxkxt.course.bo.courseClass.CourseClassScheduleUpdateBo;
import com.dxxkxt.course.bo.courseClass.CourseClassUpdateBo;
import com.dxxkxt.course.bo.courseClass.ClassScheduleBo;
import com.dxxkxt.course.entity.ClassScheduleEntity;
import com.dxxkxt.course.entity.CourseClassEntity;
import com.dxxkxt.course.entity.CourseEntity;
import com.dxxkxt.course.mapper.ClassScheduleMapper;
import com.dxxkxt.course.mapper.CourseClassMapper;
import com.dxxkxt.course.mapper.CourseMapper;
import com.dxxkxt.course.service.CourseClassService;
import com.dxxkxt.course.vo.courseClass.ClassScheduleVo;
import com.dxxkxt.course.vo.courseClass.CourseClassDetailVo;
import com.dxxkxt.course.vo.courseClass.CourseClassPageVo;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Date;
import java.util.List;

/**
 * 教学班服务实现
 */
@Service
@Transactional
public class CourseClassServiceImpl implements CourseClassService {

    @Resource
    private CourseClassMapper courseClassMapper;

    @Resource
    private CourseMapper courseMapper;

    @Resource
    private ClassScheduleMapper classScheduleMapper;

    @Override
    public Page<CourseClassPageVo> selectPage(CourseClassPageBo bo) {
        // 管理员查询不限定教师
        bo.setTeacherId(null);
        return courseClassMapper.selectCourseClassPage(bo.build(), bo);
    }

    @Override
    public Page<CourseClassPageVo> selectMy(CourseClassPageBo bo) {
        // 教师只查自己名下教学班
        LoginUserDO loginUser = LoginHelper.getLoginUser();
        bo.setTeacherId(loginUser.getId());
        return courseClassMapper.selectCourseClassPage(bo.build(), bo);
    }

    @Override
    public R<String> audit(Long id, Long status) {
        if (status == null || (status != 1L && status != 2L)) {
            return R.fail("审核状态参数有误，仅支持1通过/2拒绝");
        }
        CourseClassEntity entity = courseClassMapper.selectById(id);
        if (entity == null || (entity.getDeleted() != null && entity.getDeleted() == 1L)) {
            return R.fail("教学班不存在");
        }
        entity.setStatus(status);
        entity.setUpdateTime(new Date());
        courseClassMapper.updateById(entity);
        return R.ok(status == 1L ? "审核通过，课程已开课" : "已拒绝该开课申请");
    }

    @Override
    public R<String> stopOpen(Long id) {
        CourseClassEntity entity = courseClassMapper.selectById(id);
        if (entity == null || (entity.getDeleted() != null && entity.getDeleted() == 1L)) {
            return R.fail("教学班不存在");
        }
        entity.setStatus(3L);
        entity.setUpdateTime(new Date());
        courseClassMapper.updateById(entity);
        return R.ok("停开成功");
    }

    @Override
    public R<String> update(CourseClassUpdateBo bo) {
        CourseClassEntity entity = courseClassMapper.selectById(bo.getId());
        if (entity == null || (entity.getDeleted() != null && entity.getDeleted() == 1L)) {
            return R.fail("教学班不存在");
        }
        // 容量不能小于当前已选人数
        if (bo.getCapacity() != null && entity.getSelectedCount() != null
                && bo.getCapacity() < entity.getSelectedCount()) {
            R.serviceException("容量不能小于当前已选人数");
        }
        // 教室存在校验
        if (bo.getClassroomId() != null && courseClassMapper.countClassroomById(bo.getClassroomId()) <= 0) {
            return R.fail("教室不存在");
        }
        if (bo.getClassroomId() != null) {
            entity.setClassroomId(bo.getClassroomId());
        }
        if (bo.getCapacity() != null) {
            entity.setCapacity(bo.getCapacity());
        }
        if (bo.getWeekStart() != null) {
            entity.setWeekStart(bo.getWeekStart());
        }
        if (bo.getWeekEnd() != null) {
            entity.setWeekEnd(bo.getWeekEnd());
        }
        if (StrUtil.isNotBlank(bo.getExamType())) {
            entity.setExamType(bo.getExamType());
        }
        entity.setUpdateTime(new Date());
        courseClassMapper.updateById(entity);
        return R.ok("修改成功");
    }

    @Override
    public R<String> apply(CourseClassApplyBo bo) {
        LoginUserDO loginUser = LoginHelper.getLoginUser();
        // 课程必须存在
        CourseEntity course = courseMapper.selectById(bo.getCourseId());
        if (course == null || (course.getDeleted() != null && course.getDeleted() == 1L)) {
            R.serviceException("课程不存在");
        }
        // 学期必须存在
        if (courseClassMapper.countSemesterById(bo.getSemesterId()) <= 0) {
            R.serviceException("学期不存在");
        }
        // 教室必须存在
        if (bo.getClassroomId() != null && courseClassMapper.countClassroomById(bo.getClassroomId()) <= 0) {
            R.serviceException("教室不存在");
        }
        // 排课时间基础校验
        checkScheduleParam(bo.getSchedules());
        // 同一学期同一教师同一时间段不可重复排课
        checkScheduleConflict(loginUser.getId(), bo.getSemesterId(), null, bo.getSchedules());
        // 生成教学班编号：课程编码-两位序号
        Long count = courseClassMapper.selectCount(new LambdaQueryWrapper<CourseClassEntity>()
                .eq(CourseClassEntity::getCourseId, bo.getCourseId())
                .eq(CourseClassEntity::getDeleted, 0L));
        String classCode = course.getCourseCode() + "-" + String.format("%02d", count + 1);
        // 创建教学班（待审核）
        CourseClassEntity entity = new CourseClassEntity();
        entity.setClassCode(classCode);
        entity.setCourseId(bo.getCourseId());
        entity.setSemesterId(bo.getSemesterId());
        entity.setTeacherId(loginUser.getId());
        entity.setClassroomId(bo.getClassroomId());
        entity.setCapacity(bo.getCapacity());
        entity.setSelectedCount(0);
        entity.setWeekStart(bo.getWeekStart());
        entity.setWeekEnd(bo.getWeekEnd());
        entity.setExamType(bo.getExamType());
        entity.setApplyReason(bo.getApplyReason());
        entity.setStatus(0L);
        Date now = new Date();
        entity.setCreateTime(now);
        entity.setUpdateTime(now);
        entity.setDeleted(0L);
        courseClassMapper.insert(entity);
        // 保存排课时间
        saveSchedules(entity.getId(), bo.getClassroomId(), bo.getSchedules());
        return R.ok("开课申请提交成功，等待审核");
    }

    @Override
    public R<String> updateSchedule(CourseClassScheduleUpdateBo bo) {
        LoginUserDO loginUser = LoginHelper.getLoginUser();
        CourseClassEntity entity = courseClassMapper.selectById(bo.getId());
        if (entity == null || (entity.getDeleted() != null && entity.getDeleted() == 1L)) {
            R.serviceException("教学班不存在");
        }
        // 仅能操作自己名下的教学班
        if (!entity.getTeacherId().equals(loginUser.getId())) {
            R.serviceException("无权操作该教学班");
        }
        // 排课时间基础校验
        checkScheduleParam(bo.getSchedules());
        // 排课冲突校验（排除自身）
        checkScheduleConflict(loginUser.getId(), entity.getSemesterId(), entity.getId(), bo.getSchedules());
        // 整班重存排课时间
        classScheduleMapper.delete(new LambdaQueryWrapper<ClassScheduleEntity>()
                .eq(ClassScheduleEntity::getCourseClassId, entity.getId()));
        saveSchedules(entity.getId(), entity.getClassroomId(), bo.getSchedules());
        entity.setUpdateTime(new Date());
        courseClassMapper.updateById(entity);
        return R.ok("排课时间修改成功");
    }

    @Override
    public R<CourseClassDetailVo> getDetail(Long id) {
        CourseClassDetailVo vo = courseClassMapper.selectCourseClassById(id);
        if (vo == null) {
            return R.fail("教学班不存在");
        }
        // 查询排课时间
        List<ClassScheduleEntity> schedules = classScheduleMapper.selectList(new LambdaQueryWrapper<ClassScheduleEntity>()
                .eq(ClassScheduleEntity::getCourseClassId, id)
                .orderByAsc(ClassScheduleEntity::getDayOfWeek)
                .orderByAsc(ClassScheduleEntity::getStartSection));
        vo.setSchedules(BeanCopyUtils.copyList(schedules, ClassScheduleVo.class));
        return R.ok(vo);
    }

    /**
     * 排课时间基础校验（结束节次不能早于开始节次）
     */
    private void checkScheduleParam(List<ClassScheduleBo> schedules) {
        for (ClassScheduleBo schedule : schedules) {
            if (schedule.getEndSection() < schedule.getStartSection()) {
                R.serviceException("排课时间有误：结束节次不能早于开始节次");
            }
        }
    }

    /**
     * 校验同一学期同一教师同一时间段（按 day+节次重叠判断）不可重复排课
     *
     * @param excludeClassId 需要排除的教学班id（修改排课时排除自身），可为null
     */
    private void checkScheduleConflict(Long teacherId, Long semesterId, Long excludeClassId,
                                       List<ClassScheduleBo> schedules) {
        // 查询该教师该学期所有待审核/开课中的教学班
        List<CourseClassEntity> classes = courseClassMapper.selectList(new LambdaQueryWrapper<CourseClassEntity>()
                .eq(CourseClassEntity::getTeacherId, teacherId)
                .eq(CourseClassEntity::getSemesterId, semesterId)
                .in(CourseClassEntity::getStatus, 0L, 1L)
                .ne(excludeClassId != null, CourseClassEntity::getId, excludeClassId));
        if (CollUtil.isEmpty(classes)) {
            return;
        }
        // 查询这些教学班的排课时间
        List<ClassScheduleEntity> exists = classScheduleMapper.selectList(new LambdaQueryWrapper<ClassScheduleEntity>()
                .in(ClassScheduleEntity::getCourseClassId,
                        classes.stream().map(CourseClassEntity::getId).toList()));
        // 节次重叠即冲突
        for (ClassScheduleEntity exist : exists) {
            for (ClassScheduleBo schedule : schedules) {
                if (exist.getDayOfWeek().equals(schedule.getDayOfWeek())
                        && exist.getStartSection() <= schedule.getEndSection()
                        && schedule.getStartSection() <= exist.getEndSection()) {
                    R.serviceException("与您已排课程时间冲突");
                }
            }
        }
    }

    /**
     * 保存排课时间
     */
    private void saveSchedules(Long courseClassId, Long classroomId, List<ClassScheduleBo> schedules) {
        List<ClassScheduleEntity> list = schedules.stream().map(schedule -> {
            ClassScheduleEntity entity = new ClassScheduleEntity();
            entity.setCourseClassId(courseClassId);
            entity.setDayOfWeek(schedule.getDayOfWeek());
            entity.setStartSection(schedule.getStartSection());
            entity.setEndSection(schedule.getEndSection());
            entity.setClassroomId(classroomId);
            return entity;
        }).toList();
        classScheduleMapper.insertBatch(list);
    }
}
