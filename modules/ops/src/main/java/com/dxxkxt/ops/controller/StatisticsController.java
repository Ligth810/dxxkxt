package com.dxxkxt.ops.controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import com.dxxkxt.common.core.domain.R;
import com.dxxkxt.common.log.annotation.Log;
import com.dxxkxt.common.log.enums.BusinessType;
import com.dxxkxt.ops.bo.statistics.DashboardBo;
import com.dxxkxt.ops.service.StatisticsService;
import com.dxxkxt.ops.vo.statistics.DashboardVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 运营统计（监控大屏数据源）
 */
@Validated
@RestController
@RequestMapping("/statistics")
@Tag(name = "运营统计大屏")
public class StatisticsController {

    @Autowired
    private StatisticsService statisticsService;

    @SaCheckRole("admin")
    @PostMapping("/dashboard")
    @Operation(summary = "监控大屏数据（semesterId 可空，默认当前学期，一次返回全部统计）")
    @Log(title = "监控大屏数据查询", businessType = BusinessType.SELECT)
    public R<DashboardVo> dashboard(@RequestBody(required = false) DashboardBo bo) {
        return statisticsService.dashboard(bo);
    }
}
