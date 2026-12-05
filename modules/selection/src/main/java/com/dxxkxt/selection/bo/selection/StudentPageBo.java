package com.dxxkxt.selection.bo.selection;

import com.dxxkxt.common.mybatisPlus.page.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "教学班选课学生分页查询参数")
public class StudentPageBo extends PageParam {

    private static final long serialVersionUID = 1L;

    @Schema(description = "教学班ID")
    @NotNull(message = "教学班ID不能为空")
    private Long courseClassId;
}
