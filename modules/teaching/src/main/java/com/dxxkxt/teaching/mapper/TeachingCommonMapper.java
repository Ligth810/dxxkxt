package com.dxxkxt.teaching.mapper;

import com.dxxkxt.teaching.vo.score.StudentCourseScoreVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 教学模块通用联查Mapper（用户/选课记录等无实体表的简单查询）
 */
@Mapper
public interface TeachingCommonMapper {

    /**
     * 查询用户专业ID
     */
    @Select("SELECT major_id FROM user WHERE id = #{userId}")
    Long selectUserMajorId(@Param("userId") Long userId);

    /**
     * 查询专业名称
     */
    @Select("SELECT major_name FROM major WHERE id = #{majorId}")
    String selectMajorName(@Param("majorId") Long majorId);

    /**
     * 按学号查询用户ID
     */
    @Select("SELECT id FROM user WHERE student_no = #{studentNo} LIMIT 1")
    Long selectUserIdByStudentNo(@Param("studentNo") String studentNo);

    /**
     * 统计学生是否已选修某教学班（选课记录 status=1）
     */
    @Select("SELECT COUNT(1) FROM selection_record WHERE student_id = #{studentId} AND course_class_id = #{courseClassId} AND status = 1")
    Long countStudentSelection(@Param("studentId") Long studentId, @Param("courseClassId") Long courseClassId);

    /**
     * 查询教学班全部选课学生ID（选课记录 status=1）
     */
    @Select("SELECT student_id FROM selection_record WHERE course_class_id = #{courseClassId} AND status = 1")
    List<Long> selectClassStudentIds(@Param("courseClassId") Long courseClassId);

    /**
     * 学生各课程最好成绩（已提交，按课程分组取最高分）
     */
    @Select("SELECT course_id AS courseId, MAX(score) AS score FROM score " +
            "WHERE student_id = #{studentId} AND status = 1 AND score IS NOT NULL " +
            "GROUP BY course_id")
    List<StudentCourseScoreVo> selectStudentBestScores(@Param("studentId") Long studentId);
}
