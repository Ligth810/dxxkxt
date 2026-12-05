package com.dxxkxt.selection.bo.selection;

import com.dxxkxt.common.mybatisPlus.page.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "可选教学班分页查询参数")
public class AvailableBo extends PageParam {

    private static final long serialVersionUID = 1L;

    @Schema(description = "学期ID（不传则取当前进行中轮次的学期）")
    private Long semesterId;
    @Schema(description = "课程名称模糊查询")
    private String courseName;
    @Schema(description = "课程类型：0必修 1选修 2通识")
    private Long courseType;
    @Schema(description = "开课院系ID")
    private Long deptId;
}
