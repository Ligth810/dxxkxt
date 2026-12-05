package com.dxxkxt.selection.vo.round;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

@Data
@Schema(description = "选课轮次信息")
public class SelectionRoundVo implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "轮次ID")
    private Long id;
    @Schema(description = "学期ID")
    private Long semesterId;
    @Schema(description = "学期名称")
    private String semesterName;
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
    @Schema(description = "预选抽签是否已执行，0否 1是")
    private Long lotteryDone;
    @Schema(description = "状态：0未开始 1进行中 2已结束")
    private Long status;
}
