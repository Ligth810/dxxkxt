package com.dxxkxt.course.bo.courseClass;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.io.Serializable;

/**
 * 排课时间参数
 */
@Data
@Schema(description = "排课时间参数")
public class ClassScheduleBo implements Serializable {

    private static final long serialVersionUID = -1L;

    @NotNull(message = "星期不能为空")
    @Min(value = 1, message = "星期范围为1-7")
    @Max(value = 7, message = "星期范围为1-7")
    @Schema(description = "星期：1-7（周一到周日）")
    private Integer dayOfWeek;

    @NotNull(message = "开始节次不能为空")
    @Min(value = 1, message = "节次范围为1-12")
    @Max(value = 12, message = "节次范围为1-12")
    @Schema(description = "开始节次：1-12")
    private Integer startSection;

    @NotNull(message = "结束节次不能为空")
    @Min(value = 1, message = "节次范围为1-12")
    @Max(value = 12, message = "节次范围为1-12")
    @Schema(description = "结束节次：1-12")
    private Integer endSection;
}
