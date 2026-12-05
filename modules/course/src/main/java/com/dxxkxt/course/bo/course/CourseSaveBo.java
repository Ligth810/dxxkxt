package com.dxxkxt.course.bo.course;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 课程新增/修改参数
 */
@Data
@Schema(description = "课程新增/修改参数")
public class CourseSaveBo implements Serializable {

    private static final long serialVersionUID = -1L;

    @Schema(description = "课程id（修改时必传）")
    private Long id;

    @NotBlank(message = "课程编码不能为空")
    @Schema(description = "课程编码")
    private String courseCode;

    @NotBlank(message = "课程名称不能为空")
    @Schema(description = "课程名称")
    private String courseName;

    @NotNull(message = "学分不能为空")
    @DecimalMin(value = "0.1", message = "学分必须大于0")
    @Schema(description = "学分")
    private BigDecimal credit;

    @Schema(description = "学时")
    private Integer hours;

    @NotNull(message = "开课院系不能为空")
    @Schema(description = "开课院系id")
    private Long deptId;

    @Schema(description = "课程类型：0必修 1选修 2通识")
    private Long courseType;

    @Schema(description = "课程简介")
    private String description;
}
