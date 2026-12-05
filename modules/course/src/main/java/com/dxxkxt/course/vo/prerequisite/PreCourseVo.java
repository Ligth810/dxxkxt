package com.dxxkxt.course.vo.prerequisite;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 先修课 VO（含课程名称/学分）
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "先修课VO")
public class PreCourseVo implements Serializable {

    private static final long serialVersionUID = -1L;

    @Schema(description = "先修关系id")
    private Long id;

    @Schema(description = "课程id")
    private Long courseId;

    @Schema(description = "先修课程id")
    private Long preCourseId;

    @Schema(description = "先修课程编码")
    private String courseCode;

    @Schema(description = "先修课程名称")
    private String courseName;

    @Schema(description = "先修课程学分")
    private BigDecimal credit;
}
