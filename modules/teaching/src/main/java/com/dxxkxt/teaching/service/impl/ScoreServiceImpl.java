package com.dxxkxt.teaching.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateUtil;
import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.support.ExcelTypeEnum;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dxxkxt.common.core.domain.R;
import com.dxxkxt.common.core.utils.ServletUtils;
import com.dxxkxt.common.excel.utils.ExcelUtil;
import com.dxxkxt.common.file.FileUtils;
import com.dxxkxt.common.satoken.utils.LoginHelper;
import com.dxxkxt.teaching.bo.score.AdminScorePageBo;
import com.dxxkxt.teaching.bo.score.MyScorePageBo;
import com.dxxkxt.teaching.bo.score.ScoreClassStudentsBo;
import com.dxxkxt.teaching.bo.score.ScoreItemBo;
import com.dxxkxt.teaching.bo.score.ScoreSaveBatchBo;
import com.dxxkxt.teaching.bo.score.ScoreSubmitBatchBo;
import com.dxxkxt.teaching.entity.ScoreEntity;
import com.dxxkxt.teaching.mapper.TeachingCourseClassMapper;
import com.dxxkxt.teaching.mapper.ScoreMapper;
import com.dxxkxt.teaching.mapper.TeachingCommonMapper;
import com.dxxkxt.teaching.service.ScoreService;
import com.dxxkxt.teaching.vo.score.AdminScoreVo;
import com.dxxkxt.teaching.vo.score.ClassStudentScoreVo;
import com.dxxkxt.teaching.vo.score.CourseClassItemVo;
import com.dxxkxt.teaching.vo.score.GpaSemesterVo;
import com.dxxkxt.teaching.vo.score.GpaSummaryVo;
import com.dxxkxt.teaching.vo.score.MyScoreVo;
import com.dxxkxt.teaching.vo.score.ScoreDistributionVo;
import com.dxxkxt.teaching.vo.score.ScoreImportRowVo;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 成绩服务实现
 */
@Service
@Transactional
public class ScoreServiceImpl implements ScoreService {

    /** 分数段下限（含） */
    private static final int[] SEGMENT_MIN = {90, 80, 70, 60, 0};
    /** 分数段上限（含） */
    private static final int[] SEGMENT_MAX = {100, 89, 79, 69, 59};
    /** 分数段名称 */
    private static final String[] SEGMENT_NAMES = {"优秀", "良好", "中等", "及格", "不及格"};

    @Resource
    private ScoreMapper scoreMapper;

    @Resource
    private TeachingCourseClassMapper teachingCourseClassMapper;

    @Resource
    private TeachingCommonMapper teachingCommonMapper;

    @Override
    public R<List<CourseClassItemVo>> teacherClassList() {
        Long teacherId = LoginHelper.getLoginUser().getId();
        return R.ok(teachingCourseClassMapper.selectTeacherClassList(teacherId));
    }

    @Override
    public R<List<ClassStudentScoreVo>> classStudents(ScoreClassStudentsBo bo) {
        checkTeacherClass(bo.getCourseClassId());
        return R.ok(scoreMapper.selectClassStudents(bo.getCourseClassId()));
    }

    @Override
    public R<String> saveBatch(ScoreSaveBatchBo bo) {
        CourseClassItemVo courseClass = checkTeacherClass(bo.getCourseClassId());
        Set<Long> studentIds = new HashSet<>(teachingCommonMapper.selectClassStudentIds(bo.getCourseClassId()));
        Date now = new Date();
        for (ScoreItemBo item : bo.getScores()) {
            if (!studentIds.contains(item.getStudentId())) {
                R.serviceException("学生未选修本课程，无法录入成绩");
            }
            upsertScore(item.getStudentId(), item.getScore(), courseClass, now);
        }
        return R.ok("保存成功");
    }

