package com.dxxkxt.basic.controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dxxkxt.basic.bo.clazz.ClazzSaveBo;
import com.dxxkxt.basic.bo.clazz.SelectClazzBo;
import com.dxxkxt.basic.entity.ClazzEntity;
import com.dxxkxt.basic.service.ClazzService;
import com.dxxkxt.basic.vo.ClazzVo;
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
 * 班级管理
 */
@Validated
@RestController
@RequestMapping("/clazz")
@Tag(name = "班级管理")
public class ClazzController {

    @Autowired
    private ClazzService clazzService;

    @SaCheckRole("admin")
    @PostMapping("/page")
    @Operation(summary = "分页查询班级（名称/年级模糊）")
    @Log(title = "分页查询班级", businessType = BusinessType.SELECT)
    public R<Page<ClazzEntity>> page(@Valid @RequestBody SelectClazzBo bo) {
        return R.ok(clazzService.selectPage(bo));
    }

    @SaCheckRole("admin")
    @PostMapping("/add")
    @Operation(summary = "新增班级")
    @Log(title = "新增班级", businessType = BusinessType.INSERT)
    public R<String> add(@Valid @RequestBody ClazzSaveBo bo) {
        return clazzService.add(bo);
    }

    @SaCheckRole("admin")
    @PostMapping("/update")
    @Operation(summary = "修改班级")
    @Log(title = "修改班级", businessType = BusinessType.UPDATE)
    public R<String> update(@Valid @RequestBody ClazzSaveBo bo) {
        return clazzService.update(bo);
    }

    @SaCheckRole("admin")
    @PostMapping("/delete")
    @Operation(summary = "删除班级（逻辑删除，需无学生引用）")
    @Parameter(name = "id", description = "班级id")
    @Log(title = "删除班级", businessType = BusinessType.DELETE)
    public R<String> delete(@Valid @NotNull(message = "班级id不能为空") Long id) {
        return clazzService.delete(id);
    }

    @SaCheckRole("admin")
    @PostMapping("/getById")
    @Operation(summary = "根据id获取班级")
    @Parameter(name = "id", description = "班级id")
    @Log(title = "获取班级详情", businessType = BusinessType.OTHER)
    public R<ClazzEntity> getById(@Valid @NotNull(message = "班级id不能为空") Long id) {
        return clazzService.getById(id);
    }

    @PostMapping("/listAll")
    @Operation(summary = "查询全部班级（下拉框，含专业名称，登录即可）")
    @Log(title = "查询班级下拉", businessType = BusinessType.OTHER)
    public R<List<ClazzVo>> listAll() {
        return R.ok(clazzService.listAll());
    }
}
