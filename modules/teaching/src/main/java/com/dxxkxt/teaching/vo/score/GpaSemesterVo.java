package com.dxxkxt.teaching.vo.score;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 按学期GPA统计VO
 */
@Data
@Schema(description = "按学期GPA统计")
public class GpaSemesterVo {

    @Schema(description = "学期ID")
    private Long semesterId;

    @Schema(description = "学期名称")
    private String semesterName;

    @Schema(description = "已获学分（仅及格课程）")
    private BigDecimal credits;

    @Schema(description = "平均分")
    private BigDecimal avgScore;

    @Schema(description = "加权绩点")
    private BigDecimal gpa;
}
