package com.dxxkxt.selection.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dxxkxt.common.core.domain.R;
import com.dxxkxt.selection.bo.selection.AvailableBo;
import com.dxxkxt.selection.bo.selection.ClassIdBo;
import com.dxxkxt.selection.bo.selection.WishBo;
import com.dxxkxt.selection.vo.selection.AvailableClassVo;
import com.dxxkxt.selection.vo.selection.MySelectionVo;

/**
 * 学生选课服务
 */
public interface StudentSelectionService {

    /**
     * 分页查询当前轮次可选教学班列表
     */
    Page<AvailableClassVo> availablePage(AvailableBo bo);

    /**
     * 提交预选志愿（仅预选轮次进行中）
     */
    R<String> submitWish(WishBo bo);

    /**
     * 补选/退改选轮次直接选课，满员自动进入候补队列
     */
    R<String> enroll(ClassIdBo bo);

    /**
     * 退课并触发候补递补
     */
    R<String> withdraw(ClassIdBo bo);

    /**
     * 取消候补
     */
    R<String> cancelWaitlist(ClassIdBo bo);

    /**
     * 我的选课数据聚合（已选/志愿/候补）
     */
    R<MySelectionVo> mySelection();
}
