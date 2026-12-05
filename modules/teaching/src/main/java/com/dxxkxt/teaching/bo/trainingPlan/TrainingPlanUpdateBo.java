package com.dxxkxt.teaching.bo.trainingPlan;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 修改培养方案参数
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "修改培养方案参数")
public class TrainingPlanUpdateBo extends TrainingPlanAddBo {

    private static final long serialVersionUID = 1L;

    @Schema(description = "方案ID", required = true)
    @NotNull(message = "方案ID不能为空")
    private Long id;
}
