package com.dxxkxt.teaching.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 成绩表实体
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName(value = "score")
@Schema(description = "成绩表")
public class ScoreEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "主键")
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    @Schema(description = "学生用户ID")
    private Long studentId;

    @Schema(description = "教学班ID")
    private Long courseClassId;

    @Schema(description = "课程ID")
    private Long courseId;

    @Schema(description = "学期ID")
    private Long semesterId;

    @Schema(description = "百分制成绩")
    private BigDecimal score;

    @Schema(description = "绩点")
    private BigDecimal gpaPoint;

    @Schema(description = "等级：优秀/良好/中等/及格/不及格")
    private String gradeLevel;

    @Schema(description = "状态：0草稿 1已提交")
    private Long status;

    @Schema(description = "创建时间")
    private Date createTime;

    @Schema(description = "更新时间")
    private Date updateTime;
}
