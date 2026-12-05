package com.dxxkxt.course.vo.courseClass;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.io.Serializable;
import java.util.Date;

/**
 * 教学班分页 VO（联查课程/教师/学期/教室）
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "教学班VO")
public class CourseClassPageVo implements Serializable {

    private static final long serialVersionUID = -1L;

    @Schema(description = "教学班id")
    private Long id;

    @Schema(description = "教学班编号")
    private String classCode;

    @Schema(description = "课程id")
    private Long courseId;

    @Schema(description = "课程编码")
    private String courseCode;

    @Schema(description = "课程名称")
    private String courseName;

    @Schema(description = "学期id")
    private Long semesterId;

    @Schema(description = "学期名称")
    private String semesterName;

    @Schema(description = "教师用户id")
    private Long teacherId;

    @Schema(description = "教师姓名")
    private String teacherName;

    @Schema(description = "教室id")
    private Long classroomId;

    @Schema(description = "教室名称")
    private String classroomName;

    @Schema(description = "容量（选课人数上限）")
    private Integer capacity;

    @Schema(description = "已选人数")
    private Integer selectedCount;

    @Schema(description = "起始周")
    private Integer weekStart;

    @Schema(description = "结束周")
    private Integer weekEnd;

    @Schema(description = "考核方式：考试/考查")
    private String examType;

    @Schema(description = "开课申请说明")
    private String applyReason;

    @Schema(description = "状态：0待审核 1开课中 2已拒绝 3已停开")
    private Long status;

    @Schema(description = "创建时间")
    private Date createTime;
}
