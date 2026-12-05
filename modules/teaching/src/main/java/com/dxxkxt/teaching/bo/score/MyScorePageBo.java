package com.dxxkxt.teaching.bo.score;

import com.dxxkxt.common.mybatisPlus.page.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 学生本人成绩分页参数
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "学生本人成绩分页参数")
public class MyScorePageBo extends PageParam {

    private static final long serialVersionUID = 1L;

    @Schema(description = "学期ID（可空）")
    private Long semesterId;
}
