package com.dxxkxt.teaching.service.impl;

import com.dxxkxt.common.core.domain.R;
import com.dxxkxt.common.satoken.utils.LoginHelper;
import com.dxxkxt.teaching.bo.timetable.TimetableMyBo;
import com.dxxkxt.teaching.mapper.TeachingCourseClassMapper;
import com.dxxkxt.teaching.service.TimetableService;
import com.dxxkxt.teaching.vo.timetable.TimetableVo;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 课表服务实现
 */
@Service
@Transactional(readOnly = true)
public class TimetableServiceImpl implements TimetableService {

    @Resource
    private TeachingCourseClassMapper teachingCourseClassMapper;

    @Override
    public R<List<TimetableVo>> myTimetable(TimetableMyBo bo) {
        Long studentId = LoginHelper.getLoginUser().getId();
        // semesterId 为空时由 SQL 回退到当前学期
        Long semesterId = bo == null ? null : bo.getSemesterId();
        return R.ok(teachingCourseClassMapper.selectStudentTimetable(studentId, semesterId));
    }

    @Override
    public R<List<TimetableVo>> myTeacherTimetable(TimetableMyBo bo) {
        Long teacherId = LoginHelper.getLoginUser().getId();
        Long semesterId = bo == null ? null : bo.getSemesterId();
        return R.ok(teachingCourseClassMapper.selectTeacherTimetable(teacherId, semesterId));
    }
}
