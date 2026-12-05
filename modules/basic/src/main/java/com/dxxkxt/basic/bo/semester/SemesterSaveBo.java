package com.dxxkxt.basic.bo.semester;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;
import java.io.Serializable;
import java.util.Date;

/**
 * 学期新增/修改参数
 */
@Data
@Schema(description = "学期新增/修改参数")
public class SemesterSaveBo implements Serializable {

    private static final long serialVersionUID = -1L;

    @Schema(description = "学期id（修改时必传）")
    private Long id;

    @NotBlank(message = "学期名称不能为空")
    @Schema(description = "学期名称，如 2025-2026-1")
    private String name;

    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @Schema(description = "开始日期")
    private Date startDate;

    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @Schema(description = "结束日期")
    private Date endDate;

    @Schema(description = "教学周数")
    private Integer weekCount;
}
