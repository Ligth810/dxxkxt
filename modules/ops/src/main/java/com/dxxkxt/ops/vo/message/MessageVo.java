package com.dxxkxt.ops.vo.message;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;

/**
 * 站内消息 VO
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "站内消息")
public class MessageVo implements Serializable {

    private static final long serialVersionUID = -1L;

    @Schema(description = "消息ID")
    private Long id;
    @Schema(description = "标题")
    private String title;
    @Schema(description = "内容")
    private String content;
    @Schema(description = "是否已读，0否 1是")
    private Long isRead;
    @Schema(description = "创建时间")
    private Date createTime;
}
