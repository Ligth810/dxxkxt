package com.dxxkxt.systemLog.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dxxkxt.common.satoken.domain.LoginUserDO;
import com.dxxkxt.common.satoken.utils.LoginHelper;
import com.dxxkxt.systemLog.mapper.EventLogMapper;
import com.dxxkxt.systemLog.bo.eventLog.GetEventLogPageListBo;
import com.dxxkxt.systemLog.vo.eventLog.GetEventLogPageListVo;
import com.dxxkxt.systemLog.service.EventLogService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class EventLogServiceImpl implements EventLogService {

    @Resource
    private EventLogMapper eventLogMapper;

    @Override
    public IPage<GetEventLogPageListVo> getEventLogPageList(GetEventLogPageListBo bo) {
        LoginUserDO loginUser = LoginHelper.getLoginUser();
        String username = loginUser.getUsername();
        Long userTypeDm = loginUser.getUserTypeDm();
        IPage<GetEventLogPageListVo> page = new Page<>(bo.getPageNum(), bo.getPageSize());
        return eventLogMapper.getEventLogPageList(page, bo, username, userTypeDm);
    }
}
