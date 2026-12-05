package com.dxxkxt.ops.service;

import com.dxxkxt.common.core.domain.R;
import com.dxxkxt.ops.bo.statistics.DashboardBo;
import com.dxxkxt.ops.vo.statistics.DashboardVo;

/**
 * 统计大屏服务
 */
public interface StatisticsService {

    /**
     * 一次性获取监控大屏数据
     *
     * @param bo semesterId 可空，默认当前学期
     */
    R<DashboardVo> dashboard(DashboardBo bo);
}
