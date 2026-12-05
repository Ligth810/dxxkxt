package com.dxxkxt.teaching.vo.score;

import com.alibaba.excel.annotation.ExcelProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * 成绩Excel导入/模板行VO
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "成绩Excel行")
public class ScoreImportRowVo {

    @Schema(description = "学号")
    @ExcelProperty("学号")
    private String studentNo;

    @Schema(description = "姓名")
    @ExcelProperty("姓名")
    private String studentName;

    @Schema(description = "成绩")
    @ExcelProperty("成绩")
    private BigDecimal score;
}
