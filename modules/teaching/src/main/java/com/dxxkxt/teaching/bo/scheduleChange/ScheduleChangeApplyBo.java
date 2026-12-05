package com.dxxkxt.teaching.bo.scheduleChange;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;

/**
 * 调停课申请参数
 */
@Data
@Schema(description = "调停课申请参数")
public class ScheduleChangeApplyBo implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "教学班ID", required = true)
    @NotNull(message = "教学班ID不能为空")
    private Long courseClassId;

    @Schema(description = "类型：1调课 2停课", required = true)
    @NotNull(message = "类型不能为空")
    @Min(value = 1, message = "类型只能是1调课或2停课")
    @Max(value = 2, message = "类型只能是1调课或2停课")
    private Long type;

    @Schema(description = "原上课时间描述")
    private String originDesc;

    @Schema(description = "调整后时间描述（调课必填）")
    private String newDesc;

    @Schema(description = "原因")
    private String reason;
}
