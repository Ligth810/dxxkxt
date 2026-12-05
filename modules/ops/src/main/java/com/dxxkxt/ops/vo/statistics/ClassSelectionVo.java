package com.dxxkxt.ops.vo.statistics;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 教学班选课人数 VO
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "教学班选课人数")
public class ClassSelectionVo implements Serializable {

    private static final long serialVersionUID = -1L;

    @Schema(description = "教学班编号")
    private String classCode;
    @Schema(description = "课程名称")
    private String courseName;
    @Schema(description = "已选人数")
    private Long selected;
    @Schema(description = "容量")
    private Integer capacity;
    @Schema(description = "选课率（百分比，保留两位小数）")
    private BigDecimal rate;
}
