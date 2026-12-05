package com.dxxkxt.basic.entity;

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
 * 教室实体
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName(value = "classroom")
@Schema(description = "教室表")
public class ClassroomEntity implements Serializable {

    private static final long serialVersionUID = -1L;

    /**
     * 教室ID
     */
    @Schema(description = "教室ID", name = "id", implementation = Long.class)
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;
    /**
     * 教室名称
     */
    @Schema(description = "教室名称", name = "roomName", implementation = String.class)
    private String roomName;
    /**
     * 教学楼
     */
    @Schema(description = "教学楼", name = "building", implementation = String.class)
    private String building;
    /**
     * 容纳人数
     */
    @Schema(description = "容纳人数", name = "capacity", implementation = Integer.class)
    private Integer capacity;
    /**
     * 教室类型：0普通 1机房 2实验室 3报告厅
     */
    @Schema(description = "教室类型：0普通 1机房 2实验室 3报告厅", name = "roomType", implementation = Long.class)
    private Long roomType;
    /**
     * 创建时间
     */
    @Schema(description = "创建时间", name = "createTime", implementation = Date.class)
    private Date createTime;
    /**
     * 更新时间
     */
    @Schema(description = "更新时间", name = "updateTime", implementation = Date.class)
    private Date updateTime;
    /**
     * 逻辑删除标识，0未删除，1已删除
     */
    @Schema(description = "逻辑删除标识，0未删除，1已删除", name = "deleted", implementation = Long.class)
    private Long deleted;
}
