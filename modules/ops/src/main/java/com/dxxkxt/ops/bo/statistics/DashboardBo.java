package com.dxxkxt.ops.bo.statistics;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * 监控大屏查询参数
 */
@Data
@Schema(description = "监控大屏查询参数")
public class DashboardBo implements Serializable {

    private static final long serialVersionUID = -1L;

    @Schema(description = "学期ID（不传默认当前学期）")
    private Long semesterId;
}
