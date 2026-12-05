package com.dxxkxt.teaching.bo.trainingPlan;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;

/**
 * 培养方案课程项
 */
@Data
@Schema(description = "培养方案课程项")
public class PlanCourseItemBo implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "课程ID", required = true)
    @NotNull(message = "课程ID不能为空")
    private Long courseId;

    @Schema(description = "课程类型：0必修 1选修 2通识")
    private Long courseType;

    @Schema(description = "建议修读学期（第几学期）")
    private Integer suggestTerm;
}
