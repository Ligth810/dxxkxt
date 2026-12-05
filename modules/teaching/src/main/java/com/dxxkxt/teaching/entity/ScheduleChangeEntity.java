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
 * 调停课申请表实体
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName(value = "schedule_change")
@Schema(description = "调停课申请表")
public class ScheduleChangeEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "主键")
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    @Schema(description = "教学班ID")
    private Long courseClassId;

    @Schema(description = "申请教师ID")
    private Long teacherId;

    @Schema(description = "类型：1调课 2停课")
    private Long type;

    @Schema(description = "原上课时间描述")
    private String originDesc;

    @Schema(description = "调整后时间描述")
    private String newDesc;

    @Schema(description = "原因")
    private String reason;

    @Schema(description = "状态：0待审核 1通过 2拒绝")
    private Long status;

    @Schema(description = "审核备注")
    private String auditRemark;

    @Schema(description = "创建时间")
    private Date createTime;

    @Schema(description = "更新时间")
    private Date updateTime;
}
