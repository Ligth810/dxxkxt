package com.dxxkxt.ops.vo.statistics;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 教师课程负载 VO
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "教师课程负载")
public class TeacherLoadVo implements Serializable {

    private static final long serialVersionUID = -1L;

    @Schema(description = "教师姓名")
    private String teacherName;
    @Schema(description = "教学班数量")
    private Long classCount;
    @Schema(description = "学生总数")
    private Long studentTotal;
}
