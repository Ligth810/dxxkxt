package com.dxxkxt.teaching.bo.trainingPlan;

import com.dxxkxt.common.mybatisPlus.page.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 培养方案分页参数
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "培养方案分页参数")
public class TrainingPlanPageBo extends PageParam {

    private static final long serialVersionUID = 1L;

    @Schema(description = "方案名称（模糊，可空）")
    private String planName;

    @Schema(description = "专业ID（可空）")
    private Long majorId;
}
