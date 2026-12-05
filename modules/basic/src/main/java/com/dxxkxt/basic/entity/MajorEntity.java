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
 * 专业实体
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName(value = "major")
@Schema(description = "专业表")
public class MajorEntity implements Serializable {

    private static final long serialVersionUID = -1L;

    /**
     * 专业ID
     */
    @Schema(description = "专业ID", name = "id", implementation = Long.class)
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;
    /**
     * 专业编码
     */
    @Schema(description = "专业编码", name = "majorCode", implementation = String.class)
    private String majorCode;
    /**
     * 专业名称
     */
    @Schema(description = "专业名称", name = "majorName", implementation = String.class)
    private String majorName;
    /**
     * 所属院系ID
     */
    @Schema(description = "所属院系ID", name = "deptId", implementation = Long.class)
    private Long deptId;
    /**
     * 学位类型
     */
    @Schema(description = "学位类型", name = "degreeType", implementation = String.class)
    private String degreeType;
    /**
     * 学制（年）
     */
    @Schema(description = "学制（年）", name = "duration", implementation = Integer.class)
    private Integer duration;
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
