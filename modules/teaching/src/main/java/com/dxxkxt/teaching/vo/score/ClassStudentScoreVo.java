package com.dxxkxt.teaching.vo.score;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 教学班学生成绩VO
 */
@Data
@Schema(description = "教学班学生成绩")
public class ClassStudentScoreVo {

    @Schema(description = "学生用户ID")
    private Long studentId;

    @Schema(description = "学号")
    private String studentNo;

    @Schema(description = "学生姓名")
    private String studentName;

    @Schema(description = "班级名称")
    private String clazzName;

    @Schema(description = "成绩记录ID")
    private Long scoreId;

    @Schema(description = "百分制成绩")
    private BigDecimal score;

    @Schema(description = "绩点")
    private BigDecimal gpaPoint;

    @Schema(description = "等级")
    private String gradeLevel;

    @Schema(description = "成绩状态：null未录入 0草稿 1已提交")
    private Long scoreStatus;
}
