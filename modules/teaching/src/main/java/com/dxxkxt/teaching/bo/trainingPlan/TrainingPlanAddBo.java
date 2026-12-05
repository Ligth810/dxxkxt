package com.dxxkxt.teaching.bo.trainingPlan;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 新增培养方案参数
 */
@Data
@Schema(description = "新增培养方案参数")
public class TrainingPlanAddBo implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "方案名称", required = true)
    @NotBlank(message = "方案名称不能为空")
    private String planName;

    @Schema(description = "专业ID", required = true)
    @NotNull(message = "专业ID不能为空")
    private Long majorId;

    @Schema(description = "适用年级")
    private String grade;

    @Schema(description = "毕业总学分要求")
    private BigDecimal totalCredit;
}
