package com.dxxkxt.ops.vo.statistics;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 按天统计 VO
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "按天统计")
public class DailyCountVo implements Serializable {

    private static final long serialVersionUID = -1L;

    @Schema(description = "日期，格式 yyyy-MM-dd")
    private String date;
    @Schema(description = "数量")
    private Long count;
}
