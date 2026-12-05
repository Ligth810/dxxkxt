package com.dxxkxt.teaching.bo.scheduleChange;

import com.dxxkxt.common.mybatisPlus.page.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 教师本人调停课分页参数
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "教师本人调停课分页参数")
public class ScheduleChangeMyBo extends PageParam {

    private static final long serialVersionUID = 1L;
}
