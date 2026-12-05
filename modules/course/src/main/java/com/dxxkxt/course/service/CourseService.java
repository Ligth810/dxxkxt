package com.dxxkxt.course.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dxxkxt.course.bo.course.CoursePageBo;
import com.dxxkxt.course.bo.course.CourseSaveBo;
import com.dxxkxt.course.vo.course.CourseListVo;
import com.dxxkxt.course.vo.course.CoursePageVo;
import com.dxxkxt.common.core.domain.R;
import java.util.List;

/**
 * 课程库服务
 */
public interface CourseService {

    /**
     * 分页查询课程（支持课程名/编码/类型/院系筛选）
     */
    Page<CoursePageVo> selectPage(CoursePageBo bo);

    /**
     * 根据id查询课程（含院系名称）
     */
    R<CoursePageVo> getById(Long id);

    /**
     * 新增课程
     */
    R<String> add(CourseSaveBo bo);

    /**
     * 修改课程
     */
    R<String> update(CourseSaveBo bo);

    /**
     * 删除课程（逻辑删除）
     */
    R<String> delete(Long id);

    /**
     * 查询全部未删除课程（下拉框）
     */
    List<CourseListVo> listAll();
}
