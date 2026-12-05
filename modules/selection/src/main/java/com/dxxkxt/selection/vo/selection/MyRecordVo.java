package com.dxxkxt.selection.vo.selection;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Data
@Schema(description = "我的选课记录项")
public class MyRecordVo implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "选课记录ID")
    private Long recordId;
    @Schema(description = "教学班ID")
    private Long courseClassId;
    @Schema(description = "教学班编号")
    private String classCode;
    @Schema(description = "课程ID")
    private Long courseId;
    @Schema(description = "课程名称")
    private String courseName;
    @Schema(description = "授课教师姓名")
    private String teacherName;
    @Schema(description = "学分")
    private BigDecimal credit;
    @Schema(description = "课程类型：0必修 1选修 2通识")
    private Long courseType;
    @Schema(description = "课程类型名称")
    private String courseTypeName;
    @Schema(description = "上课时间描述，如：周一1-2节、周三3-4节")
    private String timeDesc;
    @Schema(description = "上课时间安排")
    private List<ScheduleVo> schedules;
    @Schema(description = "选课时间")
    private Date createTime;
}
