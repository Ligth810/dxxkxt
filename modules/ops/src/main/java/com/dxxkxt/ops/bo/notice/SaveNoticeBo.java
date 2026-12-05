package com.dxxkxt.ops.bo.notice;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serializable;

/**
 * 公告新增/修改参数
 */
@Data
@Schema(description = "公告新增/修改参数")
public class SaveNoticeBo implements Serializable {

    private static final long serialVersionUID = -1L;

    @Schema(description = "公告ID（修改时必填，新增时不传）")
    private Long id;

    @Schema(description = "标题")
    @NotBlank(message = "公告标题不能为空")
    @Size(max = 128, message = "公告标题长度不能超过128")
    private String title;

    @Schema(description = "内容")
    @Size(max = 65535, message = "公告内容过长")
    private String content;

    @Schema(description = "是否置顶，0否 1是（不传默认0）")
    private Long topFlag;
}