    @Override
    public R<String> submitBatch(ScoreSubmitBatchBo bo) {
        checkTeacherClass(bo.getCourseClassId());
        List<ScoreEntity> drafts = scoreMapper.selectList(new LambdaQueryWrapper<ScoreEntity>()
                .eq(ScoreEntity::getCourseClassId, bo.getCourseClassId())
                .eq(ScoreEntity::getStatus, 0L));
        if (CollUtil.isEmpty(drafts)) {
            return R.fail("没有可提交的草稿成绩");
        }
        for (ScoreEntity draft : drafts) {
            if (draft.getScore() == null) {
                R.serviceException("存在未录入分数的成绩，请补全后再提交");
            }
        }
        Date now = new Date();
        for (ScoreEntity draft : drafts) {
            draft.setStatus(1L);
            draft.setGradeLevel(calcGradeLevel(draft.getScore()));
            draft.setGpaPoint(calcGpaPoint(draft.getScore()));
            draft.setUpdateTime(now);
        }
        scoreMapper.updateBatchById(drafts);
        return R.ok("提交成功");
    }

    @Override
    public R<List<ScoreDistributionVo>> distribution(Long courseClassId) {
        checkTeacherClass(courseClassId);
        List<ScoreEntity> scores = scoreMapper.selectList(new LambdaQueryWrapper<ScoreEntity>()
                .eq(ScoreEntity::getCourseClassId, courseClassId)
                .eq(ScoreEntity::getStatus, 1L)
                .isNotNull(ScoreEntity::getScore));
        long[] counts = new long[SEGMENT_NAMES.length];
        for (ScoreEntity scoreEntity : scores) {
            counts[bucketIndex(scoreEntity.getScore().doubleValue())]++;
        }
        List<ScoreDistributionVo> result = new ArrayList<>();
        for (int i = 0; i < SEGMENT_NAMES.length; i++) {
            result.add(new ScoreDistributionVo(SEGMENT_NAMES[i], SEGMENT_MIN[i], SEGMENT_MAX[i], counts[i]));
        }
        return R.ok(result);
    }

    @Override
    public R<Page<MyScoreVo>> myScores(MyScorePageBo bo) {
        Long studentId = LoginHelper.getLoginUser().getId();
        Page<MyScoreVo> page = scoreMapper.selectMyScorePage(bo.build(), studentId, bo.getSemesterId());
        return R.ok(page);
    }

    @Override
    public R<GpaSummaryVo> myGpa() {
        Long studentId = LoginHelper.getLoginUser().getId();
        List<MyScoreVo> rows = scoreMapper.selectStudentScoreRows(studentId);
        // 按学期分组（保持学期顺序）
        Map<Long, List<MyScoreVo>> bySemester = new LinkedHashMap<>();
        for (MyScoreVo row : rows) {
            bySemester.computeIfAbsent(row.getSemesterId(), k -> new ArrayList<>()).add(row);
        }
        List<GpaSemesterVo> semesters = new ArrayList<>();
        BigDecimal totalWeighted = BigDecimal.ZERO;
        BigDecimal totalCredit = BigDecimal.ZERO;
        BigDecimal creditsOverall = BigDecimal.ZERO;
        for (Map.Entry<Long, List<MyScoreVo>> entry : bySemester.entrySet()) {
            BigDecimal semCredit = BigDecimal.ZERO;
            BigDecimal semWeighted = BigDecimal.ZERO;
            BigDecimal semScoreSum = BigDecimal.ZERO;
            BigDecimal semPassedCredit = BigDecimal.ZERO;
            for (MyScoreVo row : entry.getValue()) {
                BigDecimal credit = row.getCredit() == null ? BigDecimal.ZERO : row.getCredit();
                semCredit = semCredit.add(credit);
                semScoreSum = semScoreSum.add(row.getScore());
                semWeighted = semWeighted.add((row.getGpaPoint() == null ? BigDecimal.ZERO : row.getGpaPoint()).multiply(credit));
                if (row.getScore().doubleValue() >= 60) {
                    semPassedCredit = semPassedCredit.add(credit);
                }
            }
            GpaSemesterVo vo = new GpaSemesterVo();
            vo.setSemesterId(entry.getKey());
            vo.setSemesterName(entry.getValue().get(0).getSemesterName());
            vo.setCredits(semPassedCredit);
            vo.setAvgScore(round2(semScoreSum.divide(new BigDecimal(entry.getValue().size()), 2, RoundingMode.HALF_UP)));
            vo.setGpa(round2(semCredit.doubleValue() > 0
                    ? semWeighted.divide(semCredit, 2, RoundingMode.HALF_UP) : BigDecimal.ZERO));
            semesters.add(vo);
            totalWeighted = totalWeighted.add(semWeighted);
            totalCredit = totalCredit.add(semCredit);
            creditsOverall = creditsOverall.add(semPassedCredit);
        }
        GpaSummaryVo summary = new GpaSummaryVo();
        summary.setSemesters(semesters);
        summary.setGpaOverall(round2(totalCredit.doubleValue() > 0
                ? totalWeighted.divide(totalCredit, 2, RoundingMode.HALF_UP) : BigDecimal.ZERO));
        summary.setCreditsOverall(round2(creditsOverall));
        return R.ok(summary);
    }

