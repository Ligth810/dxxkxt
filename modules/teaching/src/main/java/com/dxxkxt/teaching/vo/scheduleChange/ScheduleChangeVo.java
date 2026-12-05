package com.dxxkxt.teaching.vo.scheduleChange;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.Date;

/**
 * 调停课申请VO
 */
@Data
@Schema(description = "调停课申请")
public class ScheduleChangeVo {

    @Schema(description = "申请ID")
    private Long id;

    @Schema(description = "教学班ID")
    private Long courseClassId;

    @Schema(description = "教学班编号")
    private String classCode;

    @Schema(description = "课程名称")
    private String courseName;

    @Schema(description = "申请教师ID")
    private Long teacherId;

    @Schema(description = "教师姓名")
    private String teacherName;

    @Schema(description = "类型：1调课 2停课")
    private Long type;

    @Schema(description = "原上课时间描述")
    private String originDesc;

    @Schema(description = "调整后时间描述")
    private String newDesc;

    @Schema(description = "原因")
    private String reason;

    @Schema(description = "状态：0待审核 1通过 2拒绝")
    private Long status;

    @Schema(description = "审核备注")
    private String auditRemark;

    @Schema(description = "创建时间")
    private Date createTime;
}
