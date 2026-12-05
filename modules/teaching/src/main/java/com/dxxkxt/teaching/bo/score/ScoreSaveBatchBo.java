package com.dxxkxt.teaching.bo.score;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 批量保存成绩（草稿）参数
 */
@Data
@Schema(description = "批量保存成绩参数")
public class ScoreSaveBatchBo implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "教学班ID", required = true)
    @NotNull(message = "教学班ID不能为空")
    private Long courseClassId;

    @Schema(description = "成绩列表", required = true)
    @Valid
    @NotEmpty(message = "成绩列表不能为空")
    private List<ScoreItemBo> scores;
}
