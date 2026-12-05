package com.dxxkxt.selection.bo.selection;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;

@Data
@Schema(description = "教学班ID参数")
public class ClassIdBo implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "教学班ID")
    @NotNull(message = "教学班ID不能为空")
    private Long courseClassId;
}
