package com.dxxkxt.course.bo.course;

import com.dxxkxt.common.mybatisPlus.page.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 课程分页查询参数
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Schema(description = "课程分页查询参数")
public class CoursePageBo extends PageParam {

    private static final long serialVersionUID = -1L;

    @Schema(description = "课程名称（模糊查询）")
    private String courseName;

    @Schema(description = "课程编码（模糊查询）")
    private String courseCode;

    @Schema(description = "课程类型：0必修 1选修 2通识")
    private Long courseType;

    @Schema(description = "开课院系id")
    private Long deptId;
}
