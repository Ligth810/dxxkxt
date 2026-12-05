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
 * 先修课关系实体
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName(value = "prerequisite")
@Schema(description = "先修课关系表")
public class PrerequisiteEntity implements Serializable {

    private static final long serialVersionUID = -1L;

    /**
     * 主键
     */
    @Schema(description = "主键", name = "id", implementation = Long.class)
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;
    /**
     * 课程ID
     */
    @Schema(description = "课程ID", name = "courseId", implementation = Long.class)
    private Long courseId;
    /**
     * 先修课程ID
     */
    @Schema(description = "先修课程ID", name = "preCourseId", implementation = Long.class)
    private Long preCourseId;
}
