package com.dxxkxt.ops.vo.statistics;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 用户/课程/选课总量统计 VO
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "用户/课程/选课总量统计")
public class UserStatsVo implements Serializable {

    private static final long serialVersionUID = -1L;

    @Schema(description = "学生数量")
    private Long studentCount;
    @Schema(description = "教师数量")
    private Long teacherCount;
    @Schema(description = "课程数量")
    private Long courseCount;
    @Schema(description = "教学班数量")
    private Long courseClassCount;
    @Schema(description = "当前学期有效选课记录数")
    private Long selectionCount;
    @Schema(description = "公告数量")
    private Long noticeCount;
}
