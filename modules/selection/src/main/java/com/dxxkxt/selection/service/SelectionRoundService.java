package com.dxxkxt.selection.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dxxkxt.common.core.domain.R;
import com.dxxkxt.selection.bo.round.RoundBo;
import com.dxxkxt.selection.bo.round.RoundPageBo;
import com.dxxkxt.selection.vo.round.SelectionRoundVo;

/**
 * 选课轮次服务
 */
public interface SelectionRoundService {

    /**
     * 分页查询选课轮次
     */
    Page<SelectionRoundVo> pageRound(RoundPageBo bo);

    /**
     * 新增选课轮次
     */
    R<String> addRound(RoundBo bo);

    /**
     * 修改选课轮次
     */
    R<String> updateRound(RoundBo bo);

    /**
     * 逻辑删除选课轮次（有选课记录的轮次禁止删除）
     */
    R<String> deleteRound(Long id);

    /**
     * 对预选轮次执行志愿抽签
     */
    R<String> lottery(Long id);

    /**
     * 查询某学期当前进行中的选课轮次
     */
    R<SelectionRoundVo> currentRound(Long semesterId);
}
