package com.dxxkxt.course.vo.course;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 课程下拉 VO
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "课程下拉VO")
public class CourseListVo implements Serializable {

    private static final long serialVersionUID = -1L;

    @Schema(description = "课程id")
    private Long id;

    @Schema(description = "课程编码")
    private String courseCode;

    @Schema(description = "课程名称")
    private String courseName;

    @Schema(description = "学分")
    private BigDecimal credit;

    @Schema(description = "课程类型：0必修 1选修 2通识")
    private Long courseType;
}
