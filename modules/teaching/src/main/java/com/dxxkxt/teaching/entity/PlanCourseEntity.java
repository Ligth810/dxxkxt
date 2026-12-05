package com.dxxkxt.teaching.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 培养方案课程表实体
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName(value = "plan_course")
@Schema(description = "培养方案课程表")
public class PlanCourseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "主键")
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    @Schema(description = "培养方案ID")
    private Long planId;

    @Schema(description = "课程ID")
    private Long courseId;

    @Schema(description = "课程类型：0必修 1选修 2通识")
    private Long courseType;

    @Schema(description = "建议修读学期（第几学期）")
    private Integer suggestTerm;
}
