package com.dxxkxt.course.controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import com.dxxkxt.common.core.domain.R;
import com.dxxkxt.common.log.annotation.Log;
import com.dxxkxt.common.log.enums.BusinessType;
import com.dxxkxt.course.bo.prerequisite.PrerequisiteSetBo;
import com.dxxkxt.course.service.PrerequisiteService;
import com.dxxkxt.course.vo.prerequisite.PreCourseVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

/**
 * 先修课管理
 */
@Validated
@RestController
@RequestMapping("/prerequisite")
@Tag(name = "先修课管理")
public class PrerequisiteController {

    @Autowired
    private PrerequisiteService prerequisiteService;

    @SaCheckRole("admin")
    @PostMapping("/setPrerequisites")
    @Operation(summary = "设置课程先修课（先删后插，校验不能自成环）")
    @Log(title = "设置先修课", businessType = BusinessType.UPDATE)
    public R<String> setPrerequisites(@Valid @RequestBody PrerequisiteSetBo bo) {
        return prerequisiteService.setPrerequisites(bo);
    }

    @PostMapping("/getByCourse")
    @Operation(summary = "查询某课程的先修课列表（含课程名/学分，登录即可）")
    @Parameter(name = "courseId", description = "课程id")
    @Log(title = "查询先修课列表", businessType = BusinessType.OTHER)
    public R<List<PreCourseVo>> getByCourse(@Valid @NotNull(message = "课程id不能为空") Long courseId) {
        return prerequisiteService.getByCourse(courseId);
    }
}
