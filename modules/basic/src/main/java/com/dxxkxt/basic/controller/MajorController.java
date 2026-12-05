package com.dxxkxt.basic.controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dxxkxt.basic.bo.major.MajorSaveBo;
import com.dxxkxt.basic.bo.major.SelectMajorBo;
import com.dxxkxt.basic.entity.MajorEntity;
import com.dxxkxt.basic.service.MajorService;
import com.dxxkxt.basic.vo.MajorVo;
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
 * 专业管理
 */
@Validated
@RestController
@RequestMapping("/major")
@Tag(name = "专业管理")
public class MajorController {

    @Autowired
    private MajorService majorService;

    @SaCheckRole("admin")
    @PostMapping("/page")
    @Operation(summary = "分页查询专业（名称/编码模糊）")
    @Log(title = "分页查询专业", businessType = BusinessType.SELECT)
    public R<Page<MajorEntity>> page(@Valid @RequestBody SelectMajorBo bo) {
        return R.ok(majorService.selectPage(bo));
    }

    @SaCheckRole("admin")
    @PostMapping("/add")
    @Operation(summary = "新增专业")
    @Log(title = "新增专业", businessType = BusinessType.INSERT)
    public R<String> add(@Valid @RequestBody MajorSaveBo bo) {
        return majorService.add(bo);
    }

    @SaCheckRole("admin")
    @PostMapping("/update")
    @Operation(summary = "修改专业")
    @Log(title = "修改专业", businessType = BusinessType.UPDATE)
    public R<String> update(@Valid @RequestBody MajorSaveBo bo) {
        return majorService.update(bo);
    }

    @SaCheckRole("admin")
    @PostMapping("/delete")
    @Operation(summary = "删除专业（逻辑删除，需无班级/学生/培养方案引用）")
    @Parameter(name = "id", description = "专业id")
    @Log(title = "删除专业", businessType = BusinessType.DELETE)
    public R<String> delete(@Valid @NotNull(message = "专业id不能为空") Long id) {
        return majorService.delete(id);
    }

    @SaCheckRole("admin")
    @PostMapping("/getById")
    @Operation(summary = "根据id获取专业")
    @Parameter(name = "id", description = "专业id")
    @Log(title = "获取专业详情", businessType = BusinessType.OTHER)
    public R<MajorEntity> getById(@Valid @NotNull(message = "专业id不能为空") Long id) {
        return majorService.getById(id);
    }

    @PostMapping("/listAll")
    @Operation(summary = "查询全部专业（下拉框，含院系名称，登录即可）")
    @Log(title = "查询专业下拉", businessType = BusinessType.OTHER)
    public R<List<MajorVo>> listAll() {
        return R.ok(majorService.listAll());
    }
}
