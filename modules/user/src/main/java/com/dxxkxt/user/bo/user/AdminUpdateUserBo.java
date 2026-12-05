package com.dxxkxt.user.bo.user;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 管理员编辑用户参数
 */
@Data
@Schema(description = "管理员编辑用户参数")
public class AdminUpdateUserBo {

    @Schema(description = "用户ID", name = "id")
    @NotNull(message = "用户id不能为空")
    private Long id;

    @Schema(description = "姓名", name = "name")
    private String name;

    @Schema(description = "手机号", name = "phone")
    private String phone;

    @Schema(description = "邮箱", name = "email")
    private String email;

    @Schema(description = "学号", name = "studentNo")
    private String studentNo;

    @Schema(description = "专业ID", name = "majorId")
    private Long majorId;

    @Schema(description = "班级ID", name = "clazzId")
    private Long clazzId;

    @Schema(description = "年级", name = "grade")
    private String grade;

    @Schema(description = "用户类型：1学生 2教师 3管理员", name = "userTypeDm")
    private Long userTypeDm;
}
