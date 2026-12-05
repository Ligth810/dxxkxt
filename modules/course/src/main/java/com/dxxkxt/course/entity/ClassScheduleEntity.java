package com.dxxkxt.course.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.io.Serializable;

/**
 * 排课时间实体
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName(value = "class_schedule")
@Schema(description = "排课时间表")
public class ClassScheduleEntity implements Serializable {

    private static final long serialVersionUID = -1L;

    /**
     * 主键
     */
    @Schema(description = "主键", name = "id", implementation = Long.class)
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;
    /**
     * 教学班ID
     */
    @Schema(description = "教学班ID", name = "courseClassId", implementation = Long.class)
    private Long courseClassId;
    /**
     * 星期：1-7（周一到周日）
     */
    @Schema(description = "星期：1-7（周一到周日）", name = "dayOfWeek", implementation = Integer.class)
    private Integer dayOfWeek;
    /**
     * 开始节次：1-12
     */
    @Schema(description = "开始节次：1-12", name = "startSection", implementation = Integer.class)
    private Integer startSection;
    /**
     * 结束节次：1-12
     */
    @Schema(description = "结束节次：1-12", name = "endSection", implementation = Integer.class)
    private Integer endSection;
    /**
     * 教室ID
     */
    @Schema(description = "教室ID", name = "classroomId", implementation = Long.class)
    private Long classroomId;
}
