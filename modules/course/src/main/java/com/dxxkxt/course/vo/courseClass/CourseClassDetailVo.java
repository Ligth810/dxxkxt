package com.dxxkxt.course.vo.courseClass;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.io.Serializable;
import java.util.List;

/**
 * 教学班详情 VO（含排课时间）
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "教学班详情VO")
public class CourseClassDetailVo extends CourseClassPageVo {

    private static final long serialVersionUID = -1L;

    @Schema(description = "排课时间列表")
    private List<ClassScheduleVo> schedules;
}
