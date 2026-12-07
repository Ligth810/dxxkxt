package com.dxxkxt.user.controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateUtil;
import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.support.ExcelTypeEnum;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dxxkxt.common.core.domain.R;
import com.dxxkxt.common.core.enums.MsgEnum;
import com.dxxkxt.common.core.utils.ServletUtils;
import com.dxxkxt.common.core.utils.uuid.UUidUtils;
import com.dxxkxt.common.file.FileUtils;
import com.dxxkxt.common.log.annotation.Log;
import com.dxxkxt.common.log.enums.BusinessType;
import com.dxxkxt.common.mybatisPlus.page.PageParam;
import com.dxxkxt.common.ratelimiter.annotation.RateLimiter;
import com.dxxkxt.common.ratelimiter.enums.LimitType;
import com.dxxkxt.common.satoken.domain.LoginUserDO;
import com.dxxkxt.common.core.utils.BeanCopyUtils;
import com.dxxkxt.common.satoken.utils.LoginHelper;
import com.dxxkxt.common.upload.handler.UploadProgressHandler;
import com.dxxkxt.user.entity.UserEntity;
import com.dxxkxt.user.bo.user.AdminAddUserBo;
import com.dxxkxt.user.bo.user.AdminUpdateUserBo;
import com.dxxkxt.user.bo.user.SelectUserListBo;
import com.dxxkxt.user.bo.user.UpdateInfoBo;
import com.dxxkxt.user.bo.user.UserRegisterBo;
import com.dxxkxt.user.vo.user.GetUserByIdVo;
import com.dxxkxt.user.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Date;
import java.util.List;
import java.util.Objects;

@Validated
@RestController
@RequestMapping("/user")
@Tag(name = "用户管理")
public class UserController {

    @Autowired
    private UserService userService;

    @PostMapping("/register")
    @Operation(summary = "用户注册")
    @Log(title = "用户注册", businessType = BusinessType.INSERT)
    public R<String> register(@Valid @RequestBody UserRegisterBo bo) {
        return userService.register(bo);
    }

    @PostMapping("/logout")
    @Operation(summary = "用户登出")
    @Log(title = "用户登出", businessType = BusinessType.LOGOUT)
    public R<String> logout() {
        if (StpUtil.isLogin()) {
            StpUtil.logout(StpUtil.getLoginId());//删除当前登录人的所有有效token
            return R.ok(MsgEnum.LOGOUT_SUCCESS.getMsg());
        }
        return R.fail("用户未登录");
    }

    @PostMapping("/info")
    @Operation(summary = "获取用户信息")
    @Log(title = "获取用户信息", businessType = BusinessType.OTHER)
    public R<LoginUserDO> getUserInfo() {
        return userService.getUserInfo();
    }

    @PostMapping("/roles")
    @Operation(summary = "获取当前用户角色列表")
    @Log(title = "获取用户角色", businessType = BusinessType.OTHER)
    public R<List<String>> getRoles() {
        return userService.getRoles();
    }

    @SaCheckRole("admin")
    @PostMapping("/disableUser")
    @Operation(summary = "禁用用户")
    @Parameters({
            @Parameter(name = "id", description = "用户id")
    })
    @Log(title = "禁用用户", businessType = BusinessType.UPDATE)
    public R<String> disableUser(@Valid @NotNull(message = "用户id不能为空") Long id) {
        return userService.disableUser(id);
    }

    @SaCheckRole("admin")
    @PostMapping("/cancelDisableUser")
    @Operation(summary = "取消禁用用户")
    @Parameters({
            @Parameter(name = "id", description = "用户id")
    })
    @Log(title = "取消禁用用户", businessType = BusinessType.UPDATE)
    public R<String> cancelDisableUser(@Valid @NotNull(message = "用户id不能为空") Long id) {
        return userService.cancelDisableUser(id);
    }

    @PostMapping("/updatePassword")
    @Operation(summary = "更新用户密码")
    @Parameters({
            @Parameter(name = "oldPassword", description = "旧密码", required = true),
            @Parameter(name = "newPassword", description = "新密码", required = true),
            @Parameter(name = "confirmPassword", description = "确认密码", required = true)
    })
    @Log(title = "更新用户密码", businessType = BusinessType.UPDATE)
    public R<String> updatePassword(String oldPassword, String newPassword, String confirmPassword) {
        return userService.updatePassword(oldPassword, newPassword, confirmPassword);
    }

    @PostMapping("/list")
    @Operation(summary = "获取用户列表")
    @Log(title = "获取用户列表", businessType = BusinessType.OTHER)
    @RateLimiter(time = 2, count = 1, limitType = LimitType.IP)
    public R<Page<UserEntity>> getUserList(@Valid @RequestBody SelectUserListBo bo) {
        PageParam pageParam = BeanCopyUtils.copy(bo,new PageParam());
        Page<UserEntity> page = userService.selectUserList(pageParam,bo);
        return R.ok(page);
    }

