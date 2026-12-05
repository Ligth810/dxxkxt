package com.dxxkxt.teaching.bo.evaluation;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;

/**
 * 提交评教参数
 */
@Data
@Schema(description = "提交评教参数")
public class EvaluationSaveBo implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "教学班ID", required = true)
    @NotNull(message = "教学班ID不能为空")
    private Long courseClassId;

    @Schema(description = "评分：1-5星", required = true)
    @NotNull(message = "评分不能为空")
    @Min(value = 1, message = "评分最低1星")
    @Max(value = 5, message = "评分最高5星")
    private Integer rating;

    @Schema(description = "评语")
    private String content;

    @Schema(description = "是否匿名，0否 1是")
    private Long anonymous;
}
