package com.dxxkxt.course.service;

import com.dxxkxt.course.bo.prerequisite.PrerequisiteSetBo;
import com.dxxkxt.course.vo.prerequisite.PreCourseVo;
import com.dxxkxt.common.core.domain.R;
import java.util.List;

/**
 * 先修课服务
 */
public interface PrerequisiteService {

    /**
     * 设置课程先修课（先删后插，校验不能自成环）
     */
    R<String> setPrerequisites(PrerequisiteSetBo bo);

    /**
     * 查询某课程的先修课列表（含课程名/学分）
     */
    R<List<PreCourseVo>> getByCourse(Long courseId);
}
