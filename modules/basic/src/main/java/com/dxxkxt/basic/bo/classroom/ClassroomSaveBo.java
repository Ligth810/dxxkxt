package com.dxxkxt.basic.bo.classroom;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import java.io.Serializable;

/**
 * 教室新增/修改参数
 */
@Data
@Schema(description = "教室新增/修改参数")
public class ClassroomSaveBo implements Serializable {

    private static final long serialVersionUID = -1L;

    @Schema(description = "教室id（修改时必传）")
    private Long id;

    @NotBlank(message = "教室名称不能为空")
    @Schema(description = "教室名称")
    private String roomName;

    @Schema(description = "教学楼")
    private String building;

    @Schema(description = "容纳人数")
    private Integer capacity;

    @Schema(description = "教室类型：0普通 1机房 2实验室 3报告厅")
    private Long roomType;
}
