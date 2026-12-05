package com.dxxkxt.teaching.vo.trainingPlan;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 培养方案VO
 */
@Data
@Schema(description = "培养方案")
public class TrainingPlanVo {

    @Schema(description = "方案ID")
    private Long id;

    @Schema(description = "方案名称")
    private String planName;

    @Schema(description = "专业ID")
    private Long majorId;

    @Schema(description = "专业名称")
    private String majorName;

    @Schema(description = "适用年级")
    private String grade;

    @Schema(description = "毕业总学分要求")
    private BigDecimal totalCredit;

    @Schema(description = "创建时间")
    private Date createTime;
}
