package com.dxxkxt.teaching.vo.evaluation;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 教师评教汇总VO
 */
@Data
@Schema(description = "教师评教汇总")
public class EvaluationSummaryVo {

    @Schema(description = "教学班ID")
    private Long courseClassId;

    @Schema(description = "教学班编号")
    private String classCode;

    @Schema(description = "课程名称")
    private String courseName;

    @Schema(description = "平均评分")
    private BigDecimal avgRating;

    @Schema(description = "评教人数")
    private Long count;
}
