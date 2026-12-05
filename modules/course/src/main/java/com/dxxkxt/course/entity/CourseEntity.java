package com.dxxkxt.course.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 课程库实体
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName(value = "course")
@Schema(description = "课程库表")
public class CourseEntity implements Serializable {

    private static final long serialVersionUID = -1L;

    /**
     * 课程ID
     */
    @Schema(description = "课程ID", name = "id", implementation = Long.class)
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;
    /**
     * 课程编码
     */
    @Schema(description = "课程编码", name = "courseCode", implementation = String.class)
    private String courseCode;
    /**
     * 课程名称
     */
    @Schema(description = "课程名称", name = "courseName", implementation = String.class)
    private String courseName;
    /**
     * 学分
     */
    @Schema(description = "学分", name = "credit", implementation = BigDecimal.class)
    private BigDecimal credit;
    /**
     * 学时
     */
    @Schema(description = "学时", name = "hours", implementation = Integer.class)
    private Integer hours;
    /**
     * 开课院系ID
     */
    @Schema(description = "开课院系ID", name = "deptId", implementation = Long.class)
    private Long deptId;
    /**
     * 课程类型：0必修 1选修 2通识
     */
    @Schema(description = "课程类型：0必修 1选修 2通识", name = "courseType", implementation = Long.class)
    private Long courseType;
    /**
     * 课程简介
     */
    @Schema(description = "课程简介", name = "description", implementation = String.class)
    private String description;
    /**
     * 创建时间
     */
    @Schema(description = "创建时间", name = "createTime", implementation = Date.class)
    private Date createTime;
    /**
     * 更新时间
     */
    @Schema(description = "更新时间", name = "updateTime", implementation = Date.class)
    private Date updateTime;
    /**
     * 逻辑删除标识，0未删除，1已删除
     */
    @Schema(description = "逻辑删除标识，0未删除，1已删除", name = "deleted", implementation = Long.class)
    private Long deleted;
}
