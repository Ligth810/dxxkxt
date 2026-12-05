package com.dxxkxt.teaching.vo.evaluation;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.Date;

/**
 * 评教VO
 */
@Data
@Schema(description = "评教")
public class EvaluationVo {

    @Schema(description = "评教ID")
    private Long id;

    @Schema(description = "教学班ID")
    private Long courseClassId;

    @Schema(description = "课程名称")
    private String courseName;

    @Schema(description = "教学班编号")
    private String classCode;

    @Schema(description = "学生用户ID")
    private Long studentId;

    @Schema(description = "学生姓名（匿名时显示匿名学生）")
    private String studentName;

    @Schema(description = "教师用户ID")
    private Long teacherId;

    @Schema(description = "教师姓名")
    private String teacherName;

    @Schema(description = "评分：1-5星")
    private Integer rating;

    @Schema(description = "评语")
    private String content;

    @Schema(description = "是否匿名，0否 1是")
    private Long anonymous;

    @Schema(description = "创建时间")
    private Date createTime;
}
