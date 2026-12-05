package com.dxxkxt.basic.controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dxxkxt.basic.bo.semester.SelectSemesterBo;
import com.dxxkxt.basic.bo.semester.SemesterSaveBo;
import com.dxxkxt.basic.entity.SemesterEntity;
import com.dxxkxt.basic.service.SemesterService;
import com.dxxkxt.basic.vo.SemesterVo;
import com.dxxkxt.common.core.domain.R;
import com.dxxkxt.common.log.annotation.Log;
import com.dxxkxt.common.log.enums.BusinessType;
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
 * 学期管理
 */
@Validated
@RestController
@RequestMapping("/semester")
@Tag(name = "学期管理")
public class SemesterController {

    @Autowired
    private SemesterService semesterService;

    @SaCheckRole("admin")
    @PostMapping("/page")
    @Operation(summary = "分页查询学期（名称模糊）")
    @Log(title = "分页查询学期", businessType = BusinessType.SELECT)
    public R<Page<SemesterEntity>> page(@Valid @RequestBody SelectSemesterBo bo) {
        return R.ok(semesterService.selectPage(bo));
    }

    @SaCheckRole("admin")
    @PostMapping("/add")
    @Operation(summary = "新增学期")
    @Log(title = "新增学期", businessType = BusinessType.INSERT)
    public R<String> add(@Valid @RequestBody SemesterSaveBo bo) {
        return semesterService.add(bo);
    }

    @SaCheckRole("admin")
    @PostMapping("/update")
    @Operation(summary = "修改学期")
    @Log(title = "修改学期", businessType = BusinessType.UPDATE)
    public R<String> update(@Valid @RequestBody SemesterSaveBo bo) {
        return semesterService.update(bo);
    }

    @SaCheckRole("admin")
    @PostMapping("/delete")
    @Operation(summary = "删除学期（逻辑删除，当前学期不可删除）")
    @Parameter(name = "id", description = "学期id")
    @Log(title = "删除学期", businessType = BusinessType.DELETE)
    public R<String> delete(@Valid @NotNull(message = "学期id不能为空") Long id) {
        return semesterService.delete(id);
    }

    @SaCheckRole("admin")
    @PostMapping("/getById")
    @Operation(summary = "根据id获取学期")
    @Parameter(name = "id", description = "学期id")
    @Log(title = "获取学期详情", businessType = BusinessType.OTHER)
    public R<SemesterEntity> getById(@Valid @NotNull(message = "学期id不能为空") Long id) {
        return semesterService.getById(id);
    }

    @SaCheckRole("admin")
    @PostMapping("/setCurrent")
    @Operation(summary = "设置当前学期")
    @Parameter(name = "id", description = "学期id")
    @Log(title = "设置当前学期", businessType = BusinessType.UPDATE)
    public R<String> setCurrent(@Valid @NotNull(message = "学期id不能为空") Long id) {
        return semesterService.setCurrent(id);
    }

    @PostMapping("/listAll")
    @Operation(summary = "查询全部学期（下拉框，含当前学期标识，登录即可）")
    @Log(title = "查询学期下拉", businessType = BusinessType.OTHER)
    public R<List<SemesterVo>> listAll() {
        return R.ok(semesterService.listAll());
    }
}
