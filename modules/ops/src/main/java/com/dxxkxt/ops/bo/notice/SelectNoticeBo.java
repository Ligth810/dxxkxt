package com.dxxkxt.ops.bo.notice;

import com.dxxkxt.common.mybatisPlus.page.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 公告分页查询参数
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Schema(description = "公告分页查询参数")
public class SelectNoticeBo extends PageParam {

    private static final long serialVersionUID = -1L;

    @Schema(description = "标题（模糊查询）")
    private String title;
}
