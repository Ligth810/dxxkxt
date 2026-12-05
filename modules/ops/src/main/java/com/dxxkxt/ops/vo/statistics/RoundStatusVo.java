package com.dxxkxt.ops.vo.statistics;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;

/**
 * 选课轮次状态 VO
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "选课轮次状态")
public class RoundStatusVo implements Serializable {

    private static final long serialVersionUID = -1L;

    @Schema(description = "轮次ID")
    private Long id;
    @Schema(description = "轮次名称")
    private String name;
    @Schema(description = "轮次类型名称：预选/补选/退改选")
    private String type;
    @Schema(description = "开始时间")
    private Date startTime;
    @Schema(description = "结束时间")
    private Date endTime;
    @Schema(description = "状态名称：未开始/进行中/已结束")
    private String status;
    @Schema(description = "本轮有效选课人数（记录数）")
    private Long selectedCount;
}
