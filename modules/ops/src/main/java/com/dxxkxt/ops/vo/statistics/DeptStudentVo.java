package com.dxxkxt.ops.vo.statistics;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 院系学生数 VO
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "院系学生数")
public class DeptStudentVo implements Serializable {

    private static final long serialVersionUID = -1L;

    @Schema(description = "院系名称")
    private String deptName;
    @Schema(description = "学生数量")
    private Long count;
}
