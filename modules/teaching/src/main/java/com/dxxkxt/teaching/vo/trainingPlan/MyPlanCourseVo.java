package com.dxxkxt.teaching.vo.trainingPlan;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 学生培养方案课程VO（含完成状态）
 */
@Data
@Schema(description = "学生培养方案课程")
public class MyPlanCourseVo {

    @Schema(description = "课程ID")
    private Long courseId;

    @Schema(description = "课程名称")
    private String courseName;

    @Schema(description = "学分")
    private BigDecimal credit;

    @Schema(description = "课程类型：0必修 1选修 2通识")
    private Long courseType;

    @Schema(description = "建议修读学期（第几学期）")
    private Integer suggestTerm;

    @Schema(description = "是否已修完（成绩已提交且>=60）")
    private Boolean completed;

    @Schema(description = "最好成绩")
    private BigDecimal score;
}
