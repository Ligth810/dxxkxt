package com.dxxkxt.teaching.controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dxxkxt.common.core.domain.R;
import com.dxxkxt.common.log.annotation.Log;
import com.dxxkxt.common.log.enums.BusinessType;
import com.dxxkxt.teaching.bo.score.AdminScorePageBo;
import com.dxxkxt.teaching.bo.score.MyScorePageBo;
import com.dxxkxt.teaching.bo.score.ScoreClassStudentsBo;
import com.dxxkxt.teaching.bo.score.ScoreSaveBatchBo;
import com.dxxkxt.teaching.bo.score.ScoreSubmitBatchBo;
import com.dxxkxt.teaching.service.ScoreService;
import com.dxxkxt.teaching.vo.score.AdminScoreVo;
import com.dxxkxt.teaching.vo.score.ClassStudentScoreVo;
import com.dxxkxt.teaching.vo.score.CourseClassItemVo;
import com.dxxkxt.teaching.vo.score.GpaSummaryVo;
import com.dxxkxt.teaching.vo.score.MyScoreVo;
import com.dxxkxt.teaching.vo.score.ScoreDistributionVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 成绩管理
 */
@Validated
@RestController
@RequestMapping("/score")
@Tag(name = "成绩管理")
public class ScoreController {

    @Autowired
    private ScoreService scoreService;

    @SaCheckRole("teacher")
    @PostMapping("/classList")
    @Operation(summary = "教师任教教学班下拉列表")
    @Log(title = "教学班列表", businessType = BusinessType.OTHER)
    public R<List<CourseClassItemVo>> classList() {
        return scoreService.teacherClassList();
    }

    @SaCheckRole("teacher")
    @PostMapping("/students")
    @Operation(summary = "教学班学生成绩列表")
    @Log(title = "查询教学班学生", businessType = BusinessType.OTHER)
    public R<List<ClassStudentScoreVo>> students(@Valid @RequestBody ScoreClassStudentsBo bo) {
        return scoreService.classStudents(bo);
    }

    @SaCheckRole("teacher")
    @PostMapping("/saveBatch")
    @Operation(summary = "批量保存成绩（草稿）")
    @Log(title = "保存成绩", businessType = BusinessType.UPDATE)
    public R<String> saveBatch(@Valid @RequestBody ScoreSaveBatchBo bo) {
        return scoreService.saveBatch(bo);
    }

    @SaCheckRole("teacher")
    @PostMapping("/submitBatch")
    @Operation(summary = "提交成绩（计算等级与绩点）")
    @Log(title = "提交成绩", businessType = BusinessType.UPDATE)
    public R<String> submitBatch(@Valid @RequestBody ScoreSubmitBatchBo bo) {
        return scoreService.submitBatch(bo);
    }

    @SaCheckRole("teacher")
    @PostMapping("/distribution")
    @Operation(summary = "成绩分布（各分数段人数）")
    @Log(title = "成绩分布", businessType = BusinessType.OTHER)
    public R<List<ScoreDistributionVo>> distribution(@Valid @NotNull(message = "教学班ID不能为空") Long courseClassId) {
        return scoreService.distribution(courseClassId);
    }

    @SaCheckRole("student")
    @PostMapping("/my")
    @Operation(summary = "学生本人成绩分页（可筛选学期）")
    @Log(title = "查询本人成绩", businessType = BusinessType.OTHER)
    public R<Page<MyScoreVo>> my(@Valid @RequestBody MyScorePageBo bo) {
        return scoreService.myScores(bo);
    }

    @SaCheckRole("student")
    @PostMapping("/myGpa")
    @Operation(summary = "学生GPA汇总（按学期+总计）")
    @Log(title = "查询GPA", businessType = BusinessType.OTHER)
    public R<GpaSummaryVo> myGpa() {
        return scoreService.myGpa();
    }

    @SaCheckRole("teacher")
    @GetMapping("/exportTemplate")
    @Operation(summary = "导出成绩导入模板xlsx")
    @Log(title = "导出成绩模板", businessType = BusinessType.EXPORT)
    public void exportTemplate(@Valid @NotNull(message = "教学班ID不能为空") Long courseClassId) {
        scoreService.exportTemplate(courseClassId);
    }

    @SaCheckRole("teacher")
    @PostMapping("/import")
    @Operation(summary = "Excel导入成绩（按学号回填）")
    @Log(title = "导入成绩", businessType = BusinessType.IMPORT)
    public R<String> importScores(@RequestParam("file") MultipartFile file,
                                  @RequestParam("courseClassId") @NotNull(message = "教学班ID不能为空") Long courseClassId) {
        return scoreService.importScores(file, courseClassId);
    }

    @SaCheckRole("admin")
    @PostMapping("/page")
    @Operation(summary = "管理端成绩分页（筛选学期/课程/学生姓名）")
    @Log(title = "成绩分页", businessType = BusinessType.OTHER)
    public R<Page<AdminScoreVo>> page(@Valid @RequestBody AdminScorePageBo bo) {
        return scoreService.adminPage(bo);
    }
}
