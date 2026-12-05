package com.dxxkxt.teaching.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;

/**
 * 评教表实体
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName(value = "evaluation")
@Schema(description = "评教表")
public class EvaluationEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "主键")
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    @Schema(description = "学生用户ID")
    private Long studentId;

    @Schema(description = "教学班ID")
    private Long courseClassId;

    @Schema(description = "教师用户ID")
    private Long teacherId;

    @Schema(description = "学期ID")
    private Long semesterId;

    @Schema(description = "评分：1-5星")
    private Integer rating;

    @Schema(description = "评语")
    private String content;

    @Schema(description = "是否匿名，0否 1是")
    private Long anonymous;

    @Schema(description = "创建时间")
    private Date createTime;
}
