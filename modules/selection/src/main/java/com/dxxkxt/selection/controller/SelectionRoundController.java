package com.dxxkxt.selection.controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dxxkxt.common.core.domain.R;
import com.dxxkxt.common.idempotent.annotation.RepeatSubmit;
import com.dxxkxt.common.log.annotation.Log;
import com.dxxkxt.common.log.enums.BusinessType;
import com.dxxkxt.selection.bo.round.RoundBo;
import com.dxxkxt.selection.bo.round.RoundPageBo;
import com.dxxkxt.selection.service.SelectionRoundService;
import com.dxxkxt.selection.vo.round.SelectionRoundVo;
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
 * 选课轮次管理（管理员）
 */
@Validated
@RestController
@RequestMapping("/selectionRound")
@Tag(name = "选课轮次管理")
public class SelectionRoundController {

    @Autowired
    private SelectionRoundService roundService;

    @SaCheckRole("admin")
    @PostMapping("/page")
    @Operation(summary = "分页查询选课轮次（可按学期/类型/状态/名称筛选）")
    @Log(title = "查询选课轮次", businessType = BusinessType.SELECT)
    public R<Page<SelectionRoundVo>> page(@Valid @RequestBody RoundPageBo bo) {
        return R.ok(roundService.pageRound(bo));
    }

    @SaCheckRole("admin")
    @PostMapping("/add")
    @Operation(summary = "新增选课轮次")
    @Log(title = "新增选课轮次", businessType = BusinessType.INSERT)
    @RepeatSubmit
    public R<String> add(@Valid @RequestBody RoundBo bo) {
        return roundService.addRound(bo);
    }

    @SaCheckRole("admin")
    @PostMapping("/update")
    @Operation(summary = "修改选课轮次")
    @Log(title = "修改选课轮次", businessType = BusinessType.UPDATE)
    public R<String> update(@Valid @RequestBody RoundBo bo) {
        return roundService.updateRound(bo);
    }

    @SaCheckRole("admin")
    @PostMapping("/delete")
    @Operation(summary = "删除选课轮次（逻辑删除，有选课记录的轮次禁止删除）")
    @Parameters({
            @Parameter(name = "id", description = "轮次ID", required = true)
    })
    @Log(title = "删除选课轮次", businessType = BusinessType.DELETE)
    public R<String> delete(@Valid @NotNull(message = "轮次ID不能为空") Long id) {
        return roundService.deleteRound(id);
    }

    @SaCheckRole("admin")
    @PostMapping("/lottery")
    @Operation(summary = "执行预选志愿抽签（仅对 round_type=1 且 status=2 且未抽签的轮次）")
    @Parameters({
            @Parameter(name = "id", description = "轮次ID", required = true)
    })
    @Log(title = "执行预选抽签", businessType = BusinessType.UPDATE)
    public R<String> lottery(@Valid @NotNull(message = "轮次ID不能为空") Long id) {
        return roundService.lottery(id);
    }

    @PostMapping("/current")
    @Operation(summary = "查询当前进行中的选课轮次（任意登录用户，无进行中轮次返回空提示不在选课期）")
    @Parameters({
            @Parameter(name = "semesterId", description = "学期ID", required = true)
    })
    @Log(title = "查询当前选课轮次", businessType = BusinessType.SELECT)
    public R<SelectionRoundVo> current(Long semesterId) {
        return roundService.currentRound(semesterId);
    }
}
