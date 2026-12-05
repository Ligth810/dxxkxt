package com.dxxkxt.teaching.bo.scheduleChange;

import com.dxxkxt.common.mybatisPlus.page.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 管理端调停课分页参数
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "管理端调停课分页参数")
public class ScheduleChangeAdminPageBo extends PageParam {

    private static final long serialVersionUID = 1L;

    @Schema(description = "状态：0待审核 1通过 2拒绝（可空）")
    private Long status;
}
