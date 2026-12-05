package com.dxxkxt.teaching.bo.evaluation;

import com.dxxkxt.common.mybatisPlus.page.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 学生本人评教分页参数
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "学生本人评教分页参数")
public class MyEvaluationPageBo extends PageParam {

    private static final long serialVersionUID = 1L;
}
