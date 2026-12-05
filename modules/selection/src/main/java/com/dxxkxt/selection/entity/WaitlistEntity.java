package com.dxxkxt.selection.entity;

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
 * 候补队列实体
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName(value = "waitlist")
@Schema(description = "候补队列")
public class WaitlistEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "主键")
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;
    @Schema(description = "学生用户ID")
    private Long studentId;
    @Schema(description = "教学班ID")
    private Long courseClassId;
    @Schema(description = "学期ID")
    private Long semesterId;
    @Schema(description = "排队优先级（时间戳，先排先递补）")
    private Long priority;
    @Schema(description = "状态：0排队中 1已转正 2已取消")
    private Long status;
    @Schema(description = "排队时间")
    private Date createTime;
    @Schema(description = "更新时间")
    private Date updateTime;
}
