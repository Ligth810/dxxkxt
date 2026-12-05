package com.dxxkxt.teaching.bo.evaluation;

import com.dxxkxt.common.mybatisPlus.page.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 教师评教列表分页参数
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "教师评教列表分页参数")
public class TeacherEvaluationPageBo extends PageParam {

    private static final long serialVersionUID = 1L;

    @Schema(description = "教学班ID", required = true)
    @NotNull(message = "教学班ID不能为空")
    private Long courseClassId;
}
