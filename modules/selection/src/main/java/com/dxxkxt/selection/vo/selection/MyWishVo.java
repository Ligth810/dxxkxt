package com.dxxkxt.selection.vo.selection;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

@Data
@Schema(description = "我的预选志愿项")
public class MyWishVo implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "志愿ID")
    private Long id;
    @Schema(description = "教学班ID")
    private Long courseClassId;
    @Schema(description = "教学班编号")
    private String classCode;
    @Schema(description = "课程名称")
    private String courseName;
    @Schema(description = "学分")
    private BigDecimal credit;
    @Schema(description = "志愿序号：1-3")
    private Integer wishOrder;
    @Schema(description = "提交时间")
    private Date createTime;
}
