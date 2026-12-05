package com.dxxkxt.basic.controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dxxkxt.basic.bo.department.DepartmentSaveBo;
import com.dxxkxt.basic.bo.department.SelectDepartmentBo;
import com.dxxkxt.basic.entity.DepartmentEntity;
import com.dxxkxt.basic.service.DepartmentService;
import com.dxxkxt.basic.vo.DepartmentVo;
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
 * 院系管理
 */
@Validated
@RestController
@RequestMapping("/department")
@Tag(name = "院系管理")
public class DepartmentController {

    @Autowired
    private DepartmentService departmentService;

    @SaCheckRole("admin")
    @PostMapping("/page")
    @Operation(summary = "分页查询院系（名称/编码模糊）")
    @Log(title = "分页查询院系", businessType = BusinessType.SELECT)
    public R<Page<DepartmentEntity>> page(@Valid @RequestBody SelectDepartmentBo bo) {
        return R.ok(departmentService.selectPage(bo));
    }

    @SaCheckRole("admin")
    @PostMapping("/add")
    @Operation(summary = "新增院系")
    @Log(title = "新增院系", businessType = BusinessType.INSERT)
    public R<String> add(@Valid @RequestBody DepartmentSaveBo bo) {
        return departmentService.add(bo);
    }

    @SaCheckRole("admin")
    @PostMapping("/update")
    @Operation(summary = "修改院系")
    @Log(title = "修改院系", businessType = BusinessType.UPDATE)
    public R<String> update(@Valid @RequestBody DepartmentSaveBo bo) {
        return departmentService.update(bo);
    }

    @SaCheckRole("admin")
    @PostMapping("/delete")
    @Operation(summary = "删除院系（逻辑删除）")
    @Parameter(name = "id", description = "院系id")
    @Log(title = "删除院系", businessType = BusinessType.DELETE)
    public R<String> delete(@Valid @NotNull(message = "院系id不能为空") Long id) {
        return departmentService.delete(id);
    }

    @SaCheckRole("admin")
    @PostMapping("/getById")
    @Operation(summary = "根据id获取院系")
    @Parameter(name = "id", description = "院系id")
    @Log(title = "获取院系详情", businessType = BusinessType.OTHER)
    public R<DepartmentEntity> getById(@Valid @NotNull(message = "院系id不能为空") Long id) {
        return departmentService.getById(id);
    }

    @PostMapping("/listAll")
    @Operation(summary = "查询全部院系（下拉框，登录即可）")
    @Log(title = "查询院系下拉", businessType = BusinessType.OTHER)
    public R<List<DepartmentVo>> listAll() {
        return R.ok(departmentService.listAll());
    }
}
