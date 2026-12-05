package com.dxxkxt.course.mapper;

import com.dxxkxt.course.entity.PrerequisiteEntity;
import com.dxxkxt.course.vo.prerequisite.PreCourseVo;
import com.dxxkxt.common.mybatisPlus.mapper.BaseMapperPlus;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 先修课关系 Mapper
 */
@Mapper
public interface PrerequisiteMapper extends BaseMapperPlus<PrerequisiteMapper, PrerequisiteEntity> {

    /**
     * 查询某课程的先修课列表（联查课程信息）
     */
    List<PreCourseVo> selectPreCourseList(@Param("courseId") Long courseId);
}
