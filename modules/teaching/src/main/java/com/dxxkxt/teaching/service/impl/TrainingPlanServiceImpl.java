package com.dxxkxt.teaching.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dxxkxt.common.core.domain.R;
import com.dxxkxt.common.satoken.utils.LoginHelper;
import com.dxxkxt.teaching.bo.trainingPlan.PlanCourseItemBo;
import com.dxxkxt.teaching.bo.trainingPlan.PlanCourseSaveBo;
import com.dxxkxt.teaching.bo.trainingPlan.TrainingPlanAddBo;
import com.dxxkxt.teaching.bo.trainingPlan.TrainingPlanPageBo;
import com.dxxkxt.teaching.bo.trainingPlan.TrainingPlanUpdateBo;
import com.dxxkxt.teaching.entity.PlanCourseEntity;
import com.dxxkxt.teaching.entity.TrainingPlanEntity;
import com.dxxkxt.teaching.mapper.PlanCourseMapper;
import com.dxxkxt.teaching.mapper.TeachingCommonMapper;
import com.dxxkxt.teaching.mapper.TrainingPlanMapper;
import com.dxxkxt.teaching.service.TrainingPlanService;
import com.dxxkxt.teaching.vo.score.StudentCourseScoreVo;
import com.dxxkxt.teaching.vo.trainingPlan.MyPlanCourseVo;
import com.dxxkxt.teaching.vo.trainingPlan.MyPlanSummaryVo;
import com.dxxkxt.teaching.vo.trainingPlan.MyTrainingPlanVo;
import com.dxxkxt.teaching.vo.trainingPlan.PlanCourseVo;
import com.dxxkxt.teaching.vo.trainingPlan.TrainingPlanVo;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 培养方案服务实现
 */
@Service
@Transactional
public class TrainingPlanServiceImpl implements TrainingPlanService {

    /** 课程类型：必修 */
    private static final long COURSE_TYPE_REQUIRED = 0L;
    /** 及格分数线 */
    private static final double PASS_SCORE = 60D;

    @Resource
    private TrainingPlanMapper trainingPlanMapper;

    @Resource
    private PlanCourseMapper planCourseMapper;

    @Resource
    private TeachingCommonMapper teachingCommonMapper;

    @Override
    public R<Page<TrainingPlanVo>> page(TrainingPlanPageBo bo) {
        Page<TrainingPlanVo> page = trainingPlanMapper.selectPlanPage(bo.build(), bo.getPlanName(), bo.getMajorId());
        return R.ok(page);
    }

    @Override
    public R<String> add(TrainingPlanAddBo bo) {
        TrainingPlanEntity entity = new TrainingPlanEntity();
        entity.setPlanName(bo.getPlanName());
        entity.setMajorId(bo.getMajorId());
        entity.setGrade(bo.getGrade());
        entity.setTotalCredit(bo.getTotalCredit());
        entity.setDeleted(0L);
        Date now = new Date();
        entity.setCreateTime(now);
        entity.setUpdateTime(now);
        trainingPlanMapper.insert(entity);
        return R.ok("新增成功");
    }

    @Override
    public R<String> update(TrainingPlanUpdateBo bo) {
        TrainingPlanEntity entity = checkPlan(bo.getId());
        entity.setPlanName(bo.getPlanName());
        entity.setMajorId(bo.getMajorId());
        entity.setGrade(bo.getGrade());
        entity.setTotalCredit(bo.getTotalCredit());
        entity.setUpdateTime(new Date());
        trainingPlanMapper.updateById(entity);
        return R.ok("修改成功");
    }

    @Override
    public R<String> delete(Long id) {
        TrainingPlanEntity entity = checkPlan(id);
        entity.setDeleted(1L);
        entity.setUpdateTime(new Date());
        trainingPlanMapper.updateById(entity);
        return R.ok("删除成功");
    }

    @Override
    public R<String> saveCourses(PlanCourseSaveBo bo) {
        checkPlan(bo.getPlanId());
        // 先删后插
        planCourseMapper.delete(new LambdaQueryWrapper<PlanCourseEntity>()
                .eq(PlanCourseEntity::getPlanId, bo.getPlanId()));
        if (CollUtil.isNotEmpty(bo.getCourses())) {
            List<PlanCourseEntity> list = new ArrayList<>();
            for (PlanCourseItemBo item : bo.getCourses()) {
                PlanCourseEntity entity = new PlanCourseEntity();
                entity.setPlanId(bo.getPlanId());
                entity.setCourseId(item.getCourseId());
                entity.setCourseType(item.getCourseType());
                entity.setSuggestTerm(item.getSuggestTerm());
                list.add(entity);
            }
            planCourseMapper.insertBatch(list);
        }
        return R.ok("保存成功");
    }

