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
 * 站内消息表实体
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName(value = "message")
@Schema(description = "站内消息表")
public class MessageEntity implements Serializable {

    private static final long serialVersionUID = -1L;

    /**
     * 消息ID
     */
    @Schema(description = "消息ID", name = "id", implementation = Long.class)
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;
    /**
     * 接收用户ID
     */
    @Schema(description = "接收用户ID", name = "userId", implementation = Long.class)
    private Long userId;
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
     * 是否已读，0否 1是
     */
    @Schema(description = "是否已读，0否 1是", name = "isRead", implementation = Long.class)
    private Long isRead;
    /**
     * 创建时间
     */
    @Schema(description = "创建时间", name = "createTime", implementation = Date.class)
    private Date createTime;
}
