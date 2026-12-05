package com.dxxkxt.teaching.controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dxxkxt.common.core.domain.R;
import com.dxxkxt.common.log.annotation.Log;
import com.dxxkxt.common.log.enums.BusinessType;
import com.dxxkxt.teaching.bo.evaluation.EvaluationAdminPageBo;
import com.dxxkxt.teaching.bo.evaluation.EvaluationSaveBo;
import com.dxxkxt.teaching.bo.evaluation.EvaluationUpdateBo;
import com.dxxkxt.teaching.bo.evaluation.MyEvaluationPageBo;
import com.dxxkxt.teaching.bo.evaluation.TeacherEvaluationPageBo;
import com.dxxkxt.teaching.service.EvaluationService;
import com.dxxkxt.teaching.vo.evaluation.EvaluationSummaryVo;
import com.dxxkxt.teaching.vo.evaluation.EvaluationVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 评教管理
 */
@Validated
@RestController
@RequestMapping("/evaluation")
@Tag(name = "评教管理")
public class EvaluationController {

    @Autowired
    private EvaluationService evaluationService;

    @SaCheckRole("student")
    @PostMapping("/save")
    @Operation(summary = "学生提交评教")
    @Log(title = "提交评教", businessType = BusinessType.INSERT)
    public R<String> save(@Valid @RequestBody EvaluationSaveBo bo) {
        return evaluationService.save(bo);
    }

    @SaCheckRole("student")
    @PostMapping("/update")
    @Operation(summary = "学生修改自己的评教")
    @Log(title = "修改评教", businessType = BusinessType.UPDATE)
    public R<String> update(@Valid @RequestBody EvaluationUpdateBo bo) {
        return evaluationService.update(bo);
    }

    @SaCheckRole("student")
    @PostMapping("/my")
    @Operation(summary = "学生本人已评列表")
    @Log(title = "查询本人评教", businessType = BusinessType.OTHER)
    public R<Page<EvaluationVo>> my(@Valid @RequestBody MyEvaluationPageBo bo) {
        return evaluationService.my(bo);
    }

    @SaCheckRole("teacher")
    @PostMapping("/myTeacher")
    @Operation(summary = "教师课程评教列表（匿名显示匿名学生）")
    @Log(title = "查询课程评教", businessType = BusinessType.OTHER)
    public R<Page<EvaluationVo>> myTeacher(@Valid @RequestBody TeacherEvaluationPageBo bo) {
        return evaluationService.teacherPage(bo);
    }

    @SaCheckRole("teacher")
    @PostMapping("/summary")
    @Operation(summary = "教师各教学班评教汇总")
    @Log(title = "评教汇总", businessType = BusinessType.OTHER)
    public R<List<EvaluationSummaryVo>> summary() {
        return evaluationService.teacherSummary();
    }

    @SaCheckRole("admin")
    @PostMapping("/page")
    @Operation(summary = "管理端全量评教分页")
    @Log(title = "评教分页", businessType = BusinessType.OTHER)
    public R<Page<EvaluationVo>> page(@Valid @RequestBody EvaluationAdminPageBo bo) {
        return evaluationService.adminPage(bo);
    }
}
