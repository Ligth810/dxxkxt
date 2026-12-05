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
 * 班级实体
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName(value = "clazz")
@Schema(description = "班级表")
public class ClazzEntity implements Serializable {

    private static final long serialVersionUID = -1L;

    /**
     * 班级ID
     */
    @Schema(description = "班级ID", name = "id", implementation = Long.class)
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;
    /**
     * 班级名称
     */
    @Schema(description = "班级名称", name = "clazzName", implementation = String.class)
    private String clazzName;
    /**
     * 所属专业ID
     */
    @Schema(description = "所属专业ID", name = "majorId", implementation = Long.class)
    private Long majorId;
    /**
     * 年级
     */
    @Schema(description = "年级", name = "grade", implementation = String.class)
    private String grade;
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
