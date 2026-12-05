package com.dxxkxt.teaching.vo.timetable;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 课表格子VO
 */
@Data
@Schema(description = "课表格子")
public class TimetableVo {

    @Schema(description = "教学班ID")
    private Long courseClassId;

    @Schema(description = "课程名称")
    private String courseName;

    @Schema(description = "教师姓名")
    private String teacherName;

    @Schema(description = "教室名称")
    private String roomName;

    @Schema(description = "星期：1-7（周一到周日）")
    private Integer dayOfWeek;

    @Schema(description = "开始节次")
    private Integer startSection;

    @Schema(description = "结束节次")
    private Integer endSection;

    @Schema(description = "起始周")
    private Integer weekStart;

    @Schema(description = "结束周")
    private Integer weekEnd;

    @Schema(description = "教学班编号")
    private String classCode;
}
