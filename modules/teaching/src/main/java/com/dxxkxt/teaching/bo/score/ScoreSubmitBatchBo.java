package com.dxxkxt.teaching.bo.score;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;

/**
 * 提交成绩参数
 */
@Data
@Schema(description = "提交成绩参数")
public class ScoreSubmitBatchBo implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "教学班ID", required = true)
    @NotNull(message = "教学班ID不能为空")
    private Long courseClassId;
}
