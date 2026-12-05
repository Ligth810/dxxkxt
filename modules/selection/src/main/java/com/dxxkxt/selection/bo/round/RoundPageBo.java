package com.dxxkxt.selection.bo.round;

import com.dxxkxt.common.mybatisPlus.page.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "选课轮次分页查询参数")
public class RoundPageBo extends PageParam {

    private static final long serialVersionUID = 1L;

    @Schema(description = "学期ID")
    private Long semesterId;
    @Schema(description = "轮次类型：1预选 2补选 3退改选")
    private Long roundType;
    @Schema(description = "状态：0未开始 1进行中 2已结束")
    private Long status;
    @Schema(description = "轮次名称关键字")
    private String name;
}
