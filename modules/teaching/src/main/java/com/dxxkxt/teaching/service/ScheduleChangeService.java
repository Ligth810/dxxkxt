package com.dxxkxt.teaching.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dxxkxt.common.core.domain.R;
import com.dxxkxt.teaching.bo.scheduleChange.ScheduleChangeAdminPageBo;
import com.dxxkxt.teaching.bo.scheduleChange.ScheduleChangeApplyBo;
import com.dxxkxt.teaching.bo.scheduleChange.ScheduleChangeAuditBo;
import com.dxxkxt.teaching.bo.scheduleChange.ScheduleChangeMyBo;
import com.dxxkxt.teaching.vo.scheduleChange.ScheduleChangeVo;

/**
 * 调停课服务
 */
public interface ScheduleChangeService {

    /** 教师提交调停课申请 */
    R<String> apply(ScheduleChangeApplyBo bo);

    /** 教师本人申请分页 */
    R<Page<ScheduleChangeVo>> my(ScheduleChangeMyBo bo);

    /** 管理端申请分页 */
    R<Page<ScheduleChangeVo>> adminPage(ScheduleChangeAdminPageBo bo);

    /** 审核调停课申请 */
    R<String> audit(ScheduleChangeAuditBo bo);
}
