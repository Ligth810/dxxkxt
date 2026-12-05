package com.dxxkxt.basic.bo.clazz;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.io.Serializable;

/**
 * 班级新增/修改参数
 */
@Data
@Schema(description = "班级新增/修改参数")
public class ClazzSaveBo implements Serializable {

    private static final long serialVersionUID = -1L;

    @Schema(description = "班级id（修改时必传）")
    private Long id;

    @NotBlank(message = "班级名称不能为空")
    @Schema(description = "班级名称")
    private String clazzName;

    @NotNull(message = "所属专业不能为空")
    @Schema(description = "所属专业id")
    private Long majorId;

    @Schema(description = "年级")
    private String grade;
}
