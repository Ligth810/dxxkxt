package com.dxxkxt.teaching.vo.score;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 学生GPA汇总VO
 */
@Data
@Schema(description = "学生GPA汇总")
public class GpaSummaryVo {

    @Schema(description = "按学期分组列表")
    private List<GpaSemesterVo> semesters;

    @Schema(description = "总GPA（加权绩点）")
    private BigDecimal gpaOverall;

    @Schema(description = "总已获学分（仅及格课程）")
    private BigDecimal creditsOverall;
}
