package com.dxxkxt.systemLog.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dxxkxt.common.core.domain.R;
import com.dxxkxt.common.mybatisPlus.page.PageParam;
import com.dxxkxt.systemLog.bo.systemLog.GetSystemLogPageBo;
import com.dxxkxt.systemLog.bo.systemLog.SystemLogBo;
import com.dxxkxt.systemLog.vo.systemLog.SystemLogVo;

public interface SystemLogService {

    /**
     * @description 查询操作日志分页列表
     * @author 黄家力
     * @date 2026/8/29 02:17
     * @param bo 操作日志查询对象
     * @return Page<SystemLogVo>
     */
    Page<SystemLogVo> selectPageLogList(GetSystemLogPageBo bo, PageParam pageParam);

    /**
     * @description 新增操作日志
     * @author 黄家力
     * @date 2026/8/29 02:18
     * @param bo 操作日志对象
     */
    void insertLog(SystemLogBo bo);

    /**
     * @description 批量删除系统操作日志
     * @author 黄家力
     * @date 2026/8/29 02:28
     * @param operIds 操作日志ID数组
     * @return 影响行数
     */
    int deleteLogByIds(Long[] operIds);

    /**
     * @description 查询操作日志详细
     * @author 黄家力
     * @date 2026/8/29 02:29
     * @param id 操作日志ID
     * @return 操作日志对象
     */
    R<SystemLogVo> selectLogById(Long id);

    /**
     * @description 清空操作日志
     * @author 黄家力
     * @date 2026/8/29 02:27
     */
    void cleanLog();
}
