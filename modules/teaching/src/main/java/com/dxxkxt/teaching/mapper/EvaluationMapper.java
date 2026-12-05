package com.dxxkxt.teaching.mapper;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dxxkxt.common.mybatisPlus.mapper.BaseMapperPlus;
import com.dxxkxt.teaching.entity.EvaluationEntity;
import com.dxxkxt.teaching.vo.evaluation.EvaluationSummaryVo;
import com.dxxkxt.teaching.vo.evaluation.EvaluationVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 评教Mapper
 */
@Mapper
public interface EvaluationMapper extends BaseMapperPlus<EvaluationMapper, EvaluationEntity> {

    /**
     * 学生本人已评列表分页
     */
    Page<EvaluationVo> selectStudentMyPage(Page<EvaluationVo> page, @Param("studentId") Long studentId);

    /**
     * 教师评教列表分页（可按教学班筛选）
     */
    Page<EvaluationVo> selectTeacherPage(Page<EvaluationVo> page, @Param("teacherId") Long teacherId, @Param("courseClassId") Long courseClassId);

    /**
     * 管理端全量评教分页
     */
    Page<EvaluationVo> selectAdminPage(Page<EvaluationVo> page);

    /**
     * 教师各教学班评教汇总
     */
    List<EvaluationSummaryVo> selectTeacherSummary(@Param("teacherId") Long teacherId);
}
