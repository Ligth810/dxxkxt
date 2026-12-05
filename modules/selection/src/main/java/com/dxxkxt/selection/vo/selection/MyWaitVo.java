package com.dxxkxt.selection.vo.selection;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

@Data
@Schema(description = "我的候补项")
public class MyWaitVo implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "候补记录ID")
    private Long id;
    @Schema(description = "教学班ID")
    private Long courseClassId;
    @Schema(description = "教学班编号")
    private String classCode;
    @Schema(description = "课程名称")
    private String courseName;
    @Schema(description = "学分")
    private BigDecimal credit;
    @Schema(description = "排队优先级（时间戳）")
    private Long priority;
    @Schema(description = "当前候补排名（从1开始）")
    private Integer rank;
    @Schema(description = "排队时间")
    private Date createTime;
}
