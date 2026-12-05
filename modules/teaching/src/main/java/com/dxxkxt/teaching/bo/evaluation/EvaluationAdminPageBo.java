package com.dxxkxt.teaching.bo.evaluation;

import com.dxxkxt.common.mybatisPlus.page.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 管理端评教分页参数
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "管理端评教分页参数")
public class EvaluationAdminPageBo extends PageParam {

    private static final long serialVersionUID = 1L;
}
