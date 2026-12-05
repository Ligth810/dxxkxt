package com.dxxkxt.teaching.bo.trainingPlan;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 保存培养方案课程参数（先删后插）
 */
@Data
@Schema(description = "保存培养方案课程参数")
public class PlanCourseSaveBo implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "培养方案ID", required = true)
    @NotNull(message = "培养方案ID不能为空")
    private Long planId;

    @Schema(description = "课程列表")
    @Valid
    private List<PlanCourseItemBo> courses;
}
