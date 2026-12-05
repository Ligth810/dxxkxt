package com.dxxkxt.teaching.vo.score;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 成绩分布VO
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "成绩分布")
public class ScoreDistributionVo {

    @Schema(description = "分数段名称")
    private String segment;

    @Schema(description = "分数段下限（含）")
    private Integer minScore;

    @Schema(description = "分数段上限（含）")
    private Integer maxScore;

    @Schema(description = "人数")
    private Long count;
}
