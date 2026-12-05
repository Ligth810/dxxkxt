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
 * 培养方案表实体
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName(value = "training_plan")
@Schema(description = "培养方案表")
public class TrainingPlanEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "方案ID")
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    @Schema(description = "方案名称")
    private String planName;

    @Schema(description = "专业ID")
    private Long majorId;

    @Schema(description = "适用年级")
    private String grade;

    @Schema(description = "毕业总学分要求")
    private BigDecimal totalCredit;

    @Schema(description = "创建时间")
    private Date createTime;

    @Schema(description = "更新时间")
    private Date updateTime;

    @Schema(description = "逻辑删除标识，0未删除，1已删除")
    private Long deleted;
}
