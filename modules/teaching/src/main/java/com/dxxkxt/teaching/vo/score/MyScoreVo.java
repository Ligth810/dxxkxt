package com.dxxkxt.teaching.vo.score;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 学生本人成绩VO
 */
@Data
@Schema(description = "学生成绩")
public class MyScoreVo {

    @Schema(description = "成绩记录ID")
    private Long id;

    @Schema(description = "教学班ID")
    private Long courseClassId;

    @Schema(description = "课程名称")
    private String courseName;

    @Schema(description = "学分")
    private BigDecimal credit;

    @Schema(description = "百分制成绩")
    private BigDecimal score;

    @Schema(description = "绩点")
    private BigDecimal gpaPoint;

    @Schema(description = "等级")
    private String gradeLevel;

    @Schema(description = "学期ID")
    private Long semesterId;

    @Schema(description = "学期名称")
    private String semesterName;
}
