package com.dxxkxt.selection.vo.selection;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * 先修课关系（内部联查载体）
 */
@Data
@Schema(description = "先修课关系")
public class PrereqPairVo implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "课程ID")
    private Long courseId;
    @Schema(description = "先修课程ID")
    private Long preCourseId;
}
