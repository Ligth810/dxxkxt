package com.dxxkxt.course.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dxxkxt.course.bo.courseClass.CourseClassApplyBo;
import com.dxxkxt.course.bo.courseClass.CourseClassPageBo;
import com.dxxkxt.course.bo.courseClass.CourseClassScheduleUpdateBo;
import com.dxxkxt.course.bo.courseClass.CourseClassUpdateBo;
import com.dxxkxt.course.vo.courseClass.CourseClassDetailVo;
import com.dxxkxt.course.vo.courseClass.CourseClassPageVo;
import com.dxxkxt.common.core.domain.R;

/**
 * 教学班服务
 */
public interface CourseClassService {

    /**
     * 管理员分页查询教学班（支持课程名/教师名/学期/状态/教学班编号筛选）
     */
    Page<CourseClassPageVo> selectPage(CourseClassPageBo bo);

    /**
     * 教师分页查询自己名下教学班
     */
    Page<CourseClassPageVo> selectMy(CourseClassPageBo bo);

    /**
     * 管理员审核开课申请（status 1通过/2拒绝）
     */
    R<String> audit(Long id, Long status);

    /**
     * 管理员停开教学班（置3）
     */
    R<String> stopOpen(Long id);

    /**
     * 管理员修改教学班基本信息（容量/教室/周次/考核方式）
     */
    R<String> update(CourseClassUpdateBo bo);

    /**
     * 教师开课申请（创建教学班 status=0 并保存排课时间）
     */
    R<String> apply(CourseClassApplyBo bo);

    /**
     * 教师修改排课时间（整班重存）
     */
    R<String> updateSchedule(CourseClassScheduleUpdateBo bo);

    /**
     * 教学班详情（含课程信息/教师姓名/学期名/教室名/排课时间/已选人数）
     */
    R<CourseClassDetailVo> getDetail(Long id);
}
