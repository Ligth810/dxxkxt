package com.dxxkxt.basic.bo.classroom;

import com.dxxkxt.common.mybatisPlus.page.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 教室分页查询参数
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Schema(description = "教室分页查询参数")
public class SelectClassroomBo extends PageParam {

    private static final long serialVersionUID = -1L;

    @Schema(description = "关键字（教室名称/教学楼模糊查询）")
    private String keyword;
}
