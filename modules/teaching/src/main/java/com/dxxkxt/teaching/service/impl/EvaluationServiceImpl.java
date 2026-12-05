package com.dxxkxt.teaching.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dxxkxt.common.core.domain.R;
import com.dxxkxt.common.satoken.utils.LoginHelper;
import com.dxxkxt.teaching.bo.evaluation.EvaluationAdminPageBo;
import com.dxxkxt.teaching.bo.evaluation.EvaluationSaveBo;
import com.dxxkxt.teaching.bo.evaluation.EvaluationUpdateBo;
import com.dxxkxt.teaching.bo.evaluation.MyEvaluationPageBo;
import com.dxxkxt.teaching.bo.evaluation.TeacherEvaluationPageBo;
import com.dxxkxt.teaching.entity.EvaluationEntity;
import com.dxxkxt.teaching.mapper.TeachingCourseClassMapper;
import com.dxxkxt.teaching.mapper.EvaluationMapper;
import com.dxxkxt.teaching.mapper.TeachingCommonMapper;
import com.dxxkxt.teaching.service.EvaluationService;
import com.dxxkxt.teaching.vo.evaluation.EvaluationSummaryVo;
import com.dxxkxt.teaching.vo.evaluation.EvaluationVo;
import com.dxxkxt.teaching.vo.score.CourseClassItemVo;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

/**
 * 评教服务实现
 */
@Service
@Transactional
public class EvaluationServiceImpl implements EvaluationService {

    /** 匿名显示名 */
    private static final String ANONYMOUS_NAME = "匿名学生";

    @Resource
    private EvaluationMapper evaluationMapper;

    @Resource
    private TeachingCourseClassMapper teachingCourseClassMapper;

    @Resource
    private TeachingCommonMapper teachingCommonMapper;

    @Override
    public R<String> save(EvaluationSaveBo bo) {
        Long studentId = LoginHelper.getLoginUser().getId();
        CourseClassItemVo courseClass = teachingCourseClassMapper.selectClassById(bo.getCourseClassId());
        if (courseClass == null) {
            R.serviceException("教学班不存在");
        }
        // 校验本人该班有已选记录
        Long selected = teachingCommonMapper.countStudentSelection(studentId, bo.getCourseClassId());
        if (selected == null || selected == 0) {
            R.serviceException("您未选修该课程，不能评教");
        }
        // 校验未评过（uk student+courseClass）
        Long exist = evaluationMapper.selectCount(new LambdaQueryWrapper<EvaluationEntity>()
                .eq(EvaluationEntity::getStudentId, studentId)
                .eq(EvaluationEntity::getCourseClassId, bo.getCourseClassId()));
        if (exist != null && exist > 0) {
            R.serviceException("您已评教过该课程，如需修改请使用修改评教");
        }
        EvaluationEntity entity = new EvaluationEntity();
        entity.setStudentId(studentId);
        entity.setCourseClassId(bo.getCourseClassId());
        entity.setTeacherId(courseClass.getTeacherId());
        entity.setSemesterId(courseClass.getSemesterId());
        entity.setRating(bo.getRating());
        entity.setContent(bo.getContent());
        entity.setAnonymous(bo.getAnonymous() == null ? 0L : bo.getAnonymous());
        entity.setCreateTime(new Date());
        evaluationMapper.insert(entity);
        return R.ok("评教成功");
    }

    @Override
    public R<String> update(EvaluationUpdateBo bo) {
        Long studentId = LoginHelper.getLoginUser().getId();
        EvaluationEntity evaluation = evaluationMapper.selectById(bo.getId());
        if (evaluation == null) {
            return R.fail("评教记录不存在");
        }
        if (!evaluation.getStudentId().equals(studentId)) {
            R.serviceException("只能修改自己的评教");
        }
        evaluation.setRating(bo.getRating());
        evaluation.setContent(bo.getContent());
        if (bo.getAnonymous() != null) {
            evaluation.setAnonymous(bo.getAnonymous());
        }
        evaluationMapper.updateById(evaluation);
        return R.ok("修改成功");
    }

    @Override
    public R<Page<EvaluationVo>> my(MyEvaluationPageBo bo) {
        Long studentId = LoginHelper.getLoginUser().getId();
        Page<EvaluationVo> page = evaluationMapper.selectStudentMyPage(bo.build(), studentId);
        return R.ok(page);
    }

    @Override
    public R<Page<EvaluationVo>> teacherPage(TeacherEvaluationPageBo bo) {
        Long teacherId = LoginHelper.getLoginUser().getId();
        CourseClassItemVo courseClass = teachingCourseClassMapper.selectClassById(bo.getCourseClassId());
        if (courseClass == null) {
            R.serviceException("教学班不存在");
        }
        if (!courseClass.getTeacherId().equals(teacherId)) {
            R.serviceException("只能查看本人课程的评教");
        }
        Page<EvaluationVo> page = evaluationMapper.selectTeacherPage(bo.build(), teacherId, bo.getCourseClassId());
        // 匿名评教隐藏学生姓名
        for (EvaluationVo vo : page.getRecords()) {
            if (vo.getAnonymous() != null && vo.getAnonymous() == 1L) {
                vo.setStudentName(ANONYMOUS_NAME);
            }
        }
        return R.ok(page);
    }

    @Override
    public R<List<EvaluationSummaryVo>> teacherSummary() {
        Long teacherId = LoginHelper.getLoginUser().getId();
        return R.ok(evaluationMapper.selectTeacherSummary(teacherId));
    }

    @Override
    public R<Page<EvaluationVo>> adminPage(EvaluationAdminPageBo bo) {
        return R.ok(evaluationMapper.selectAdminPage(bo.build()));
    }
}
