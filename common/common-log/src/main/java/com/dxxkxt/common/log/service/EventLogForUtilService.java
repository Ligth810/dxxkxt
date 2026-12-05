package com.dxxkxt.common.log.service;

import com.dxxkxt.common.log.domain.bo.EventLogBo;

/**
 * 事件日志落库接口，由业务模块（system-log）提供实现
 */
public interface EventLogForUtilService {

    /**
     * 新增操作日志
     *
     * @param bo 操作日志对象
     */
    void insertEventLog(EventLogBo bo);
}
