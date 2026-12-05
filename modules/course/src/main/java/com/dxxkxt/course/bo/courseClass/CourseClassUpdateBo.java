package com.dxxkxt.course.bo.courseClass;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.io.Serializable;

/**
 * 教学班修改参数（管理员）
 */
@Data
@Schema(description = "教学班修改参数")
public class CourseClassUpdateBo implements Serializable {

    private static final long serialVersionUID = -1L;

    @NotNull(message = "教学班id不能为空")
    @Schema(description = "教学班id")
    private Long id;

    @Schema(description = "教室id")
    private Long classroomId;

    @Min(value = 0, message = "容量不能为负数")
    @Schema(description = "容量（选课人数上限，不能小于当前已选人数）")
    private Integer capacity;

    @Schema(description = "起始周")
    private Integer weekStart;

    @Schema(description = "结束周")
    private Integer weekEnd;

    @Schema(description = "考核方式：考试/考查")
    private String examType;
}
