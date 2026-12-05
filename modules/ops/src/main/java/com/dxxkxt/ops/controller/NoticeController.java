package com.dxxkxt.ops.controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dxxkxt.common.core.domain.R;
import com.dxxkxt.common.log.annotation.Log;
import com.dxxkxt.common.log.enums.BusinessType;
import com.dxxkxt.ops.bo.notice.SaveNoticeBo;
import com.dxxkxt.ops.bo.notice.SelectNoticeBo;
import com.dxxkxt.ops.service.NoticeService;
import com.dxxkxt.ops.vo.notice.NoticeVo;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 公告管理
 */
@Validated
@RestController
@RequestMapping("/notice")
@Tag(name = "公告管理")
public class NoticeController {

    @Autowired
    private NoticeService noticeService;

    @SaCheckRole("admin")
    @PostMapping("/page")
    @Operation(summary = "分页查询公告（管理端，标题模糊）")
    @Log(title = "公告分页查询", businessType = BusinessType.SELECT)
    public R<Page<NoticeVo>> page(@Valid @RequestBody SelectNoticeBo bo) {
        return noticeService.page(bo);
    }

    @SaCheckRole("admin")
    @PostMapping("/add")
    @Operation(summary = "发布公告")
    @Log(title = "发布公告", businessType = BusinessType.INSERT)
    public R<String> add(@Valid @RequestBody SaveNoticeBo bo) {
        return noticeService.add(bo);
    }

    @SaCheckRole("admin")
    @PostMapping("/update")
    @Operation(summary = "修改公告")
    @Log(title = "修改公告", businessType = BusinessType.UPDATE)
    public R<String> update(@Valid @RequestBody SaveNoticeBo bo) {
        return noticeService.update(bo);
    }

    @SaCheckRole("admin")
    @PostMapping("/delete")
    @Operation(summary = "删除公告（逻辑删除）")
    @Parameters({
            @Parameter(name = "id", description = "公告id", required = true)
    })
    @Log(title = "删除公告", businessType = BusinessType.DELETE)
    public R<String> delete(@Valid @NotNull(message = "公告id不能为空") @RequestParam("id") Long id) {
        return noticeService.delete(id);
    }

    @SaCheckRole("admin")
    @PostMapping("/top")
    @Operation(summary = "公告置顶切换")
    @Parameters({
            @Parameter(name = "id", description = "公告id", required = true),
            @Parameter(name = "topFlag", description = "是否置顶：0否 1是", required = true)
    })
    @Log(title = "公告置顶切换", businessType = BusinessType.UPDATE)
    public R<String> top(@Valid @NotNull(message = "公告id不能为空") @RequestParam("id") Long id,
                         @Valid @NotNull(message = "置顶标识不能为空") @RequestParam("topFlag") Long topFlag) {
        return noticeService.top(id, topFlag);
    }

    @PostMapping("/list")
    @Operation(summary = "分页查询公告（所有登录用户，置顶优先，发布时间倒序）")
    @Log(title = "公告列表查询", businessType = BusinessType.SELECT)
    public R<Page<NoticeVo>> list(@Valid @RequestBody SelectNoticeBo bo) {
        return noticeService.list(bo);
    }

    @PostMapping("/getById")
    @Operation(summary = "根据id获取公告详情")
    @Parameters({
            @Parameter(name = "id", description = "公告id", required = true)
    })
    @Log(title = "公告详情查询", businessType = BusinessType.SELECT)
    public R<NoticeVo> getById(@Valid @NotNull(message = "公告id不能为空") @RequestParam("id") Long id) {
        return noticeService.getById(id);
    }
}
