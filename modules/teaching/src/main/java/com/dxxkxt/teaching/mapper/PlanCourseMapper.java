package com.dxxkxt.teaching.mapper;

import com.dxxkxt.common.mybatisPlus.mapper.BaseMapperPlus;
import com.dxxkxt.teaching.entity.PlanCourseEntity;
import com.dxxkxt.teaching.vo.trainingPlan.PlanCourseVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 培养方案课程Mapper
 */
@Mapper
public interface PlanCourseMapper extends BaseMapperPlus<PlanCourseMapper, PlanCourseEntity> {

    /**
     * 查询培养方案课程列表（联查课程库）
     */
    @Select("SELECT pc.id, pc.course_id AS courseId, c.course_name AS courseName, c.credit, " +
            "pc.course_type AS courseType, pc.suggest_term AS suggestTerm " +
            "FROM plan_course pc JOIN course c ON pc.course_id = c.id " +
            "WHERE pc.plan_id = #{planId} " +
            "ORDER BY pc.suggest_term, pc.id")
    List<PlanCourseVo> selectPlanCourses(@Param("planId") Long planId);
}