    @Override
    public void exportTemplate(Long courseClassId) {
        checkTeacherClass(courseClassId);
        List<ClassStudentScoreVo> students = scoreMapper.selectClassStudents(courseClassId);
        List<ScoreImportRowVo> rows = new ArrayList<>();
        for (ClassStudentScoreVo student : students) {
            rows.add(new ScoreImportRowVo(student.getStudentNo(), student.getStudentName(), null));
        }
        try {
            final HttpServletResponse response = ServletUtils.getResponse();
            FileUtils.setAttachmentResponseHeader(response,
                    "成绩导入模板" + DateUtil.format(new Date(), DatePattern.PURE_DATETIME_PATTERN) + ".xlsx");
            EasyExcel.write(response.getOutputStream(), ScoreImportRowVo.class)
                    .excelType(ExcelTypeEnum.XLSX)
                    //一定要设置true，否则写入结束时不会自动关闭文件流
                    .autoCloseStream(true)
                    .sheet("Sheet1")
                    .doWrite(rows);
        } catch (Exception e) {
            R.serviceException("导出失败", e.getMessage());
        }
    }

    @Override
    public R<String> importScores(MultipartFile file, Long courseClassId) {
        CourseClassItemVo courseClass = checkTeacherClass(courseClassId);
        if (file == null || file.isEmpty()) {
            return R.fail("请选择要导入的文件");
        }
        List<ScoreImportRowVo> rows;
        try {
            rows = ExcelUtil.importExcel(file.getInputStream(), ScoreImportRowVo.class);
        } catch (Exception e) {
            return R.fail("文件读取失败，请检查文件格式");
        }
        if (CollUtil.isEmpty(rows)) {
            return R.fail("导入数据为空");
        }
        Set<Long> studentIds = new HashSet<>(teachingCommonMapper.selectClassStudentIds(courseClassId));
        Date now = new Date();
        int count = 0;
        for (ScoreImportRowVo row : rows) {
            String studentNo = row.getStudentNo() == null ? "" : row.getStudentNo().trim();
            if (studentNo.isEmpty()) {
                R.serviceException("存在学号为空的行，请检查模板");
            }
            Long userId = teachingCommonMapper.selectUserIdByStudentNo(studentNo);
            if (userId == null) {
                R.serviceException("学号 " + studentNo + " 不存在");
            }
            if (!studentIds.contains(userId)) {
                R.serviceException("学号 " + studentNo + " 未选修本课程");
            }
            if (row.getScore() != null
                    && (row.getScore().doubleValue() < 0 || row.getScore().doubleValue() > 100)) {
                R.serviceException("学号 " + studentNo + " 的成绩超出0-100范围");
            }
            upsertScore(userId, row.getScore(), courseClass, now);
            count++;
        }
        return R.ok("导入成功，共 " + count + " 条");
    }

