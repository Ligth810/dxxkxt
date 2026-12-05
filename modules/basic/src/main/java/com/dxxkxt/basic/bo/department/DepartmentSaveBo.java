package com.dxxkxt.basic.bo.department;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import java.io.Serializable;

/**
 * 院系新增/修改参数
 */
@Data
@Schema(description = "院系新增/修改参数")
public class DepartmentSaveBo implements Serializable {

    private static final long serialVersionUID = -1L;

    @Schema(description = "院系id（修改时必传）")
    private Long id;

    @NotBlank(message = "院系编码不能为空")
    @Schema(description = "院系编码")
    private String deptCode;

    @NotBlank(message = "院系名称不能为空")
    @Schema(description = "院系名称")
    private String deptName;

    @Schema(description = "简介")
    private String intro;
}
