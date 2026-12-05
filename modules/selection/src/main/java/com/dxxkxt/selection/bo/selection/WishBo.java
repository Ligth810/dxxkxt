package com.dxxkxt.selection.bo.selection;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;

@Data
@Schema(description = "提交志愿参数")
public class WishBo implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "教学班ID")
    @NotNull(message = "教学班ID不能为空")
    private Long courseClassId;
    @Schema(description = "志愿序号：1-3")
    @NotNull(message = "志愿序号不能为空")
    @Min(value = 1, message = "志愿序号最小为1")
    @Max(value = 3, message = "每轮每人最多3个志愿")
    private Integer wishOrder;
}
