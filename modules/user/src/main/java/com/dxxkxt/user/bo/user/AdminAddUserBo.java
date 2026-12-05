package com.dxxkxt.user.bo.user;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 管理员新增用户参数
 */
@Data
@Schema(description = "管理员新增用户参数")
public class AdminAddUserBo {

    @Schema(description = "用户名", name = "username")
    @NotBlank(message = "用户名不能为空")
    private String username;

    @Schema(description = "姓名", name = "name")
    @NotBlank(message = "姓名不能为空")
    private String name;

    @Schema(description = "密码", name = "password")
    @NotBlank(message = "密码不能为空")
    private String password;

    @Schema(description = "确认密码", name = "confirmPassword")
    @NotBlank(message = "确认密码不能为空")
    private String confirmPassword;

    @Schema(description = "用户类型：1学生 2教师 3管理员", name = "userTypeDm")
    @NotNull(message = "用户类型不能为空")
    private Long userTypeDm;

    @Schema(description = "手机号", name = "phone")
    private String phone;

    @Schema(description = "邮箱", name = "email")
    private String email;

    @Schema(description = "学号（学生必填）", name = "studentNo")
    private String studentNo;

    @Schema(description = "专业ID", name = "majorId")
    private Long majorId;

    @Schema(description = "班级ID", name = "clazzId")
    private Long clazzId;

    @Schema(description = "年级", name = "grade")
    private String grade;
}
