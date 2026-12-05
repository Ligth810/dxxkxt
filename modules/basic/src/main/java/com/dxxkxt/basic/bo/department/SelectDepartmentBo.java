package com.dxxkxt.basic.bo.department;

import com.dxxkxt.common.mybatisPlus.page.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 院系分页查询参数
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Schema(description = "院系分页查询参数")
public class SelectDepartmentBo extends PageParam {

    private static final long serialVersionUID = -1L;

    @Schema(description = "关键字（院系名称/编码模糊查询）")
    private String keyword;
}
