package com.dxxkxt.teaching.vo.score;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * 学生课程成绩行VO（培养方案完成度/统计用）
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "学生课程成绩行")
public class StudentCourseScoreVo {

    @Schema(description = "课程ID")
    private Long courseId;

    @Schema(description = "最好成绩")
    private BigDecimal score;
}
