package com.dxxkxt.basic.bo.major;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.io.Serializable;

/**
 * 专业新增/修改参数
 */
@Data
@Schema(description = "专业新增/修改参数")
public class MajorSaveBo implements Serializable {

    private static final long serialVersionUID = -1L;

    @Schema(description = "专业id（修改时必传）")
    private Long id;

    @NotBlank(message = "专业编码不能为空")
    @Schema(description = "专业编码")
    private String majorCode;

    @NotBlank(message = "专业名称不能为空")
    @Schema(description = "专业名称")
    private String majorName;

    @NotNull(message = "所属院系不能为空")
    @Schema(description = "所属院系id")
    private Long deptId;

    @Schema(description = "学位类型")
    private String degreeType;

    @Schema(description = "学制（年）")
    private Integer duration;
}
