package com.dxxkxt.teaching.bo.score;

import com.dxxkxt.common.mybatisPlus.page.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 管理端成绩分页参数
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "管理端成绩分页参数")
public class AdminScorePageBo extends PageParam {

    private static final long serialVersionUID = 1L;

    @Schema(description = "学期ID（可空）")
    private Long semesterId;

    @Schema(description = "课程ID（可空）")
    private Long courseId;

    @Schema(description = "学生姓名（模糊，可空）")
    private String studentName;
}
