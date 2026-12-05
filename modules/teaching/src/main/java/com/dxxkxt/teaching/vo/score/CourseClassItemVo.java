package com.dxxkxt.teaching.vo.score;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 教学班信息VO（课程/学期联查）
 */
@Data
@Schema(description = "教学班信息")
public class CourseClassItemVo {

    @Schema(description = "教学班ID")
    private Long id;

    @Schema(description = "教学班编号")
    private String classCode;

    @Schema(description = "课程ID")
    private Long courseId;

    @Schema(description = "课程名称")
    private String courseName;

    @Schema(description = "学分")
    private BigDecimal credit;

    @Schema(description = "学期ID")
    private Long semesterId;

    @Schema(description = "学期名称")
    private String semesterName;

    @Schema(description = "授课教师ID")
    private Long teacherId;

    @Schema(description = "已选人数")
    private Integer selectedCount;

    @Schema(description = "容量")
    private Integer capacity;

    @Schema(description = "状态：0待审核 1开课中 2已拒绝 3已停开")
    private Long status;
}
