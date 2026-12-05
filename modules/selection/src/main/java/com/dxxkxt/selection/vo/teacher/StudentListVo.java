package com.dxxkxt.selection.vo.teacher;

import com.alibaba.excel.annotation.ExcelProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

@Data
@Schema(description = "教学班选课学生信息")
public class StudentListVo implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "选课记录ID")
    private Long recordId;

    @Schema(description = "学生用户ID")
    private Long studentId;

    @Schema(description = "学号")
    @ExcelProperty("学号")
    private String studentNo;

    @Schema(description = "学生姓名")
    @ExcelProperty("姓名")
    private String studentName;

    @Schema(description = "班级名称")
    @ExcelProperty("班级")
    private String clazzName;

    @Schema(description = "专业名称")
    @ExcelProperty("专业")
    private String majorName;
}
