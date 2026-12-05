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
 * 学期实体
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName(value = "semester")
@Schema(description = "学期表")
public class SemesterEntity implements Serializable {

    private static final long serialVersionUID = -1L;

    /**
     * 学期ID
     */
    @Schema(description = "学期ID", name = "id", implementation = Long.class)
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;
    /**
     * 学期名称，如 2025-2026-1
     */
    @Schema(description = "学期名称，如 2025-2026-1", name = "name", implementation = String.class)
    private String name;
    /**
     * 开始日期
     */
    @Schema(description = "开始日期", name = "startDate", implementation = Date.class)
    private Date startDate;
    /**
     * 结束日期
     */
    @Schema(description = "结束日期", name = "endDate", implementation = Date.class)
    private Date endDate;
    /**
     * 教学周数
     */
    @Schema(description = "教学周数", name = "weekCount", implementation = Integer.class)
    private Integer weekCount;
    /**
     * 是否当前学期，0否 1是
     */
    @Schema(description = "是否当前学期，0否 1是", name = "isCurrent", implementation = Long.class)
    private Long isCurrent;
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
