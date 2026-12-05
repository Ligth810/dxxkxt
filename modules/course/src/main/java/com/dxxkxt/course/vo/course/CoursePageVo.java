package com.dxxkxt.course.vo.course;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 课程分页/详情 VO（含院系名称）
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "课程VO（含院系名称）")
public class CoursePageVo implements Serializable {

    private static final long serialVersionUID = -1L;

    @Schema(description = "课程id")
    private Long id;

    @Schema(description = "课程编码")
    private String courseCode;

    @Schema(description = "课程名称")
    private String courseName;

    @Schema(description = "学分")
    private BigDecimal credit;

    @Schema(description = "学时")
    private Integer hours;

    @Schema(description = "开课院系id")
    private Long deptId;

    @Schema(description = "开课院系名称")
    private String deptName;

    @Schema(description = "课程类型：0必修 1选修 2通识")
    private Long courseType;

    @Schema(description = "课程简介")
    private String description;

    @Schema(description = "创建时间")
    private Date createTime;
}
