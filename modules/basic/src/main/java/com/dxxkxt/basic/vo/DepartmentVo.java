package com.dxxkxt.basic.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.io.Serializable;

/**
 * 院系下拉 VO
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "院系下拉VO")
public class DepartmentVo implements Serializable {

    private static final long serialVersionUID = -1L;

    @Schema(description = "院系id")
    private Long id;

    @Schema(description = "院系编码")
    private String deptCode;

    @Schema(description = "院系名称")
    private String deptName;
}
