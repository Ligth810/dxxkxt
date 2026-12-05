package com.dxxkxt.teaching.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dxxkxt.common.core.domain.R;
import com.dxxkxt.teaching.bo.trainingPlan.PlanCourseSaveBo;
import com.dxxkxt.teaching.bo.trainingPlan.TrainingPlanAddBo;
import com.dxxkxt.teaching.bo.trainingPlan.TrainingPlanPageBo;
import com.dxxkxt.teaching.bo.trainingPlan.TrainingPlanUpdateBo;
import com.dxxkxt.teaching.vo.trainingPlan.MyTrainingPlanVo;
import com.dxxkxt.teaching.vo.trainingPlan.PlanCourseVo;
import com.dxxkxt.teaching.vo.trainingPlan.TrainingPlanVo;

import java.util.List;

/**
 * 培养方案服务
 */
public interface TrainingPlanService {

    /** 培养方案分页 */
    R<Page<TrainingPlanVo>> page(TrainingPlanPageBo bo);

    /** 新增培养方案 */
    R<String> add(TrainingPlanAddBo bo);

    /** 修改培养方案 */
    R<String> update(TrainingPlanUpdateBo bo);

    /** 逻辑删除培养方案 */
    R<String> delete(Long id);

    /** 保存培养方案课程（先删后插） */
    R<String> saveCourses(PlanCourseSaveBo bo);

    /** 查询培养方案课程 */
    R<List<PlanCourseVo>> getCourses(Long planId);

    /** 学生本人培养方案及完成度 */
    R<MyTrainingPlanVo> my();
}
