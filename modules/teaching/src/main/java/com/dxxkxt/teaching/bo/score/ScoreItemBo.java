package com.dxxkxt.teaching.bo.score;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 成绩录入项
 */
@Data
@Schema(description = "成绩录入项")
public class ScoreItemBo implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "学生用户ID", required = true)
    @NotNull(message = "学生ID不能为空")
    private Long studentId;

    @Schema(description = "百分制成绩")
    private BigDecimal score;
}
