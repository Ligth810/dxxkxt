package com.dxxkxt.common.log.util;

import com.dxxkxt.common.log.domain.bo.EventLogBo;
import com.dxxkxt.common.core.utils.SpringUtils;
import com.dxxkxt.common.log.enums.LogRateEnum;
import com.dxxkxt.common.log.enums.LogTypeEnum;
import com.dxxkxt.common.satoken.domain.LoginUserDO;
import com.dxxkxt.common.log.service.AsyncLogService;
import java.util.Date;

public class LogUtil {

    public static void eventLog(LoginUserDO user, String type, String event, String level) {
        AsyncLogService asyncLogService = SpringUtils.getBean(AsyncLogService.class);
        EventLogBo log = new EventLogBo();
        log.setUserId(user.getId());
        log.setUsername(user.getUsername());
        if (type == null) {
            log.setType(LogTypeEnum.SYSTEM.getType());
        } else {
            log.setType(type);
        }
        log.setUserTypeDm(user.getUserTypeDm());
        log.setUserTypeName(user.getUserTypeName());
        log.setTime(new Date());
        log.setEvent(event);
        if (level == null) {
            log.setRate(LogRateEnum.INFO.getRate());
        } else {
            log.setRate(level);
        }
        asyncLogService.saveLog(log);
    }
}
