package com.dxxkxt.ops.service.impl;

import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateUtil;
import com.dxxkxt.common.core.domain.R;
import com.dxxkxt.ops.bo.statistics.DashboardBo;
import com.dxxkxt.ops.mapper.StatisticsMapper;
import com.dxxkxt.ops.service.StatisticsService;
import com.dxxkxt.ops.vo.statistics.ClassSelectionVo;
import com.dxxkxt.ops.vo.statistics.DailyCountVo;
import com.dxxkxt.ops.vo.statistics.DashboardVo;
import com.dxxkxt.ops.vo.statistics.RoundStatusVo;
import com.dxxkxt.ops.vo.statistics.ScoreSegmentVo;
import com.dxxkxt.ops.vo.statistics.UserStatsVo;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 统计大屏服务实现（多条查询组装，ECharts 友好数组结构）
 */
@Service
public class StatisticsServiceImpl implements StatisticsService {

    /**
     * 成绩分数段标签（顺序即展示顺序）
     */
    private static final String[] SCORE_SEGMENTS = {"<60", "60-69", "70-79", "80-89", "90-100"};

    @Resource
    private StatisticsMapper statisticsMapper;

    @Override
    public R<DashboardVo> dashboard(DashboardBo bo) {
        Long semesterId = resolveSemesterId(bo);

        DashboardVo vo = new DashboardVo();
        vo.setSemesterId(semesterId);
        vo.setSemesterName(statisticsMapper.selectSemesterName(semesterId));

        // a) 总量统计
        vo.setUserStats(buildUserStats(semesterId));
        // b) 各教学班已选人数Top10（补算选课率）
        vo.setSelectionByCourseClass(buildClassSelectionTop(semesterId));
        // c) 近14天每日新增选课记录数（无数据补0）
        vo.setSelectionTrend(buildSelectionTrend());
        // d) 各院系学生数
        vo.setDeptStudentCount(statisticsMapper.selectDeptStudentCount());
        // e) 成绩分数段人数分布（无数据的段补0）
        vo.setScoreDistribution(buildScoreDistribution());
        // f) 课程类型分布
        vo.setCourseTypeStat(statisticsMapper.selectCourseTypeStat());
        // g) 当前进行中/最近轮次（补算本轮选课记录数）
        vo.setRoundStatus(buildRoundStatus());
        // h) 教师课程数Top5
        vo.setTeacherLoad(statisticsMapper.selectTeacherLoadTop(semesterId));
        // i) 教师评教均分Top5
        vo.setEvaluationAvg(statisticsMapper.selectTeacherRatingTop());
        return R.ok(vo);
    }

    /**
     * 解析学期ID：bo.semesterId 优先，为空取当前学期
     */
    private Long resolveSemesterId(DashboardBo bo) {
        Long semesterId = bo == null ? null : bo.getSemesterId();
        Long resolved = statisticsMapper.selectSemesterId(semesterId, 1L);
        if (resolved == null) {
            R.serviceException("学期不存在，请检查学期数据");
        }
        return resolved;
    }

    /**
     * 总量统计
     */
    private UserStatsVo buildUserStats(Long semesterId) {
        UserStatsVo stats = new UserStatsVo();
        stats.setStudentCount(statisticsMapper.countUser(1L));
        stats.setTeacherCount(statisticsMapper.countUser(2L));
        stats.setCourseCount(statisticsMapper.countCourse());
        stats.setCourseClassCount(statisticsMapper.countCourseClass());
        stats.setSelectionCount(statisticsMapper.countSelectionBySemester(semesterId));
        stats.setNoticeCount(statisticsMapper.countNotice());
        return stats;
    }

    /**
     * 各教学班已选人数Top10，并计算选课率
     */
    private List<ClassSelectionVo> buildClassSelectionTop(Long semesterId) {
        List<ClassSelectionVo> list = statisticsMapper.selectClassSelectionTop(semesterId);
        for (ClassSelectionVo item : list) {
            long selected = item.getSelected() == null ? 0L : item.getSelected();
            int capacity = item.getCapacity() == null ? 0 : item.getCapacity();
            if (capacity > 0) {
                item.setRate(BigDecimal.valueOf(selected * 100.0 / capacity).setScale(2, RoundingMode.HALF_UP));
            } else {
                item.setRate(BigDecimal.ZERO);
            }
        }
        return list;
    }

    /**
     * 近14天每日新增选课记录数，无数据的天补0
     */
    private List<DailyCountVo> buildSelectionTrend() {
        Date start = DateUtil.beginOfDay(DateUtil.offsetDay(new Date(), -13));
        Map<String, Long> countByDate = statisticsMapper.selectDailySelection(start).stream()
                .collect(Collectors.toMap(DailyCountVo::getDate, DailyCountVo::getCount, (a, b) -> a));
        List<DailyCountVo> trend = new ArrayList<>(14);
        for (int i = 0; i < 14; i++) {
            String day = DateUtil.format(DateUtil.offsetDay(start, i), DatePattern.NORM_DATE_PATTERN);
            trend.add(new DailyCountVo(day, countByDate.getOrDefault(day, 0L)));
        }
        return trend;
    }

    /**
     * 成绩分数段人数分布，无数据的段补0
     */
    private List<ScoreSegmentVo> buildScoreDistribution() {
        Map<String, Long> countBySegment = statisticsMapper.selectScoreDistribution().stream()
                .collect(Collectors.toMap(ScoreSegmentVo::getSegment, ScoreSegmentVo::getCount, (a, b) -> a));
        List<ScoreSegmentVo> list = new ArrayList<>(SCORE_SEGMENTS.length);
        for (String segment : SCORE_SEGMENTS) {
            list.add(new ScoreSegmentVo(segment, countBySegment.getOrDefault(segment, 0L)));
        }
        return list;
    }

    /**
     * 当前进行中/最近轮次，并补算本轮有效选课记录数
     */
    private RoundStatusVo buildRoundStatus() {
        RoundStatusVo round = statisticsMapper.selectCurrentRound();
        if (round != null) {
            round.setSelectedCount(statisticsMapper.countSelectionByRound(round.getId()));
        }
        return round;
    }
}
