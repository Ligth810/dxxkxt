package com.dxxkxt.selection.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dxxkxt.common.core.domain.R;
import com.dxxkxt.common.core.utils.BeanCopyUtils;
import com.dxxkxt.common.mybatisPlus.page.PageParam;
import com.dxxkxt.selection.bo.round.RoundBo;
import com.dxxkxt.selection.bo.round.RoundPageBo;
import com.dxxkxt.selection.entity.SelectionRecordEntity;
import com.dxxkxt.selection.entity.SelectionRoundEntity;
import com.dxxkxt.selection.entity.SelectionWishlistEntity;
import com.dxxkxt.selection.mapper.SelectionQueryMapper;
import com.dxxkxt.selection.mapper.SelectionRecordMapper;
import com.dxxkxt.selection.mapper.SelectionRoundMapper;
import com.dxxkxt.selection.mapper.SelectionWishlistMapper;
import com.dxxkxt.selection.service.SelectionRoundService;
import com.dxxkxt.selection.vo.round.SelectionRoundVo;
import com.dxxkxt.selection.vo.selection.ClassDetailVo;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 选课轮次服务实现（含预选志愿抽签）
 */
@Service
public class SelectionRoundServiceImpl implements SelectionRoundService {

    @Resource
    private SelectionRoundMapper roundMapper;
    @Resource
    private SelectionWishlistMapper wishlistMapper;
    @Resource
    private SelectionRecordMapper recordMapper;
    @Resource
    private SelectionQueryMapper queryMapper;
    @Resource
    private SelectionRecordSupport recordSupport;

    @Override
    public Page<SelectionRoundVo> pageRound(RoundPageBo bo) {
        PageParam pageParam = BeanCopyUtils.copy(bo, PageParam.class);
        return roundMapper.selectRoundPage(pageParam.build(), bo);
    }

    @Override
    public R<String> addRound(RoundBo bo) {
        String checkMsg = validateRound(bo);
        if (checkMsg != null) {
            return R.fail(checkMsg);
        }
        SelectionRoundEntity entity = BeanCopyUtils.copy(bo, SelectionRoundEntity.class);
        entity.setId(null);
        entity.setLotteryDone(0L);
        entity.setDeleted(0L);
        entity.setCreateTime(new Date());
        roundMapper.insert(entity);
        return R.ok("新增选课轮次成功");
    }

    @Override
    public R<String> updateRound(RoundBo bo) {
        if (bo.getId() == null) {
            return R.fail("轮次ID不能为空");
        }
        SelectionRoundEntity exist = roundMapper.selectById(bo.getId());
        if (exist == null || (exist.getDeleted() != null && exist.getDeleted() != 0)) {
            return R.fail("选课轮次不存在");
        }
        String checkMsg = validateRound(bo);
        if (checkMsg != null) {
            return R.fail(checkMsg);
        }
        SelectionRoundEntity entity = BeanCopyUtils.copy(bo, SelectionRoundEntity.class);
        entity.setUpdateTime(new Date());
        roundMapper.updateById(entity);
        return R.ok("修改选课轮次成功");
    }

