package com.dxxkxt.ops.vo.statistics;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 监控大屏数据 VO
 */
@Data
@Schema(description = "监控大屏数据")
public class DashboardVo implements Serializable {

    private static final long serialVersionUID = -1L;

    @Schema(description = "学期ID")
    private Long semesterId;
    @Schema(description = "学期名称")
    private String semesterName;

    @Schema(description = "总量统计")
    private UserStatsVo userStats;
    @Schema(description = "教学班选课人数Top10")
    private List<ClassSelectionVo> selectionByCourseClass;
    @Schema(description = "近14天每日新增选课记录数")
    private List<DailyCountVo> selectionTrend;
    @Schema(description = "各院系学生数")
    private List<DeptStudentVo> deptStudentCount;
    @Schema(description = "成绩分数段人数分布")
    private List<ScoreSegmentVo> scoreDistribution;
    @Schema(description = "课程类型分布")
    private List<CourseTypeStatVo> courseTypeStat;
    @Schema(description = "当前进行中/最近选课轮次")
    private RoundStatusVo roundStatus;
    @Schema(description = "教师课程数Top5")
    private List<TeacherLoadVo> teacherLoad;
    @Schema(description = "教师评教均分Top5")
    private List<TeacherRatingVo> evaluationAvg;
}
