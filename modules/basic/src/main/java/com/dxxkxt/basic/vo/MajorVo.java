package com.dxxkxt.basic.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.io.Serializable;

/**
 * 专业下拉 VO（含院系名称）
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "专业下拉VO")
public class MajorVo implements Serializable {

    private static final long serialVersionUID = -1L;

    @Schema(description = "专业id")
    private Long id;

    @Schema(description = "专业编码")
    private String majorCode;

    @Schema(description = "专业名称")
    private String majorName;

    @Schema(description = "所属院系id")
    private Long deptId;

    @Schema(description = "所属院系名称")
    private String deptName;
}
