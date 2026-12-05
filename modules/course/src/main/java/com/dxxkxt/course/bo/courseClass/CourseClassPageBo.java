package com.dxxkxt.course.bo.courseClass;

import com.dxxkxt.common.mybatisPlus.page.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 教学班分页查询参数
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Schema(description = "教学班分页查询参数")
public class CourseClassPageBo extends PageParam {

    private static final long serialVersionUID = -1L;

    @Schema(description = "课程名称（模糊查询）")
    private String courseName;

    @Schema(description = "教师姓名（模糊查询）")
    private String teacherName;

    @Schema(description = "学期id")
    private Long semesterId;

    @Schema(description = "状态：0待审核 1开课中 2已拒绝 3已停开")
    private Long status;

    @Schema(description = "教学班编号（模糊查询）")
    private String classCode;

    @Schema(description = "教师用户id（内部使用，查我的教学班时由后端设置）")
    private Long teacherId;
}
