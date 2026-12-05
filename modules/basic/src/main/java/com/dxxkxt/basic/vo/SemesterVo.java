package com.dxxkxt.basic.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.io.Serializable;
import java.util.Date;

/**
 * 学期下拉 VO
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "学期下拉VO")
public class SemesterVo implements Serializable {

    private static final long serialVersionUID = -1L;

    @Schema(description = "学期id")
    private Long id;

    @Schema(description = "学期名称")
    private String name;

    @Schema(description = "开始日期")
    private Date startDate;

    @Schema(description = "结束日期")
    private Date endDate;

    @Schema(description = "教学周数")
    private Integer weekCount;

    @Schema(description = "是否当前学期，0否 1是")
    private Long isCurrent;
}
