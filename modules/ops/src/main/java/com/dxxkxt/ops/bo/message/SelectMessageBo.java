package com.dxxkxt.ops.bo.message;

import com.dxxkxt.common.mybatisPlus.page.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 消息分页查询参数
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Schema(description = "消息分页查询参数")
public class SelectMessageBo extends PageParam {

    private static final long serialVersionUID = -1L;

    @Schema(description = "是否已读，0否 1是（不传查全部）")
    private Long isRead;
}