    @Override
    public R<List<PlanCourseVo>> getCourses(Long planId) {
        return R.ok(planCourseMapper.selectPlanCourses(planId));
    }

    @Override
    public R<MyTrainingPlanVo> my() {
        Long userId = LoginHelper.getLoginUser().getId();
        Long majorId = teachingCommonMapper.selectUserMajorId(userId);
        if (majorId == null) {
            return R.fail("您还没有专业信息，无法查看培养方案");
        }
        // 本人专业最新培养方案
        TrainingPlanEntity plan = trainingPlanMapper.selectOne(new LambdaQueryWrapper<TrainingPlanEntity>()
                .eq(TrainingPlanEntity::getMajorId, majorId)
                .eq(TrainingPlanEntity::getDeleted, 0L)
                .orderByDesc(TrainingPlanEntity::getCreateTime)
                .orderByDesc(TrainingPlanEntity::getId)
                .last("LIMIT 1"));
        if (plan == null) {
            return R.fail("未找到您专业的培养方案");
        }
        List<PlanCourseVo> planCourses = planCourseMapper.selectPlanCourses(plan.getId());
        // 各课程最好成绩
        Map<Long, BigDecimal> bestScores = new HashMap<>();
        for (StudentCourseScoreVo scoreVo : teachingCommonMapper.selectStudentBestScores(userId)) {
            bestScores.put(scoreVo.getCourseId(), scoreVo.getScore());
        }
        List<MyPlanCourseVo> courses = new ArrayList<>();
        BigDecimal requiredCredit = BigDecimal.ZERO;
        BigDecimal completedCredits = BigDecimal.ZERO;
        for (PlanCourseVo planCourse : planCourses) {
            MyPlanCourseVo courseVo = new MyPlanCourseVo();
            courseVo.setCourseId(planCourse.getCourseId());
            courseVo.setCourseName(planCourse.getCourseName());
            courseVo.setCredit(planCourse.getCredit());
            courseVo.setCourseType(planCourse.getCourseType());
            courseVo.setSuggestTerm(planCourse.getSuggestTerm());
            BigDecimal best = bestScores.get(planCourse.getCourseId());
            boolean completed = best != null && best.doubleValue() >= PASS_SCORE;
            courseVo.setCompleted(completed);
            courseVo.setScore(best);
            courses.add(courseVo);
            BigDecimal credit = planCourse.getCredit() == null ? BigDecimal.ZERO : planCourse.getCredit();
            if (completed) {
                completedCredits = completedCredits.add(credit);
            } else if (Objects.equals(planCourse.getCourseType(), COURSE_TYPE_REQUIRED)) {
                requiredCredit = requiredCredit.add(credit);
            }
        }
        BigDecimal totalCredit = plan.getTotalCredit() == null ? BigDecimal.ZERO : plan.getTotalCredit();
        BigDecimal percent = totalCredit.doubleValue() > 0
                ? completedCredits.multiply(new BigDecimal(100)).divide(totalCredit, 1, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;
        MyPlanSummaryVo summary = new MyPlanSummaryVo();
        summary.setRequiredCredit(requiredCredit);
        summary.setCompletedCredits(completedCredits);
        summary.setTotalCredit(totalCredit);
        summary.setPercent(percent);

        MyTrainingPlanVo result = new MyTrainingPlanVo();
        result.setId(plan.getId());
        result.setPlanName(plan.getPlanName());
        result.setMajorId(plan.getMajorId());
        result.setMajorName(teachingCommonMapper.selectMajorName(plan.getMajorId()));
        result.setGrade(plan.getGrade());
        result.setTotalCredit(plan.getTotalCredit());
        result.setCourses(courses);
        result.setSummary(summary);
        return R.ok(result);
    }

    /**
     * 校验培养方案存在且未删除
     */
    private TrainingPlanEntity checkPlan(Long id) {
        TrainingPlanEntity entity = trainingPlanMapper.selectById(id);
        if (entity == null || entity.getDeleted() == null || entity.getDeleted() != 0L) {
            R.serviceException("培养方案不存在");
        }
        return entity;
    }
}
