package com.dxxkxt.basic.mapper;

import com.dxxkxt.basic.entity.ClazzEntity;
import com.dxxkxt.basic.vo.ClazzVo;
import com.dxxkxt.common.mybatisPlus.mapper.BaseMapperPlus;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import java.util.List;

/**
 * 班级 Mapper
 */
@Mapper
public interface ClazzMapper extends BaseMapperPlus<ClazzMapper, ClazzEntity> {

    /**
     * 查询班级下拉列表（含专业名称）
     */
    List<ClazzVo> selectClazzVoList();

    /**
     * 统计该班级下的学生数量
     */
    @Select("select count(*) from user where clazz_id = #{clazzId} and deleted = 0")
    long countUserByClazzId(@Param("clazzId") Long clazzId);
}
