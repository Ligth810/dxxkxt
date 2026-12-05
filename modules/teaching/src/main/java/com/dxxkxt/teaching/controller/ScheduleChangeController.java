package com.dxxkxt.teaching.controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dxxkxt.common.core.domain.R;
import com.dxxkxt.common.log.annotation.Log;
import com.dxxkxt.common.log.enums.BusinessType;
import com.dxxkxt.teaching.bo.scheduleChange.ScheduleChangeAdminPageBo;
import com.dxxkxt.teaching.bo.scheduleChange.ScheduleChangeApplyBo;
import com.dxxkxt.teaching.bo.scheduleChange.ScheduleChangeAuditBo;
import com.dxxkxt.teaching.bo.scheduleChange.ScheduleChangeMyBo;
import com.dxxkxt.teaching.service.ScheduleChangeService;
import com.dxxkxt.teaching.vo.scheduleChange.ScheduleChangeVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 调停课管理
 */
@Validated
@RestController
@RequestMapping("/scheduleChange")
@Tag(name = "调停课管理")
public class ScheduleChangeController {

    @Autowired
    private ScheduleChangeService scheduleChangeService;

    @SaCheckRole("teacher")
    @PostMapping("/apply")
    @Operation(summary = "教师提交调停课申请")
    @Log(title = "调停课申请", businessType = BusinessType.INSERT)
    public R<String> apply(@Valid @RequestBody ScheduleChangeApplyBo bo) {
        return scheduleChangeService.apply(bo);
    }

    @SaCheckRole("teacher")
    @PostMapping("/my")
    @Operation(summary = "教师本人申请分页")
    @Log(title = "查询调停课申请", businessType = BusinessType.OTHER)
    public R<Page<ScheduleChangeVo>> my(@Valid @RequestBody ScheduleChangeMyBo bo) {
        return scheduleChangeService.my(bo);
    }

    @SaCheckRole("admin")
    @PostMapping("/page")
    @Operation(summary = "管理端申请分页（可筛选状态）")
    @Log(title = "调停课分页", businessType = BusinessType.OTHER)
    public R<Page<ScheduleChangeVo>> page(@Valid @RequestBody ScheduleChangeAdminPageBo bo) {
        return scheduleChangeService.adminPage(bo);
    }

    @SaCheckRole("admin")
    @PostMapping("/audit")
    @Operation(summary = "审核调停课申请（通过后通知选课学生）")
    @Log(title = "调停课审核", businessType = BusinessType.UPDATE)
    public R<String> audit(@Valid @RequestBody ScheduleChangeAuditBo bo) {
        return scheduleChangeService.audit(bo);
    }
}
