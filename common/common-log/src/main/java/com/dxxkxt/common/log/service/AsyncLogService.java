package com.dxxkxt.common.log.service;

import com.dxxkxt.common.log.domain.bo.EventLogBo;
import jakarta.annotation.Resource;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class AsyncLogService {

    @Resource
    private EventLogForUtilService eventLogForUtilService;

    @Async
    public void saveLog(EventLogBo bo) {
        eventLogForUtilService.insertEventLog(bo);
    }
}
