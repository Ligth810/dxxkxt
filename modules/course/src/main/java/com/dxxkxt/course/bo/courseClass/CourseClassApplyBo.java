package com.dxxkxt.course.bo.courseClass;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.io.Serializable;
import java.util.List;

/**
 * 教师开课申请参数
 */
@Data
@Schema(description = "教师开课申请参数")
public class CourseClassApplyBo implements Serializable {

    private static final long serialVersionUID = -1L;

    @NotNull(message = "课程id不能为空")
    @Schema(description = "课程id")
    private Long courseId;

    @NotNull(message = "学期id不能为空")
    @Schema(description = "学期id")
    private Long semesterId;

    @Schema(description = "教室id")
    private Long classroomId;

    @NotNull(message = "容量不能为空")
    @Min(value = 1, message = "容量必须大于0")
    @Schema(description = "容量（选课人数上限）")
    private Integer capacity;

    @Schema(description = "起始周")
    private Integer weekStart;

    @Schema(description = "结束周")
    private Integer weekEnd;

    @Schema(description = "考核方式：考试/考查")
    private String examType;

    @Schema(description = "开课申请说明")
    private String applyReason;

    @NotEmpty(message = "排课时间不能为空")
    @Valid
    @Schema(description = "排课时间列表")
    private List<ClassScheduleBo> schedules;
}
