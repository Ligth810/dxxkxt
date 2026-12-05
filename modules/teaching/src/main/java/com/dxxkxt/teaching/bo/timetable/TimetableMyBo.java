package com.dxxkxt.teaching.bo.timetable;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * 课表查询参数
 */
@Data
@Schema(description = "课表查询参数")
public class TimetableMyBo implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "学期ID（可空，空则取当前学期）")
    private Long semesterId;
}
