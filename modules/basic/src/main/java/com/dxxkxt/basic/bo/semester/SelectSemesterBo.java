package com.dxxkxt.basic.bo.semester;

import com.dxxkxt.common.mybatisPlus.page.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 学期分页查询参数
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Schema(description = "学期分页查询参数")
public class SelectSemesterBo extends PageParam {

    private static final long serialVersionUID = -1L;

    @Schema(description = "关键字（学期名称模糊查询）")
    private String keyword;
}
