package com.dxxkxt.teaching.vo.score;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 管理端成绩VO
 */
@Data
@Schema(description = "管理端成绩")
public class AdminScoreVo {

    @Schema(description = "成绩记录ID")
    private Long id;

    @Schema(description = "学生用户ID")
    private Long studentId;

    @Schema(description = "学生姓名")
    private String studentName;

    @Schema(description = "学号")
    private String studentNo;

    @Schema(description = "课程名称")
    private String courseName;

    @Schema(description = "教学班编号")
    private String classCode;

    @Schema(description = "百分制成绩")
    private BigDecimal score;

    @Schema(description = "绩点")
    private BigDecimal gpaPoint;

    @Schema(description = "等级")
    private String gradeLevel;

    @Schema(description = "学期名称")
    private String semesterName;

    @Schema(description = "状态：0草稿 1已提交")
    private Long status;

    @Schema(description = "创建时间")
    private Date createTime;
}
