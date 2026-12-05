package com.dxxkxt.teaching.mapper;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dxxkxt.common.mybatisPlus.mapper.BaseMapperPlus;
import com.dxxkxt.teaching.entity.ScoreEntity;
import com.dxxkxt.teaching.vo.score.AdminScoreVo;
import com.dxxkxt.teaching.vo.score.ClassStudentScoreVo;
import com.dxxkxt.teaching.vo.score.MyScoreVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 成绩Mapper
 */
@Mapper
public interface ScoreMapper extends BaseMapperPlus<ScoreMapper, ScoreEntity> {

    /**
     * 查询教学班学生名单及成绩（选课记录 status=1 联查用户，LEFT JOIN 成绩）
     */
    List<ClassStudentScoreVo> selectClassStudents(@Param("courseClassId") Long courseClassId);

    /**
     * 学生本人已提交成绩分页
     */
    Page<MyScoreVo> selectMyScorePage(Page<MyScoreVo> page, @Param("studentId") Long studentId, @Param("semesterId") Long semesterId);

    /**
     * 管理端全量成绩分页
     */
    Page<AdminScoreVo> selectAdminScorePage(Page<AdminScoreVo> page, @Param("semesterId") Long semesterId,
                                            @Param("courseId") Long courseId, @Param("studentName") String studentName);

    /**
     * 学生本人已提交成绩行（GPA统计用，排除未录入分数的记录）
     */
    List<MyScoreVo> selectStudentScoreRows(@Param("studentId") Long studentId);
}
