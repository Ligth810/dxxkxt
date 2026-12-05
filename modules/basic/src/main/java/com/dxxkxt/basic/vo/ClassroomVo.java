package com.dxxkxt.basic.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.io.Serializable;

/**
 * 教室下拉 VO
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "教室下拉VO")
public class ClassroomVo implements Serializable {

    private static final long serialVersionUID = -1L;

    @Schema(description = "教室id")
    private Long id;

    @Schema(description = "教室名称")
    private String roomName;

    @Schema(description = "教学楼")
    private String building;

    @Schema(description = "容纳人数")
    private Integer capacity;

    @Schema(description = "教室类型：0普通 1机房 2实验室 3报告厅")
    private Long roomType;
}
