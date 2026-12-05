package com.dxxkxt.course.vo.courseClass;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.io.Serializable;

/**
 * 排课时间 VO
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "排课时间VO")
public class ClassScheduleVo implements Serializable {

    private static final long serialVersionUID = -1L;

    @Schema(description = "排课时间id")
    private Long id;

    @Schema(description = "教学班id")
    private Long courseClassId;

    @Schema(description = "星期：1-7（周一到周日）")
    private Integer dayOfWeek;

    @Schema(description = "开始节次：1-12")
    private Integer startSection;

    @Schema(description = "结束节次：1-12")
    private Integer endSection;

    @Schema(description = "教室id")
    private Long classroomId;
}
