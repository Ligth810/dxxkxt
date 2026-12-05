package com.dxxkxt.basic.mapper;

import com.dxxkxt.basic.entity.MajorEntity;
import com.dxxkxt.basic.vo.MajorVo;
import com.dxxkxt.common.mybatisPlus.mapper.BaseMapperPlus;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import java.util.List;

/**
 * 专业 Mapper
 */
@Mapper
public interface MajorMapper extends BaseMapperPlus<MajorMapper, MajorEntity> {

    /**
     * 查询专业下拉列表（含院系名称）
     */
    List<MajorVo> selectMajorVoList();

    /**
     * 统计该专业下的班级数量
     */
    @Select("select count(*) from clazz where major_id = #{majorId} and deleted = 0")
    long countClazzByMajorId(@Param("majorId") Long majorId);

    /**
     * 统计该专业下的学生数量
     */
    @Select("select count(*) from user where major_id = #{majorId} and deleted = 0")
    long countUserByMajorId(@Param("majorId") Long majorId);

    /**
     * 统计引用该专业的培养方案数量
     */
    @Select("select count(*) from training_plan where major_id = #{majorId} and deleted = 0")
    long countPlanByMajorId(@Param("majorId") Long majorId);
}
