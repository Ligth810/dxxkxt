package com.dxxkxt.teaching.bo.trainingPlan;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;

/**
 * 查询培养方案课程参数
 */
@Data
@Schema(description = "查询培养方案课程参数")
public class PlanCourseQueryBo implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "培养方案ID", required = true)
    @NotNull(message = "培养方案ID不能为空")
    private Long planId;
}
