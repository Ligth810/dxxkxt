package com.dxxkxt.ops.vo.notice;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;

/**
 * 公告信息 VO
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "公告信息")
public class NoticeVo implements Serializable {

    private static final long serialVersionUID = -1L;

    @Schema(description = "公告ID")
    private Long id;
    @Schema(description = "标题")
    private String title;
    @Schema(description = "内容")
    private String content;
    @Schema(description = "发布人ID")
    private Long publisherId;
    @Schema(description = "发布人姓名")
    private String publisher;
    @Schema(description = "是否置顶，0否 1是")
    private Long topFlag;
    @Schema(description = "发布时间")
    private Date createTime;
    @Schema(description = "更新时间")
    private Date updateTime;
}
