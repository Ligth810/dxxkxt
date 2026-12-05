package com.dxxkxt.selection.entity;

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
 * 选课轮次实体
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName(value = "selection_round")
@Schema(description = "选课轮次")
public class SelectionRoundEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "轮次ID")
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;
    @Schema(description = "学期ID")
    private Long semesterId;
    @Schema(description = "轮次名称")
    private String name;
    @Schema(description = "轮次类型：1预选 2补选 3退改选")
    private Long roundType;
    @Schema(description = "开始时间")
    private Date startTime;
    @Schema(description = "结束时间")
    private Date endTime;
    @Schema(description = "本轮学分上限")
    private BigDecimal maxCredit;
    @Schema(description = "本轮课程门数上限")
    private Integer maxCourseCount;
    @Schema(description = "预选抽签是否已执行，0否 1是")
    private Long lotteryDone;
    @Schema(description = "状态：0未开始 1进行中 2已结束")
    private Long status;
    @Schema(description = "创建时间")
    private Date createTime;
    @Schema(description = "更新时间")
    private Date updateTime;
    @Schema(description = "逻辑删除标识，0未删除，1已删除")
    private Long deleted;
}
