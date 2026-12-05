package com.dxxkxt.selection.vo.selection;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

@Data
@Schema(description = "上课时间安排")
public class ScheduleVo implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "教学班ID")
    private Long courseClassId;
    @Schema(description = "星期：1-7（周一到周日）")
    private Integer dayOfWeek;
    @Schema(description = "开始节次")
    private Integer startSection;
    @Schema(description = "结束节次")
    private Integer endSection;
    @Schema(description = "教室名称")
    private String roomName;
}
