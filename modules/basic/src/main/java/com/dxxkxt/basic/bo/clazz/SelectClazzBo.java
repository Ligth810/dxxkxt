package com.dxxkxt.basic.bo.clazz;

import com.dxxkxt.common.mybatisPlus.page.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 班级分页查询参数
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Schema(description = "班级分页查询参数")
public class SelectClazzBo extends PageParam {

    private static final long serialVersionUID = -1L;

    @Schema(description = "关键字（班级名称/年级模糊查询）")
    private String keyword;
}
