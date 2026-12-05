package com.dxxkxt.basic.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.io.Serializable;

/**
 * 班级下拉 VO（含专业名称）
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "班级下拉VO")
public class ClazzVo implements Serializable {

    private static final long serialVersionUID = -1L;

    @Schema(description = "班级id")
    private Long id;

    @Schema(description = "班级名称")
    private String clazzName;

    @Schema(description = "所属专业id")
    private Long majorId;

    @Schema(description = "所属专业名称")
    private String majorName;

    @Schema(description = "年级")
    private String grade;
}
