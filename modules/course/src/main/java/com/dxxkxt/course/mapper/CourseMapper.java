package com.dxxkxt.course.mapper;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dxxkxt.course.bo.course.CoursePageBo;
import com.dxxkxt.course.entity.CourseEntity;
import com.dxxkxt.course.vo.course.CoursePageVo;
import com.dxxkxt.common.mybatisPlus.mapper.BaseMapperPlus;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 课程库 Mapper
 */
@Mapper
public interface CourseMapper extends BaseMapperPlus<CourseMapper, CourseEntity> {

    /**
     * 分页查询课程（联查院系名称，支持课程名/编码/类型/院系筛选）
     */
    Page<CoursePageVo> selectCoursePage(Page<CoursePageVo> page, @Param("bo") CoursePageBo bo);

    /**
     * 根据id查询课程详情（含院系名称）
     */
    CoursePageVo selectCourseById(@Param("id") Long id);
}
