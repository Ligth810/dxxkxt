package com.dxxkxt.basic.controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dxxkxt.basic.bo.classroom.ClassroomSaveBo;
import com.dxxkxt.basic.bo.classroom.SelectClassroomBo;
import com.dxxkxt.basic.entity.ClassroomEntity;
import com.dxxkxt.basic.service.ClassroomService;
import com.dxxkxt.basic.vo.ClassroomVo;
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
 * 教室管理
 */
@Validated
@RestController
@RequestMapping("/classroom")
@Tag(name = "教室管理")
public class ClassroomController {

    @Autowired
    private ClassroomService classroomService;

    @SaCheckRole("admin")
    @PostMapping("/page")
    @Operation(summary = "分页查询教室（名称/教学楼模糊）")
    @Log(title = "分页查询教室", businessType = BusinessType.SELECT)
    public R<Page<ClassroomEntity>> page(@Valid @RequestBody SelectClassroomBo bo) {
        return R.ok(classroomService.selectPage(bo));
    }

    @SaCheckRole("admin")
    @PostMapping("/add")
    @Operation(summary = "新增教室")
    @Log(title = "新增教室", businessType = BusinessType.INSERT)
    public R<String> add(@Valid @RequestBody ClassroomSaveBo bo) {
        return classroomService.add(bo);
    }

    @SaCheckRole("admin")
    @PostMapping("/update")
    @Operation(summary = "修改教室")
    @Log(title = "修改教室", businessType = BusinessType.UPDATE)
    public R<String> update(@Valid @RequestBody ClassroomSaveBo bo) {
        return classroomService.update(bo);
    }

    @SaCheckRole("admin")
    @PostMapping("/delete")
    @Operation(summary = "删除教室（逻辑删除）")
    @Parameter(name = "id", description = "教室id")
    @Log(title = "删除教室", businessType = BusinessType.DELETE)
    public R<String> delete(@Valid @NotNull(message = "教室id不能为空") Long id) {
        return classroomService.delete(id);
    }

    @SaCheckRole("admin")
    @PostMapping("/getById")
    @Operation(summary = "根据id获取教室")
    @Parameter(name = "id", description = "教室id")
    @Log(title = "获取教室详情", businessType = BusinessType.OTHER)
    public R<ClassroomEntity> getById(@Valid @NotNull(message = "教室id不能为空") Long id) {
        return classroomService.getById(id);
    }

    @PostMapping("/listAll")
    @Operation(summary = "查询全部教室（下拉框，登录即可）")
    @Log(title = "查询教室下拉", businessType = BusinessType.OTHER)
    public R<List<ClassroomVo>> listAll() {
        return R.ok(classroomService.listAll());
    }
}
