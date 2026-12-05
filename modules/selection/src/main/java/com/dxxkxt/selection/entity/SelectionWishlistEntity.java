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
 * 预选志愿实体
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName(value = "selection_wishlist")
@Schema(description = "预选志愿")
public class SelectionWishlistEntity implements Serializable {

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
    @Schema(description = "轮次ID")
    private Long roundId;
    @Schema(description = "志愿序号：1第一志愿 2第二志愿 3第三志愿")
    private Integer wishOrder;
    @Schema(description = "创建时间")
    private Date createTime;
}