    @Override
    public R<String> deleteRound(Long id) {
        SelectionRoundEntity exist = roundMapper.selectById(id);
        if (exist == null || (exist.getDeleted() != null && exist.getDeleted() != 0)) {
            return R.fail("选课轮次不存在");
        }
        // 有选课记录的轮次禁止删除
        Long recordCount = recordMapper.selectCount(new LambdaQueryWrapper<SelectionRecordEntity>()
                .eq(SelectionRecordEntity::getRoundId, id));
        if (recordCount != null && recordCount > 0) {
            return R.fail("该轮次已产生选课记录，禁止删除");
        }
        LambdaUpdateWrapper<SelectionRoundEntity> uw = new LambdaUpdateWrapper<>();
        uw.eq(SelectionRoundEntity::getId, id)
          .set(SelectionRoundEntity::getDeleted, 1L)
          .set(SelectionRoundEntity::getUpdateTime, new Date());
        roundMapper.update(null, uw);
        return R.ok("删除成功");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public R<String> lottery(Long id) {
        SelectionRoundEntity round = roundMapper.selectById(id);
        if (round == null || (round.getDeleted() != null && round.getDeleted() != 0)) {
            return R.fail("选课轮次不存在");
        }
        if (round.getRoundType() == null || round.getRoundType() != 1) {
            return R.fail("仅预选轮次（round_type=1）支持志愿抽签");
        }
        if (round.getStatus() == null || round.getStatus() != 2) {
            return R.fail("轮次尚未结束，不能抽签");
        }
        if (round.getLotteryDone() != null && round.getLotteryDone() == 1) {
            return R.fail("该轮次已完成抽签，请勿重复执行");
        }
        // 该轮次全部志愿
        List<SelectionWishlistEntity> wishes = wishlistMapper.selectList(new LambdaQueryWrapper<SelectionWishlistEntity>()
                .eq(SelectionWishlistEntity::getRoundId, id));
        if (wishes.isEmpty()) {
            round.setLotteryDone(1L);
            round.setUpdateTime(new Date());
            roundMapper.updateById(round);
            return R.ok("本轮次无志愿数据，抽签完成");
        }
        // 学生在本轮次前已有的 status=1 选课记录，防止唯一键冲突
        Set<Long> studentIds = wishes.stream().map(SelectionWishlistEntity::getStudentId).collect(Collectors.toSet());
        Set<String> enrolledKeys = recordMapper.selectList(new LambdaQueryWrapper<SelectionRecordEntity>()
                        .in(SelectionRecordEntity::getStudentId, studentIds)
                        .eq(SelectionRecordEntity::getStatus, 1L))
                .stream()
                .map(r -> r.getStudentId() + ":" + r.getCourseClassId())
                .collect(Collectors.toSet());
        // 按教学班聚合志愿
        Map<Long, List<SelectionWishlistEntity>> groups = wishes.stream()
                .collect(Collectors.groupingBy(SelectionWishlistEntity::getCourseClassId, LinkedHashMap::new, Collectors.toList()));
        Map<Long, BigDecimal> wonCreditMap = new HashMap<>();
        Map<Long, Integer> wonCountMap = new HashMap<>();
        Map<Long, StringBuilder> msgMap = new LinkedHashMap<>();
        Date now = new Date();
        for (Map.Entry<Long, List<SelectionWishlistEntity>> entry : groups.entrySet()) {
            Long ccId = entry.getKey();
            ClassDetailVo cc = queryMapper.selectClassDetail(ccId);
            List<SelectionWishlistEntity> ccWishes = entry.getValue();
            // 先随机打乱，再按志愿序号稳定排序 → 同序号内随机
            Collections.shuffle(ccWishes);
            ccWishes.sort(Comparator.comparingInt(SelectionWishlistEntity::getWishOrder));
            if (cc == null) {
                ccWishes.forEach(w -> appendMsg(msgMap, w, "教学班已不存在，志愿作废"));
                continue;
            }
            for (SelectionWishlistEntity wish : ccWishes) {
                String courseLine = "第" + wish.getWishOrder() + "志愿《" + cc.getCourseName() + "(" + cc.getClassCode() + ")》：";
                String key = wish.getStudentId() + ":" + ccId;
                if (enrolledKeys.contains(key)) {
                    appendMsg(msgMap, wish, courseLine + "已选修该教学班，志愿作废");
                    continue;
                }
                // 学分与门数上限判断
                BigDecimal credit = cc.getCredit() == null ? BigDecimal.ZERO : cc.getCredit();
                BigDecimal newCreditSum = wonCreditMap.getOrDefault(wish.getStudentId(), BigDecimal.ZERO).add(credit);
                boolean creditOk = round.getMaxCredit() == null || newCreditSum.compareTo(round.getMaxCredit()) <= 0;
                boolean countOk = round.getMaxCourseCount() == null
                        || wonCountMap.getOrDefault(wish.getStudentId(), 0) < round.getMaxCourseCount();
                if (!creditOk || !countOk) {
                    appendMsg(msgMap, wish, courseLine + "超出本轮学分/门数上限，未中签（志愿作废）");
                    continue;
                }
                // 原子容量扣减：影响行数为0表示该教学班已满，跳过
                int rows = queryMapper.incrSelectedCount(ccId);
                if (rows > 0) {
                    recordSupport.upsertRecord(wish.getStudentId(), ccId, cc.getCourseId(), cc.getSemesterId(), round.getId(), 1L);
                    wonCreditMap.put(wish.getStudentId(), newCreditSum);
                    wonCountMap.merge(wish.getStudentId(), 1, Integer::sum);
                    appendMsg(msgMap, wish, courseLine + "恭喜中签");
                } else {
                    appendMsg(msgMap, wish, courseLine + "教学班余量不足，未中签（志愿作废）");
                }
            }
        }
        // 抽签完成标记
        round.setLotteryDone(1L);
        round.setUpdateTime(now);
        roundMapper.updateById(round);
        // 给每个学生发站内消息
        for (Map.Entry<Long, StringBuilder> msgEntry : msgMap.entrySet()) {
            String content = msgEntry.getValue().toString();
            if (content.length() > 950) {
                content = content.substring(0, 950) + "...";
            }
            queryMapper.insertMessage(IdWorker.getId(), msgEntry.getKey(), "预选抽签结果通知", content, now);
        }
        return R.ok("抽签完成");
    }

    @Override
    public R<SelectionRoundVo> currentRound(Long semesterId) {
        // 不传学期时默认取当前学期
        if (semesterId == null) {
            semesterId = queryMapper.selectCurrentSemesterId();
        }
        SelectionRoundEntity round = roundMapper.selectOne(new LambdaQueryWrapper<SelectionRoundEntity>()
                .eq(SelectionRoundEntity::getSemesterId, semesterId)
                .eq(SelectionRoundEntity::getStatus, 1L)
                .eq(SelectionRoundEntity::getDeleted, 0L)
                .orderByDesc(SelectionRoundEntity::getId)
                .last("limit 1"));
        if (round == null) {
            return R.ok("当前不在选课期", null);
        }
        SelectionRoundVo vo = BeanCopyUtils.copy(round, SelectionRoundVo.class);
        vo.setSemesterName(queryMapper.selectSemesterName(semesterId));
        return R.ok(vo);
    }

    /**
     * 轮次参数校验，返回 null 表示通过
     */
    private String validateRound(RoundBo bo) {
        if (bo.getSemesterId() == null) {
            return "学期ID不能为空";
        }
        if (bo.getName() == null || bo.getName().isBlank()) {
            return "轮次名称不能为空";
        }
        if (bo.getRoundType() == null || bo.getRoundType() < 1 || bo.getRoundType() > 3) {
            return "轮次类型不合法（1预选 2补选 3退改选）";
        }
        if (bo.getStatus() != null && (bo.getStatus() < 0 || bo.getStatus() > 2)) {
            return "轮次状态不合法（0未开始 1进行中 2已结束）";
        }
        if (bo.getStartTime() == null || bo.getEndTime() == null) {
            return "开始时间和结束时间不能为空";
        }
        if (!bo.getStartTime().before(bo.getEndTime())) {
            return "开始时间必须早于结束时间";
        }
        return null;
    }

    private void appendMsg(Map<Long, StringBuilder> msgMap, SelectionWishlistEntity wish, String line) {
        msgMap.computeIfAbsent(wish.getStudentId(), k -> new StringBuilder()).append(line).append("\n");
    }
}
