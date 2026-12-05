package com.dxxkxt.selection.controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dxxkxt.common.core.domain.R;
import com.dxxkxt.common.idempotent.annotation.RepeatSubmit;
import com.dxxkxt.common.log.annotation.Log;
import com.dxxkxt.common.log.enums.BusinessType;
import com.dxxkxt.selection.bo.selection.AvailableBo;
import com.dxxkxt.selection.bo.selection.ClassIdBo;
import com.dxxkxt.selection.bo.selection.WishBo;
import com.dxxkxt.selection.service.StudentSelectionService;
import com.dxxkxt.selection.vo.selection.AvailableClassVo;
import com.dxxkxt.selection.vo.selection.MySelectionVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 学生选课
 */
@Validated
@RestController
@RequestMapping("/selection")
@SaCheckRole("student")
@Tag(name = "学生选课")
public class StudentSelectionController {

    @Autowired
    private StudentSelectionService studentSelectionService;

    @PostMapping("/available")
    @Operation(summary = "分页查询当前轮次可选教学班（支持课程名模糊/课程类型/院系筛选，附带冲突与先修课标记）")
    @Log(title = "查询可选课程", businessType = BusinessType.SELECT)
    public R<Page<AvailableClassVo>> available(@Valid @RequestBody AvailableBo bo) {
        return R.ok(studentSelectionService.availablePage(bo));
    }

    @PostMapping("/submitWish")
    @Operation(summary = "提交预选志愿（仅预选轮次进行中，每轮最多3个志愿）")
    @Log(title = "提交选课志愿", businessType = BusinessType.INSERT)
    @RepeatSubmit
    public R<String> submitWish(@Valid @RequestBody WishBo bo) {
        return studentSelectionService.submitWish(bo);
    }

    @PostMapping("/enroll")
    @Operation(summary = "补选/退改选轮次直接选课（余量不足自动加入候补队列）")
    @Log(title = "补选选课", businessType = BusinessType.INSERT)
    @RepeatSubmit
    public R<String> enroll(@Valid @RequestBody ClassIdBo bo) {
        return studentSelectionService.enroll(bo);
    }

    @PostMapping("/withdraw")
    @Operation(summary = "退课（释放余量并自动候补递补）")
    @Log(title = "退课", businessType = BusinessType.UPDATE)
    @RepeatSubmit
    public R<String> withdraw(@Valid @RequestBody ClassIdBo bo) {
        return studentSelectionService.withdraw(bo);
    }

    @PostMapping("/cancelWaitlist")
    @Operation(summary = "取消候补")
    @Log(title = "取消候补", businessType = BusinessType.UPDATE)
    @RepeatSubmit
    public R<String> cancelWaitlist(@Valid @RequestBody ClassIdBo bo) {
        return studentSelectionService.cancelWaitlist(bo);
    }

    @PostMapping("/my")
    @Operation(summary = "我的选课数据聚合（当前学期已选记录/志愿/候补及排名）")
    @Log(title = "我的选课", businessType = BusinessType.SELECT)
    public R<MySelectionVo> my() {
        return studentSelectionService.mySelection();
    }
}