    @Override
    public R<Page<AdminScoreVo>> adminPage(AdminScorePageBo bo) {
        Page<AdminScoreVo> page = scoreMapper.selectAdminScorePage(bo.build(), bo.getSemesterId(), bo.getCourseId(), bo.getStudentName());
        return R.ok(page);
    }

    /**
     * 校验教学班存在且属于当前教师
     */
    private CourseClassItemVo checkTeacherClass(Long courseClassId) {
        CourseClassItemVo courseClass = teachingCourseClassMapper.selectClassById(courseClassId);
        if (courseClass == null) {
            R.serviceException("教学班不存在");
        }
        Long userId = LoginHelper.getLoginUser().getId();
        if (!courseClass.getTeacherId().equals(userId)) {
            R.serviceException("只能操作本人任教的教学班");
        }
        return courseClass;
    }

    /**
     * 按学号+教学班 upsert 成绩（保存为草稿，清空等级绩点）
     */
    private void upsertScore(Long studentId, BigDecimal score, CourseClassItemVo courseClass, Date now) {
        ScoreEntity exist = scoreMapper.selectOne(new LambdaQueryWrapper<ScoreEntity>()
                .eq(ScoreEntity::getStudentId, studentId)
                .eq(ScoreEntity::getCourseClassId, courseClass.getId()));
        if (exist != null) {
            exist.setScore(score);
            exist.setStatus(0L);
            exist.setGpaPoint(null);
            exist.setGradeLevel(null);
            exist.setUpdateTime(now);
            scoreMapper.updateById(exist);
        } else {
            ScoreEntity entity = new ScoreEntity();
            entity.setStudentId(studentId);
            entity.setCourseClassId(courseClass.getId());
            entity.setCourseId(courseClass.getCourseId());
            entity.setSemesterId(courseClass.getSemesterId());
            entity.setScore(score);
            entity.setStatus(0L);
            entity.setCreateTime(now);
            entity.setUpdateTime(now);
            scoreMapper.insert(entity);
        }
    }

    /**
     * 分数段下标：>=90优秀 >=80良好 >=70中等 >=60及格 否则不及格
     */
    private int bucketIndex(double score) {
        if (score >= 90) {
            return 0;
        }
        if (score >= 80) {
            return 1;
        }
        if (score >= 70) {
            return 2;
        }
        if (score >= 60) {
            return 3;
        }
        return 4;
    }

    /**
     * 等级：>=90优秀 >=80良好 >=70中等 >=60及格 否则不及格
     */
    private String calcGradeLevel(BigDecimal score) {
        double v = score.doubleValue();
        if (v >= 90) {
            return "优秀";
        }
        if (v >= 80) {
            return "良好";
        }
        if (v >= 70) {
            return "中等";
        }
        if (v >= 60) {
            return "及格";
        }
        return "不及格";
    }

    /**
     * 绩点（4.0制）
     */
    private BigDecimal calcGpaPoint(BigDecimal score) {
        double v = score.doubleValue();
        if (v >= 90) {
            return new BigDecimal("4.0");
        }
        if (v >= 85) {
            return new BigDecimal("3.7");
        }
        if (v >= 82) {
            return new BigDecimal("3.3");
        }
        if (v >= 78) {
            return new BigDecimal("3.0");
        }
        if (v >= 75) {
            return new BigDecimal("2.7");
        }
        if (v >= 72) {
            return new BigDecimal("2.3");
        }
        if (v >= 68) {
            return new BigDecimal("2.0");
        }
        if (v >= 64) {
            return new BigDecimal("1.5");
        }
        if (v >= 60) {
            return new BigDecimal("1.0");
        }
        return new BigDecimal("0.0");
    }

    private BigDecimal round2(BigDecimal value) {
        return value.setScale(2, RoundingMode.HALF_UP);
    }
}
