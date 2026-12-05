package com.dxxkxt.selection.bo.round;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

@Data
@Schema(description = "选课轮次新增/修改参数")
public class RoundBo implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "轮次ID（修改时必填）")
    private Long id;
    @Schema(description = "学期ID")
    private Long semesterId;
    @Schema(description = "轮次名称")
    private String name;
    @Schema(description = "轮次类型：1预选 2补选 3退改选")
    private Long roundType;
    @Schema(description = "开始时间")
    private Date startTime;
    @Schema(description = "结束时间")
    private Date endTime;
    @Schema(description = "本轮学分上限")
    private BigDecimal maxCredit;
    @Schema(description = "本轮课程门数上限")
    private Integer maxCourseCount;
    @Schema(description = "状态：0未开始 1进行中 2已结束")
    private Long status;
}
