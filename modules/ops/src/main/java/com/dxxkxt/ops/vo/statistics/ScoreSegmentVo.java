package com.dxxkxt.ops.vo.statistics;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 成绩分数段人数 VO
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "成绩分数段人数")
public class ScoreSegmentVo implements Serializable {

    private static final long serialVersionUID = -1L;

    @Schema(description = "分数段：&lt;60、60-69、70-79、80-89、90-100")
    private String segment;
    @Schema(description = "人数")
    private Long count;
}
