package com.dxxkxt.teaching.service;

import com.dxxkxt.common.core.domain.R;
import com.dxxkxt.teaching.bo.timetable.TimetableMyBo;
import com.dxxkxt.teaching.vo.timetable.TimetableVo;

import java.util.List;

/**
 * 课表服务
 */
public interface TimetableService {

    /** 学生本人课表 */
    R<List<TimetableVo>> myTimetable(TimetableMyBo bo);

    /** 教师本人授课课表 */
    R<List<TimetableVo>> myTeacherTimetable(TimetableMyBo bo);
}
