package com.dxxkxt.selection.vo.selection;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

@Data
@Schema(description = "可选教学班信息")
public class AvailableClassVo implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "教学班ID")
    private Long courseClassId;
    @Schema(description = "教学班编号")
    private String classCode;
    @Schema(description = "课程ID")
    private Long courseId;
    @Schema(description = "课程名称")
    private String courseName;
    @Schema(description = "课程编码")
    private String courseCode;
    @Schema(description = "学分")
    private BigDecimal credit;
    @Schema(description = "课程类型：0必修 1选修 2通识")
    private Long courseType;
    @Schema(description = "课程类型名称")
    private String courseTypeName;
    @Schema(description = "开课院系ID")
    private Long deptId;
    @Schema(description = "开课院系名称")
    private String deptName;
    @Schema(description = "学期ID")
    private Long semesterId;
    @Schema(description = "学期名称")
    private String semesterName;
    @Schema(description = "授课教师ID")
    private Long teacherId;
    @Schema(description = "授课教师姓名")
    private String teacherName;
    @Schema(description = "上课教室名称")
    private String roomName;
    @Schema(description = "容量")
    private Integer capacity;
    @Schema(description = "已选人数")
    private Integer selectedCount;
    @Schema(description = "起始周")
    private Integer weekStart;
    @Schema(description = "结束周")
    private Integer weekEnd;
    @Schema(description = "考核方式")
    private String examType;
    @Schema(description = "上课时间安排")
    private List<ScheduleVo> schedules;
    @Schema(description = "是否与本人已选课程时间冲突")
    private Boolean conflictFlag;
    @Schema(description = "先修课是否满足")
    private Boolean prereqMet;
    @Schema(description = "选课状态：0未选 1已选 2候补中 3已填志愿")
    private Integer state;
}
