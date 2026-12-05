package com.dxxkxt.course.bo.courseClass;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.io.Serializable;
import java.util.List;

/**
 * 教师修改排课时间参数（整班重存）
 */
@Data
@Schema(description = "教师修改排课时间参数")
public class CourseClassScheduleUpdateBo implements Serializable {

    private static final long serialVersionUID = -1L;

    @NotNull(message = "教学班id不能为空")
    @Schema(description = "教学班id")
    private Long id;

    @NotEmpty(message = "排课时间不能为空")
    @Valid
    @Schema(description = "排课时间列表（整班重存）")
    private List<ClassScheduleBo> schedules;
}
