package com.dxxkxt.course.controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dxxkxt.common.core.domain.R;
import com.dxxkxt.common.log.annotation.Log;
import com.dxxkxt.common.log.enums.BusinessType;
import com.dxxkxt.course.bo.course.CoursePageBo;
import com.dxxkxt.course.bo.course.CourseSaveBo;
import com.dxxkxt.course.service.CourseService;
import com.dxxkxt.course.vo.course.CourseListVo;
import com.dxxkxt.course.vo.course.CoursePageVo;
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
 * 课程库管理
 */
@Validated
@RestController
@RequestMapping("/course")
@Tag(name = "课程管理")
public class CourseController {

    @Autowired
    private CourseService courseService;

    @SaCheckRole("admin")
    @PostMapping("/page")
    @Operation(summary = "分页查询课程（课程名/编码/类型/院系筛选，含院系名称）")
    @Log(title = "分页查询课程", businessType = BusinessType.SELECT)
    public R<Page<CoursePageVo>> page(@Valid @RequestBody CoursePageBo bo) {
        return R.ok(courseService.selectPage(bo));
    }

    @SaCheckRole("admin")
    @PostMapping("/add")
    @Operation(summary = "新增课程")
    @Log(title = "新增课程", businessType = BusinessType.INSERT)
    public R<String> add(@Valid @RequestBody CourseSaveBo bo) {
        return courseService.add(bo);
    }

    @SaCheckRole("admin")
    @PostMapping("/update")
    @Operation(summary = "修改课程")
    @Log(title = "修改课程", businessType = BusinessType.UPDATE)
    public R<String> update(@Valid @RequestBody CourseSaveBo bo) {
        return courseService.update(bo);
    }

    @SaCheckRole("admin")
    @PostMapping("/delete")
    @Operation(summary = "删除课程（逻辑删除）")
    @Parameter(name = "id", description = "课程id")
    @Log(title = "删除课程", businessType = BusinessType.DELETE)
    public R<String> delete(@Valid @NotNull(message = "课程id不能为空") Long id) {
        return courseService.delete(id);
    }

    @SaCheckRole("admin")
    @PostMapping("/getById")
    @Operation(summary = "根据id获取课程（含院系名称）")
    @Parameter(name = "id", description = "课程id")
    @Log(title = "获取课程详情", businessType = BusinessType.OTHER)
    public R<CoursePageVo> getById(@Valid @NotNull(message = "课程id不能为空") Long id) {
        return courseService.getById(id);
    }

    @PostMapping("/listAll")
    @Operation(summary = "查询全部课程（下拉框，登录即可）")
    @Log(title = "查询课程下拉", businessType = BusinessType.OTHER)
    public R<List<CourseListVo>> listAll() {
        return R.ok(courseService.listAll());
    }
}
