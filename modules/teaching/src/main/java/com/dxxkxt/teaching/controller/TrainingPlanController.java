package com.dxxkxt.teaching.controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dxxkxt.common.core.domain.R;
import com.dxxkxt.common.log.annotation.Log;
import com.dxxkxt.common.log.enums.BusinessType;
import com.dxxkxt.teaching.bo.trainingPlan.PlanCourseQueryBo;
import com.dxxkxt.teaching.bo.trainingPlan.PlanCourseSaveBo;
import com.dxxkxt.teaching.bo.trainingPlan.TrainingPlanAddBo;
import com.dxxkxt.teaching.bo.trainingPlan.TrainingPlanPageBo;
import com.dxxkxt.teaching.bo.trainingPlan.TrainingPlanUpdateBo;
import com.dxxkxt.teaching.service.TrainingPlanService;
import com.dxxkxt.teaching.vo.trainingPlan.MyTrainingPlanVo;
import com.dxxkxt.teaching.vo.trainingPlan.PlanCourseVo;
import com.dxxkxt.teaching.vo.trainingPlan.TrainingPlanVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 培养方案管理
 */
@Validated
@RestController
@RequestMapping("/trainingPlan")
@Tag(name = "培养方案管理")
public class TrainingPlanController {

    @Autowired
    private TrainingPlanService trainingPlanService;

    @SaCheckRole("admin")
    @PostMapping("/page")
    @Operation(summary = "培养方案分页")
    @Log(title = "培养方案分页", businessType = BusinessType.OTHER)
    public R<Page<TrainingPlanVo>> page(@Valid @RequestBody TrainingPlanPageBo bo) {
        return trainingPlanService.page(bo);
    }

    @SaCheckRole("admin")
    @PostMapping("/add")
    @Operation(summary = "新增培养方案")
    @Log(title = "新增培养方案", businessType = BusinessType.INSERT)
    public R<String> add(@Valid @RequestBody TrainingPlanAddBo bo) {
        return trainingPlanService.add(bo);
    }

    @SaCheckRole("admin")
    @PostMapping("/update")
    @Operation(summary = "修改培养方案")
    @Log(title = "修改培养方案", businessType = BusinessType.UPDATE)
    public R<String> update(@Valid @RequestBody TrainingPlanUpdateBo bo) {
        return trainingPlanService.update(bo);
    }

    @SaCheckRole("admin")
    @PostMapping("/delete")
    @Operation(summary = "删除培养方案（逻辑删除）")
    @Log(title = "删除培养方案", businessType = BusinessType.DELETE)
    public R<String> delete(@Valid @NotNull(message = "方案ID不能为空") Long id) {
        return trainingPlanService.delete(id);
    }

    @SaCheckRole("admin")
    @PostMapping("/saveCourses")
    @Operation(summary = "保存培养方案课程（先删后插）")
    @Log(title = "保存培养方案课程", businessType = BusinessType.UPDATE)
    public R<String> saveCourses(@Valid @RequestBody PlanCourseSaveBo bo) {
        return trainingPlanService.saveCourses(bo);
    }

    @SaCheckRole("admin")
    @PostMapping("/getCourses")
    @Operation(summary = "查询培养方案课程")
    @Log(title = "查询培养方案课程", businessType = BusinessType.OTHER)
    public R<List<PlanCourseVo>> getCourses(@Valid @RequestBody PlanCourseQueryBo bo) {
        return trainingPlanService.getCourses(bo.getPlanId());
    }

    @SaCheckRole("student")
    @PostMapping("/my")
    @Operation(summary = "学生本人培养方案及完成度")
    @Log(title = "查询本人培养方案", businessType = BusinessType.OTHER)
    public R<MyTrainingPlanVo> my() {
        return trainingPlanService.my();
    }
}
