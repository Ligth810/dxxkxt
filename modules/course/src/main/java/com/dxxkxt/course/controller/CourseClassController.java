package com.dxxkxt.course.controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dxxkxt.common.core.domain.R;
import com.dxxkxt.common.log.annotation.Log;
import com.dxxkxt.common.log.enums.BusinessType;
import com.dxxkxt.course.bo.courseClass.CourseClassApplyBo;
import com.dxxkxt.course.bo.courseClass.CourseClassPageBo;
import com.dxxkxt.course.bo.courseClass.CourseClassScheduleUpdateBo;
import com.dxxkxt.course.bo.courseClass.CourseClassUpdateBo;
import com.dxxkxt.course.service.CourseClassService;
import com.dxxkxt.course.vo.courseClass.CourseClassDetailVo;
import com.dxxkxt.course.vo.courseClass.CourseClassPageVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 教学班管理（含教师开课申请）
 */
@Validated
@RestController
@RequestMapping("/courseClass")
@Tag(name = "教学班管理")
public class CourseClassController {

    @Autowired
    private CourseClassService courseClassService;

    @SaCheckRole("admin")
    @PostMapping("/page")
    @Operation(summary = "分页查询教学班（课程名/教师名/学期/状态/教学班编号筛选）")
    @Log(title = "分页查询教学班", businessType = BusinessType.SELECT)
    public R<Page<CourseClassPageVo>> page(@Valid @RequestBody CourseClassPageBo bo) {
        return R.ok(courseClassService.selectPage(bo));
    }

    @SaCheckRole("admin")
    @PostMapping("/audit")
    @Operation(summary = "审核开课申请（status 1通过/2拒绝）")
    @Parameters({
            @Parameter(name = "id", description = "教学班id"),
            @Parameter(name = "status", description = "审核状态：1通过 2拒绝")
    })
    @Log(title = "审核开课申请", businessType = BusinessType.UPDATE)
    public R<String> audit(@Valid @NotNull(message = "教学班id不能为空") Long id,
                           @Valid @NotNull(message = "审核状态不能为空") Long status) {
        return courseClassService.audit(id, status);
    }

    @SaCheckRole("admin")
    @PostMapping("/stopOpen")
    @Operation(summary = "停开教学班")
    @Parameter(name = "id", description = "教学班id")
    @Log(title = "停开教学班", businessType = BusinessType.UPDATE)
    public R<String> stopOpen(@Valid @NotNull(message = "教学班id不能为空") Long id) {
        return courseClassService.stopOpen(id);
    }

    @SaCheckRole("admin")
    @PostMapping("/update")
    @Operation(summary = "修改教学班基本信息（容量/教室/周次/考核方式）")
    @Log(title = "修改教学班", businessType = BusinessType.UPDATE)
    public R<String> update(@Valid @RequestBody CourseClassUpdateBo bo) {
        return courseClassService.update(bo);
    }

    @SaCheckRole("teacher")
    @PostMapping("/apply")
    @Operation(summary = "教师开课申请（创建待审核教学班并保存排课时间）")
    @Log(title = "教师开课申请", businessType = BusinessType.INSERT)
    public R<String> apply(@Valid @RequestBody CourseClassApplyBo bo) {
        return courseClassService.apply(bo);
    }

    @SaCheckRole("teacher")
    @PostMapping("/my")
    @Operation(summary = "分页查询自己名下的教学班")
    @Log(title = "查询我的教学班", businessType = BusinessType.SELECT)
    public R<Page<CourseClassPageVo>> my(@Valid @RequestBody CourseClassPageBo bo) {
        return R.ok(courseClassService.selectMy(bo));
    }

    @SaCheckRole("teacher")
    @PostMapping("/updateSchedule")
    @Operation(summary = "教师修改排课时间（整班重存）")
    @Log(title = "修改排课时间", businessType = BusinessType.UPDATE)
    public R<String> updateSchedule(@Valid @RequestBody CourseClassScheduleUpdateBo bo) {
        return courseClassService.updateSchedule(bo);
    }

    @PostMapping("/detail")
    @Operation(summary = "教学班详情（含课程信息/教师姓名/学期名/教室名/排课时间/已选人数，登录即可）")
    @Parameter(name = "id", description = "教学班id")
    @Log(title = "查询教学班详情", businessType = BusinessType.OTHER)
    public R<CourseClassDetailVo> detail(@Valid @NotNull(message = "教学班id不能为空") Long id) {
        return courseClassService.getDetail(id);
    }
}
