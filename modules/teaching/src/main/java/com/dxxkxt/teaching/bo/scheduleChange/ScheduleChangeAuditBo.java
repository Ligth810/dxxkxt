package com.dxxkxt.teaching.bo.scheduleChange;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;

/**
 * 调停课审核参数
 */
@Data
@Schema(description = "调停课审核参数")
public class ScheduleChangeAuditBo implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "申请ID", required = true)
    @NotNull(message = "申请ID不能为空")
    private Long id;

    @Schema(description = "审核状态：1通过 2拒绝", required = true)
    @NotNull(message = "审核状态不能为空")
    @Min(value = 1, message = "审核状态只能是1通过或2拒绝")
    @Max(value = 2, message = "审核状态只能是1通过或2拒绝")
    private Long status;

    @Schema(description = "审核备注")
    private String auditRemark;
}
