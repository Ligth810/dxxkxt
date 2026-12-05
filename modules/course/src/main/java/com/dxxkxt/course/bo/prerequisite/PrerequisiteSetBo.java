package com.dxxkxt.course.bo.prerequisite;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.io.Serializable;
import java.util.List;

/**
 * 先修课设置参数
 */
@Data
@Schema(description = "先修课设置参数")
public class PrerequisiteSetBo implements Serializable {

    private static final long serialVersionUID = -1L;

    @NotNull(message = "课程id不能为空")
    @Schema(description = "课程id")
    private Long courseId;

    @NotEmpty(message = "先修课程id列表不能为空")
    @Schema(description = "先修课程id列表")
    private List<Long> preCourseIds;
}
