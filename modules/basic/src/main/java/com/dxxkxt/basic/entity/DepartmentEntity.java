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
 * 院系实体
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName(value = "department")
@Schema(description = "院系表")
public class DepartmentEntity implements Serializable {

    private static final long serialVersionUID = -1L;

    /**
     * 院系ID
     */
    @Schema(description = "院系ID", name = "id", implementation = Long.class)
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;
    /**
     * 院系编码
     */
    @Schema(description = "院系编码", name = "deptCode", implementation = String.class)
    private String deptCode;
    /**
     * 院系名称
     */
    @Schema(description = "院系名称", name = "deptName", implementation = String.class)
    private String deptName;
    /**
     * 简介
     */
    @Schema(description = "简介", name = "intro", implementation = String.class)
    private String intro;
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
