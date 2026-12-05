package com.dxxkxt.course.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.io.Serializable;
import java.util.Date;

/**
 * 教学班实体
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName(value = "course_class")
@Schema(description = "教学班表")
public class CourseClassEntity implements Serializable {

    private static final long serialVersionUID = -1L;

    /**
     * 教学班ID
     */
    @Schema(description = "教学班ID", name = "id", implementation = Long.class)
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;
    /**
     * 教学班编号，如 DS101-01
     */
    @Schema(description = "教学班编号，如 DS101-01", name = "classCode", implementation = String.class)
    private String classCode;
    /**
     * 课程ID
     */
    @Schema(description = "课程ID", name = "courseId", implementation = Long.class)
    private Long courseId;
    /**
     * 学期ID
     */
    @Schema(description = "学期ID", name = "semesterId", implementation = Long.class)
    private Long semesterId;
    /**
     * 授课教师用户ID
     */
    @Schema(description = "授课教师用户ID", name = "teacherId", implementation = Long.class)
    private Long teacherId;
    /**
     * 教室ID
     */
    @Schema(description = "教室ID", name = "classroomId", implementation = Long.class)
    private Long classroomId;
    /**
     * 容量（选课人数上限）
     */
    @Schema(description = "容量（选课人数上限）", name = "capacity", implementation = Integer.class)
    private Integer capacity;
    /**
     * 已选人数
     */
    @Schema(description = "已选人数", name = "selectedCount", implementation = Integer.class)
    private Integer selectedCount;
    /**
     * 起始周
     */
    @Schema(description = "起始周", name = "weekStart", implementation = Integer.class)
    private Integer weekStart;
    /**
     * 结束周
     */
    @Schema(description = "结束周", name = "weekEnd", implementation = Integer.class)
    private Integer weekEnd;
    /**
     * 考核方式：考试/考查
     */
    @Schema(description = "考核方式：考试/考查", name = "examType", implementation = String.class)
    private String examType;
    /**
     * 开课申请说明（status=0时）
     */
    @Schema(description = "开课申请说明（status=0时）", name = "applyReason", implementation = String.class)
    private String applyReason;
    /**
     * 状态：0待审核 1开课中 2已拒绝 3已停开
     */
    @Schema(description = "状态：0待审核 1开课中 2已拒绝 3已停开", name = "status", implementation = Long.class)
    private Long status;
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
