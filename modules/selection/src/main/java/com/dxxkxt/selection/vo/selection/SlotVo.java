package com.dxxkxt.selection.vo.selection;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * 时间片（用于冲突检测的内部载体，含周次信息）
 */
@Data
@Schema(description = "上课时间片（含周次）")
public class SlotVo implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "星期：1-7")
    private Integer dayOfWeek;
    @Schema(description = "开始节次")
    private Integer startSection;
    @Schema(description = "结束节次")
    private Integer endSection;
    @Schema(description = "起始周")
    private Integer weekStart;
    @Schema(description = "结束周")
    private Integer weekEnd;
}
