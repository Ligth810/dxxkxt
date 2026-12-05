package com.dxxkxt.ops.entity;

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
 * 公告表实体
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName(value = "notice")
@Schema(description = "公告表")
public class NoticeEntity implements Serializable {

    private static final long serialVersionUID = -1L;

    /**
     * 公告ID
     */
    @Schema(description = "公告ID", name = "id", implementation = Long.class)
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;
    /**
     * 标题
     */
    @Schema(description = "标题", name = "title", implementation = String.class)
    private String title;
    /**
     * 内容
     */
    @Schema(description = "内容", name = "content", implementation = String.class)
    private String content;
    /**
     * 发布人ID
     */
    @Schema(description = "发布人ID", name = "publisherId", implementation = Long.class)
    private Long publisherId;
    /**
     * 发布人姓名
     */
    @Schema(description = "发布人姓名", name = "publisher", implementation = String.class)
    private String publisher;
    /**
     * 是否置顶，0否 1是
     */
    @Schema(description = "是否置顶，0否 1是", name = "topFlag", implementation = Long.class)
    private Long topFlag;
    /**
     * 发布时间
     */
    @Schema(description = "发布时间", name = "createTime", implementation = Date.class)
    private Date createTime;
    /**
     * 更新时间
     */
    @Schema(description = "更新时间", name = "updateTime", implementation = Date.class)
    private Date updateTime;
    /**
     * 逻辑删除标识，0未删除 1已删除
     */
    @Schema(description = "逻辑删除标识，0未删除 1已删除", name = "deleted", implementation = Long.class)
    private Long deleted;
}
