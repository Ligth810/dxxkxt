package com.dxxkxt.ops.vo.statistics;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 课程类型分布 VO
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "课程类型分布")
public class CourseTypeStatVo implements Serializable {

    private static final long serialVersionUID = -1L;

    @Schema(description = "课程类型名称：必修/选修/通识")
    private String type;
    @Schema(description = "课程数量")
    private Long count;
}
