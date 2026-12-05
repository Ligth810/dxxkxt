package com.dxxkxt.course.mapper;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dxxkxt.course.bo.courseClass.CourseClassPageBo;
import com.dxxkxt.course.entity.CourseClassEntity;
import com.dxxkxt.course.vo.courseClass.CourseClassDetailVo;
import com.dxxkxt.course.vo.courseClass.CourseClassPageVo;
import com.dxxkxt.common.mybatisPlus.mapper.BaseMapperPlus;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 教学班 Mapper
 */
@Mapper
public interface CourseClassMapper extends BaseMapperPlus<CourseClassMapper, CourseClassEntity> {

    /**
     * 分页查询教学班（联查课程/教师/学期/教室，支持课程名/教师名/学期/状态/教学班编号筛选）
     */
    Page<CourseClassPageVo> selectCourseClassPage(Page<CourseClassPageVo> page, @Param("bo") CourseClassPageBo bo);

    /**
     * 根据id查询教学班详情（联查课程/教师/学期/教室）
     */
    CourseClassDetailVo selectCourseClassById(@Param("id") Long id);

    /**
     * 校验学期是否存在
     */
    @Select("select count(*) from semester where id = #{semesterId} and deleted = 0")
    long countSemesterById(@Param("semesterId") Long semesterId);

    /**
     * 校验教室是否存在
     */
    @Select("select count(*) from classroom where id = #{classroomId} and deleted = 0")
    long countClassroomById(@Param("classroomId") Long classroomId);
}
