package com.dxxkxt.teaching.vo.trainingPlan;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 学生本人培养方案VO
 */
@Data
@Schema(description = "学生本人培养方案")
public class MyTrainingPlanVo {

    @Schema(description = "方案ID")
    private Long id;

    @Schema(description = "方案名称")
    private String planName;

    @Schema(description = "专业ID")
    private Long majorId;

    @Schema(description = "专业名称")
    private String majorName;

    @Schema(description = "适用年级")
    private String grade;

    @Schema(description = "毕业总学分要求")
    private BigDecimal totalCredit;

    @Schema(description = "课程列表")
    private List<MyPlanCourseVo> courses;

    @Schema(description = "完成度汇总")
    private MyPlanSummaryVo summary;
}
