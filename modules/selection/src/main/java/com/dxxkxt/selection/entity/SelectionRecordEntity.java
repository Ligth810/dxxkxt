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
 * 选课记录实体
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName(value = "selection_record")
@Schema(description = "选课记录")
public class SelectionRecordEntity implements Serializable {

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
    @Schema(description = "轮次ID")
    private Long roundId;
    @Schema(description = "选课方式：1预选中签 2补选直选 3候补转正")
    private Long type;
    @Schema(description = "状态：1已选 2已退")
    private Long status;
    @Schema(description = "选课时间")
    private Date createTime;
    @Schema(description = "退课时间")
    private Date updateTime;
}
