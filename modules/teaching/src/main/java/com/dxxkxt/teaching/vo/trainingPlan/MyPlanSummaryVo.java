package com.dxxkxt.teaching.vo.trainingPlan;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 学生培养方案完成度汇总VO
 */
@Data
@Schema(description = "培养方案完成度汇总")
public class MyPlanSummaryVo {

    @Schema(description = "必修未完成学分和")
    private BigDecimal requiredCredit;

    @Schema(description = "已获学分和")
    private BigDecimal completedCredits;

    @Schema(description = "毕业总学分要求")
    private BigDecimal totalCredit;

    @Schema(description = "完成百分比")
    private BigDecimal percent;
}
