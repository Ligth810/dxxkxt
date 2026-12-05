package com.dxxkxt.ops.vo.statistics;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 教师评教均分 VO
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "教师评教均分")
public class TeacherRatingVo implements Serializable {

    private static final long serialVersionUID = -1L;

    @Schema(description = "教师姓名")
    private String teacherName;
    @Schema(description = "评教均分（保留两位小数）")
    private BigDecimal avgRating;
}
