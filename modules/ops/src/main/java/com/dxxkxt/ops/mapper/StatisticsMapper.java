package com.dxxkxt.ops.mapper;

import com.dxxkxt.ops.vo.statistics.ClassSelectionVo;
import com.dxxkxt.ops.vo.statistics.CourseTypeStatVo;
import com.dxxkxt.ops.vo.statistics.DailyCountVo;
import com.dxxkxt.ops.vo.statistics.DeptStudentVo;
import com.dxxkxt.ops.vo.statistics.RoundStatusVo;
import com.dxxkxt.ops.vo.statistics.ScoreSegmentVo;
import com.dxxkxt.ops.vo.statistics.TeacherLoadVo;
import com.dxxkxt.ops.vo.statistics.TeacherRatingVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

/**
 * 统计大屏 Mapper（全部走 XML JOIN/GROUP BY）
 */
@Mapper
public interface StatisticsMapper {

    /**
     * 查询学期ID（isCurrent=1 查当前学期，否则按ID查）
     */
    Long selectSemesterId(@Param("semesterId") Long semesterId, @Param("isCurrent") Long isCurrent);

    /**
     * 查询学期名称
     */
    String selectSemesterName(@Param("semesterId") Long semesterId);

    /**
     * 按用户类型统计用户数
     */
    Long countUser(@Param("userTypeDm") Long userTypeDm);

    /**
     * 统计课程数
     */
    Long countCourse();

    /**
     * 统计教学班数
     */
    Long countCourseClass();

    /**
     * 统计指定学期有效选课记录数（status=1）
     */
    Long countSelectionBySemester(@Param("semesterId") Long semesterId);

    /**
     * 统计公告数
     */
    Long countNotice();

    /**
     * 指定学期各教学班已选人数Top10
     */
    List<ClassSelectionVo> selectClassSelectionTop(@Param("semesterId") Long semesterId);

    /**
     * 起始时间之后的选课记录按天分组统计
     */
    List<DailyCountVo> selectDailySelection(@Param("startTime") Date startTime);

    /**
     * 各院系学生数
     */
    List<DeptStudentVo> selectDeptStudentCount();

    /**
     * 各分数段人数（已提交成绩）
     */
    List<ScoreSegmentVo> selectScoreDistribution();

    /**
     * 课程类型分布
     */
    List<CourseTypeStatVo> selectCourseTypeStat();

    /**
     * 当前进行中/最近的选课轮次
     */
    RoundStatusVo selectCurrentRound();

    /**
     * 指定轮次有效选课记录数（status=1）
     */
    Long countSelectionByRound(@Param("roundId") Long roundId);

    /**
     * 指定学期教师课程负载Top5
     */
    List<TeacherLoadVo> selectTeacherLoadTop(@Param("semesterId") Long semesterId);

    /**
     * 教师评教均分Top5
     */
    List<TeacherRatingVo> selectTeacherRatingTop();
}