    @PostMapping("/exportList")
    @Operation(summary = "导出用户列表")
    @Log(title = "导出用户列表", businessType = BusinessType.OTHER)
    public void exportUserList(@Valid @RequestBody SelectUserListBo bo) {
        Page<UserEntity> page = userService.selectUserList(null,bo);
        List<UserEntity> data = page.getRecords();
        try {
            final HttpServletResponse response = ServletUtils.getResponse();
            FileUtils.setAttachmentResponseHeader(response, "用户列表"+ DateUtil.format(new Date(), DatePattern.PURE_DATETIME_PATTERN)+".xls");
            EasyExcel.write(response.getOutputStream(),UserEntity.class)
                    .excelType(ExcelTypeEnum.XLS)
                    //一定要设置true，否则写入结束时不会自动关闭文件流
                    .autoCloseStream(true)
                    .sheet("Sheet1")
                    .doWrite(data);
        }catch (Exception e){
            e.printStackTrace();
            R.serviceException("导出失败",e.getMessage());
        }
    }

    @PostMapping("/getUserById")
    @Operation(summary = "根据id获取用户信息")
    @Log(title = "根据id获取用户信息", businessType = BusinessType.OTHER)
    public R<GetUserByIdVo> getUserById(@Valid @NotNull(message = "用户id不能为空") Long id) {
        return userService.getUserById(id);
    }

    @PostMapping("/addUserToRedis")
    @Operation(summary = "添加用户到redis")
    @Log(title = "添加用户到redis", businessType = BusinessType.OTHER)
    public R<String> addUserToRedis() {
        return userService.addUserToRedis();
    }

    @PostMapping("/getUserListFromRedis")
    @Operation(summary = "从redis中获取用户列表")
    @Log(title = "从redis中获取用户列表", businessType = BusinessType.OTHER)
    public R<List<UserEntity>> getUserListFromRedis() {
        return userService.getUserListFromRedis();
    }

    @PostMapping("/getUserByIdFromRedis")
    @Operation(summary = "从redis中根据用户id获取用户信息")
    @Log(title = "从redis中根据用户id获取用户信息", businessType = BusinessType.OTHER)
    public R<UserEntity> getUserByIdFromRedis(@Valid @NotNull(message = "用户id不能为空") Long id) {
        return userService.getUserByIdFromRedis(id);
    }

    @PostMapping("/updateInfo")
    @Operation(summary = "更新用户信息")
    @Log(title = "更新用户信息", businessType = BusinessType.UPDATE)
    public R<String> updateInfo(@Valid @RequestBody UpdateInfoBo dto) {
        return userService.updateUserInfo(dto);
    }

    @SaCheckRole("admin")
    @PostMapping("/adminAdd")
    @Operation(summary = "管理员新增用户")
    @Log(title = "管理员新增用户", businessType = BusinessType.INSERT)
    public R<String> adminAddUser(@Valid @RequestBody AdminAddUserBo bo) {
        return userService.adminAddUser(bo);
    }

    @SaCheckRole("admin")
    @PostMapping("/adminUpdate")
    @Operation(summary = "管理员编辑用户")
    @Log(title = "管理员编辑用户", businessType = BusinessType.UPDATE)
    public R<String> adminUpdateUser(@Valid @RequestBody AdminUpdateUserBo bo) {
        return userService.adminUpdateUser(bo);
    }

    @SaCheckRole("admin")
    @PostMapping("/resetPassword")
    @Operation(summary = "管理员重置用户密码为123456")
    @Parameters({
            @Parameter(name = "id", description = "用户id")
    })
    @Log(title = "重置用户密码", businessType = BusinessType.UPDATE)
    public R<String> resetPassword(@Valid @NotNull(message = "用户id不能为空") Long id) {
        return userService.resetPassword(id);
    }

    @SaCheckRole("admin")
    @PostMapping("/assignRole")
    @Operation(summary = "管理员分配用户角色")
    @Parameters({
            @Parameter(name = "id", description = "用户id"),
            @Parameter(name = "roleId", description = "角色id：1学生 2教师 3管理员")
    })
    @Log(title = "分配用户角色", businessType = BusinessType.UPDATE)
    public R<String> assignRole(@Valid @NotNull(message = "用户id不能为空") Long id,
                                @Valid @NotNull(message = "角色id不能为空") Long roleId) {
        return userService.assignRole(id, roleId);
    }

    @PostMapping("/upload")
    @Operation(summary = "上传文件")
    public R<String> uploadFile(
            @RequestParam("file") MultipartFile file,
            @RequestHeader("Upload-ID") String uploadId) throws IOException {

        // 1. 获取文件信息
        long fileSize = file.getSize();
        byte[] buffer = new byte[1024 * 1024]; // 1MB缓冲区

        // 2. 创建目标文件
        Path uploadDir = Paths.get("D:/HJL/大学选课系统/dxxkxt/avatar");
        if (!Files.exists(uploadDir)) {
            Files.createDirectories(uploadDir);
        }
        LoginUserDO loginUserDO = LoginHelper.getLoginUser();
        String newFileName = loginUserDO.getUsername() + UUidUtils.simpleUUID() + "." + FileUtils.getExtension(file);
        Path filePath = uploadDir.resolve(newFileName);

        // 3. 带进度监控的写入
        try (InputStream is = file.getInputStream();
             OutputStream os = Files.newOutputStream(filePath)) {

            long totalRead = 0;
            int bytesRead;
            while ((bytesRead = is.read(buffer)) != -1) {
                os.write(buffer, 0, bytesRead);
                totalRead += bytesRead;

                // 计算并推送进度
                int progress = (int) ((totalRead * 100) / fileSize);
                UploadProgressHandler.sendProgress(uploadId, progress);
            }
        }
        String url = "D:/HJL/大学选课系统/dxxkxt/avatar/" + newFileName;
        return R.ok("上传完成!", url);
    }
}