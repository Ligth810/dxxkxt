package com.dxxkxt.systemLog.service.impl;

import com.dxxkxt.common.log.domain.bo.EventLogBo;
import com.dxxkxt.common.core.utils.MapstructUtils;
import com.dxxkxt.common.log.service.EventLogForUtilService;
import com.dxxkxt.systemLog.mapper.EventLogMapper;
import com.dxxkxt.systemLog.entity.EventLogEntity;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class EventLogForUtilServiceImpl implements EventLogForUtilService {

    @Resource
    private EventLogMapper eventLogMapper;

    @Override
    public void insertEventLog(EventLogBo bo) {
        EventLogEntity eventLogEntity = MapstructUtils.convert(bo, EventLogEntity.class);
        eventLogMapper.insert(eventLogEntity);
    }
}
