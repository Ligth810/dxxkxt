package com.dxxkxt.common.log.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.io.Serializable;
import java.util.Date;

/**
 * 插入系统日志bo
 */
@Data
@Schema(description = "插入系统日志bo")
public class EventLogBo implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "日志id")
    private Long id;

    @Schema(description = "操作用户id")
    private Long userId;

    @Schema(description = "操作用户名")
    private String username;

    @Schema(description = "操作用户类型代码")
    private Long userTypeDm;

    @Schema(description = "操作用户类型名称")
    private String userTypeName;

    @Schema(description = "操作时间")
    private Date time;

    @Schema(description = "操作内容")
    private String event;

    @Schema(description = "日志类型")
    private String type;

    @Schema(description = "日志级别")
    private String rate;
}
