package com.dxxkxt.selection.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dxxkxt.common.core.domain.R;
import com.dxxkxt.common.core.enums.KeysEnum;
import com.dxxkxt.common.core.utils.BeanCopyUtils;
import com.dxxkxt.common.mybatisPlus.page.PageParam;
import com.dxxkxt.common.redis.utils.RedisUtils;
import com.dxxkxt.common.satoken.utils.LoginHelper;
import com.dxxkxt.selection.bo.selection.AvailableBo;
import com.dxxkxt.selection.bo.selection.ClassIdBo;
import com.dxxkxt.selection.bo.selection.WishBo;
import com.dxxkxt.selection.entity.SelectionRecordEntity;
import com.dxxkxt.selection.entity.SelectionRoundEntity;
import com.dxxkxt.selection.entity.SelectionWishlistEntity;
import com.dxxkxt.selection.entity.WaitlistEntity;
import com.dxxkxt.selection.mapper.SelectionQueryMapper;
import com.dxxkxt.selection.mapper.SelectionRecordMapper;
import com.dxxkxt.selection.mapper.SelectionRoundMapper;
import com.dxxkxt.selection.mapper.SelectionWishlistMapper;
import com.dxxkxt.selection.mapper.WaitlistMapper;
import com.dxxkxt.selection.service.StudentSelectionService;
import com.dxxkxt.selection.util.SelectionUtil;
import com.dxxkxt.selection.vo.selection.*;
import org.redisson.api.RLock;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import jakarta.annotation.Resource;

import java.math.BigDecimal;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 学生选课服务实现（志愿/补选/退课递补/候补）
 */
@Service
public class StudentSelectionServiceImpl implements StudentSelectionService {

    @Resource
    private SelectionRoundMapper roundMapper;
    @Resource
    private SelectionWishlistMapper wishlistMapper;
    @Resource
    private SelectionRecordMapper recordMapper;
    @Resource
    private WaitlistMapper waitlistMapper;
    @Resource
    private SelectionQueryMapper queryMapper;
    @Resource
    private SelectionRecordSupport recordSupport;

    @Override
    public Page<AvailableClassVo> availablePage(AvailableBo bo) {
        Long studentId = LoginHelper.getLoginUser().getId();
        PageParam pageParam = BeanCopyUtils.copy(bo, PageParam.class);
        // 确定查询学期：优先取参数，否则取当前进行中轮次的学期
        SelectionRoundEntity activeRound = currentActiveRound();
        Long semesterId = bo.getSemesterId() != null ? bo.getSemesterId()
                : (activeRound == null ? null : activeRound.getSemesterId());
        Page<AvailableClassVo> page;
        if (semesterId == null) {
            page = pageParam.build();
        } else {
            page = queryMapper.selectAvailablePage(pageParam.build(), semesterId, bo);
        }
        List<AvailableClassVo> records = page.getRecords();
        if (records.isEmpty()) {
            return page;
        }
        decorateAvailable(studentId, records, activeRound);
        return page;
    }

    /**
     * 批量补充可选列表的上课时间/冲突标记/先修课/选课状态
     */
    private void decorateAvailable(Long studentId, List<AvailableClassVo> records, SelectionRoundEntity activeRound) {
        List<Long> ccIds = records.stream().map(AvailableClassVo::getCourseClassId).collect(Collectors.toList());
        List<Long> courseIds = records.stream().map(AvailableClassVo::getCourseId).distinct().collect(Collectors.toList());
        Long semesterId = records.get(0).getSemesterId();
        // 上课时间
        Map<Long, List<ScheduleVo>> scheduleMap = queryMapper.selectScheduleList(ccIds).stream()
                .collect(Collectors.groupingBy(ScheduleVo::getCourseClassId));
        // 本人已选课程时间片
        List<SlotVo> enrolledSlots = queryMapper.selectStudentSlots(studentId, semesterId);
        // 先修课通过集合
        Set<Long> passedCourseIds = new HashSet<>(queryMapper.selectPassedCourseIds(studentId));
        Map<Long, List<Long>> prereqMap = courseIds.isEmpty() ? Map.of()
                : queryMapper.selectPrereqPairs(courseIds).stream()
                .collect(Collectors.groupingBy(PrereqPairVo::getCourseId,
                        Collectors.mapping(PrereqPairVo::getPreCourseId, Collectors.toList())));
        // 选课状态集合
        Set<Long> recordCcIds = recordMapper.selectList(new LambdaQueryWrapper<SelectionRecordEntity>()
                        .eq(SelectionRecordEntity::getStudentId, studentId)
                        .in(SelectionRecordEntity::getCourseClassId, ccIds)
                        .eq(SelectionRecordEntity::getStatus, 1L))
                .stream().map(SelectionRecordEntity::getCourseClassId).collect(Collectors.toSet());
        Set<Long> waitCcIds = waitlistMapper.selectList(new LambdaQueryWrapper<WaitlistEntity>()
                        .eq(WaitlistEntity::getStudentId, studentId)
                        .in(WaitlistEntity::getCourseClassId, ccIds)
                        .eq(WaitlistEntity::getStatus, 0L))
                .stream().map(WaitlistEntity::getCourseClassId).collect(Collectors.toSet());
        Set<Long> wishCcIds = Set.of();
        if (activeRound != null) {
            wishCcIds = wishlistMapper.selectList(new LambdaQueryWrapper<SelectionWishlistEntity>()
                            .eq(SelectionWishlistEntity::getStudentId, studentId)
                            .eq(SelectionWishlistEntity::getRoundId, activeRound.getId())
                            .in(SelectionWishlistEntity::getCourseClassId, ccIds))
                    .stream().map(SelectionWishlistEntity::getCourseClassId).collect(Collectors.toSet());
        }
        for (AvailableClassVo vo : records) {
            List<ScheduleVo> schedules = scheduleMap.getOrDefault(vo.getCourseClassId(), List.of());
            vo.setSchedules(schedules);
            vo.setCourseTypeName(SelectionUtil.courseTypeName(vo.getCourseType()));
            // 时间冲突：与本人已选课程按 星期+节次+周次 判定（已选课程自身不参与判定）
            boolean conflict = false;
            if (!recordCcIds.contains(vo.getCourseClassId())) {
                outer:
                for (ScheduleVo s : schedules) {
                    for (SlotVo slot : enrolledSlots) {
                        if (SelectionUtil.slotOverlap(s.getDayOfWeek(), s.getStartSection(), s.getEndSection(),
                                vo.getWeekStart(), vo.getWeekEnd(),
                                slot.getDayOfWeek(), slot.getStartSection(), slot.getEndSection(),
                                slot.getWeekStart(), slot.getWeekEnd())) {
                            conflict = true;
                            break outer;
                        }
                    }
                }
            }
            vo.setConflictFlag(conflict);
            // 先修课：无先修课视为满足，否则全部通过才满足
            List<Long> pres = prereqMap.get(vo.getCourseId());
            vo.setPrereqMet(pres == null || pres.isEmpty() || passedCourseIds.containsAll(pres));
            // 状态：1已选 > 2候补中 > 3已填志愿 > 0未选
            int state = 0;
            if (recordCcIds.contains(vo.getCourseClassId())) {
                state = 1;
            } else if (waitCcIds.contains(vo.getCourseClassId())) {
                state = 2;
            } else if (wishCcIds.contains(vo.getCourseClassId())) {
                state = 3;
            }
            vo.setState(state);
        }
    }

    @Override
    public R<String> submitWish(WishBo bo) {
        Long studentId = LoginHelper.getLoginUser().getId();
        SelectionRoundEntity round = currentActiveRound();
        if (round == null || round.getRoundType() == null || round.getRoundType() != 1) {
            return R.fail("当前不在预选轮次，不能提交志愿");
        }
        ClassDetailVo cc = queryMapper.selectClassDetail(bo.getCourseClassId());
        if (cc == null) {
            return R.fail("教学班不存在");
        }
        if (cc.getStatus() == null || cc.getStatus() != 1) {
            return R.fail("该教学班未开课，不能提交志愿");
        }
        if (!cc.getSemesterId().equals(round.getSemesterId())) {
            return R.fail("该教学班不属于当前轮次学期");
        }
        // 重复提交校验（同轮同班）
        Long dup = wishlistMapper.selectCount(new LambdaQueryWrapper<SelectionWishlistEntity>()
                .eq(SelectionWishlistEntity::getStudentId, studentId)
                .eq(SelectionWishlistEntity::getCourseClassId, bo.getCourseClassId())
                .eq(SelectionWishlistEntity::getRoundId, round.getId()));
        if (dup != null && dup > 0) {
            return R.fail("请勿重复提交同一教学班的志愿");
        }
        List<SelectionWishlistEntity> myWishes = wishlistMapper.selectList(new LambdaQueryWrapper<SelectionWishlistEntity>()
                .eq(SelectionWishlistEntity::getStudentId, studentId)
                .eq(SelectionWishlistEntity::getRoundId, round.getId()));
        if (myWishes.size() >= 3) {
            return R.fail("每轮每人最多提交3个志愿");
        }
        boolean orderUsed = myWishes.stream().anyMatch(w -> w.getWishOrder() != null
                && w.getWishOrder().equals(bo.getWishOrder()));
        if (orderUsed) {
            return R.fail("志愿序号" + bo.getWishOrder() + "已被使用，请更换序号");
        }
        // 时间冲突：与已填志愿之间 + 与已选课程之间（星期+节次+周次）
        List<SlotVo> wishSlots = queryMapper.selectWishSlots(studentId, round.getId(), bo.getCourseClassId());
        List<SlotVo> enrolledSlots = queryMapper.selectStudentSlots(studentId, round.getSemesterId());
        List<ScheduleVo> ccSchedules = queryMapper.selectScheduleList(List.of(bo.getCourseClassId()));
        for (ScheduleVo s : ccSchedules) {
            for (SlotVo slot : wishSlots) {
                if (SelectionUtil.slotOverlap(s.getDayOfWeek(), s.getStartSection(), s.getEndSection(),
                        cc.getWeekStart(), cc.getWeekEnd(),
                        slot.getDayOfWeek(), slot.getStartSection(), slot.getEndSection(),
                        slot.getWeekStart(), slot.getWeekEnd())) {
                    return R.fail("与已填志愿课程时间冲突，请调整志愿");
                }
            }
            for (SlotVo slot : enrolledSlots) {
                if (SelectionUtil.slotOverlap(s.getDayOfWeek(), s.getStartSection(), s.getEndSection(),
                        cc.getWeekStart(), cc.getWeekEnd(),
                        slot.getDayOfWeek(), slot.getStartSection(), slot.getEndSection(),
                        slot.getWeekStart(), slot.getWeekEnd())) {
                    return R.fail("与已选课程时间冲突，请调整志愿");
                }
            }
        }
        // 学分/门数上限：该轮已填志愿 + 已选中签 + 本课
        BigDecimal credit = cc.getCredit() == null ? BigDecimal.ZERO : cc.getCredit();
        if (round.getMaxCredit() != null) {
            BigDecimal wishSum = queryMapper.sumWishCredit(studentId, round.getId());
            BigDecimal recordSum = queryMapper.sumRoundRecordCredit(studentId, round.getId());
            if (wishSum.add(recordSum).add(credit).compareTo(round.getMaxCredit()) > 0) {
                return R.fail("已超出本轮学分上限（" + round.getMaxCredit() + "学分），不能提交该志愿");
            }
        }
        if (round.getMaxCourseCount() != null) {
            Long recordCount = recordMapper.selectCount(new LambdaQueryWrapper<SelectionRecordEntity>()
                    .eq(SelectionRecordEntity::getStudentId, studentId)
                    .eq(SelectionRecordEntity::getRoundId, round.getId())
                    .eq(SelectionRecordEntity::getStatus, 1L));
            int usedCount = myWishes.size() + (recordCount == null ? 0 : recordCount.intValue());
            if (usedCount + 1 > round.getMaxCourseCount()) {
                return R.fail("已超出本轮课程门数上限（" + round.getMaxCourseCount() + "门），不能提交该志愿");
            }
        }
        // 插入志愿
        SelectionWishlistEntity wish = new SelectionWishlistEntity();
        wish.setStudentId(studentId);
        wish.setCourseClassId(bo.getCourseClassId());
        wish.setSemesterId(round.getSemesterId());
        wish.setRoundId(round.getId());
        wish.setWishOrder(bo.getWishOrder());
        wish.setCreateTime(new Date());
        wishlistMapper.insert(wish);
        return R.ok("志愿提交成功");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public R<String> enroll(ClassIdBo bo) {
        // 细粒度分布式锁：仅串行化同一教学班的选课请求，避免大范围锁竞争
        RLock lock = RedisUtils.getClient().getLock(KeysEnum.ENROLL_LOCK.getKey() + bo.getCourseClassId());
        boolean acquired = false;
        try {
            // 只指定等待时间、不指定 leaseTime，启用 Redisson 看门狗机制：
            // 持锁期间每 10 秒（lockWatchdogTimeout/3）自动续期，业务执行多久锁就保多久；
            // 进程崩溃后看门狗停止，锁按默认 30 秒过期自动释放，不会死锁
            acquired = lock.tryLock(3, TimeUnit.SECONDS);
            if (!acquired) {
                return R.fail("当前选课人数较多，请稍后重试");
            }
            return doEnroll(bo);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return R.fail("选课请求被中断，请重试");
        } finally {
            if (acquired && lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }

    /**
     * 选课核心逻辑（调用方已持有教学班级分布式锁）
     */
    private R<String> doEnroll(ClassIdBo bo) {
        Long studentId = LoginHelper.getLoginUser().getId();
        ClassDetailVo cc = queryMapper.selectClassDetail(bo.getCourseClassId());
        if (cc == null) {
            return R.fail("教学班不存在");
        }
        // 仅补选/退改选轮次进行中可选课
        SelectionRoundEntity round = roundMapper.selectOne(new LambdaQueryWrapper<SelectionRoundEntity>()
                .eq(SelectionRoundEntity::getSemesterId, cc.getSemesterId())
                .eq(SelectionRoundEntity::getStatus, 1L)
                .eq(SelectionRoundEntity::getDeleted, 0L)
                .in(SelectionRoundEntity::getRoundType, List.of(2L, 3L))
                .orderByDesc(SelectionRoundEntity::getId)
                .last("limit 1"));
        if (round == null) {
            return R.fail("当前不在补选/退改选轮次，无法选课");
        }
        if (cc.getStatus() == null || cc.getStatus() != 1) {
            return R.fail("该教学班未开课，不能选课");
        }
        // 重复校验：同学期该班无 status=1 记录且不在候补
        Long dupRecord = recordMapper.selectCount(new LambdaQueryWrapper<SelectionRecordEntity>()
                .eq(SelectionRecordEntity::getStudentId, studentId)
                .eq(SelectionRecordEntity::getCourseClassId, bo.getCourseClassId())
                .eq(SelectionRecordEntity::getStatus, 1L));
        if (dupRecord != null && dupRecord > 0) {
            return R.fail("您已选择该教学班，请勿重复选课");
        }
        Long dupWait = waitlistMapper.selectCount(new LambdaQueryWrapper<WaitlistEntity>()
                .eq(WaitlistEntity::getStudentId, studentId)
                .eq(WaitlistEntity::getCourseClassId, bo.getCourseClassId())
                .eq(WaitlistEntity::getStatus, 0L));
        if (dupWait != null && dupWait > 0) {
            return R.fail("您已在候补队列中，请耐心等待");
        }
        // 时间冲突（与本人全部已选记录）
        List<SlotVo> enrolledSlots = queryMapper.selectStudentSlots(studentId, cc.getSemesterId());
        List<ScheduleVo> ccSchedules = queryMapper.selectScheduleList(List.of(bo.getCourseClassId()));
        for (ScheduleVo s : ccSchedules) {
            for (SlotVo slot : enrolledSlots) {
                if (SelectionUtil.slotOverlap(s.getDayOfWeek(), s.getStartSection(), s.getEndSection(),
                        cc.getWeekStart(), cc.getWeekEnd(),
                        slot.getDayOfWeek(), slot.getStartSection(), slot.getEndSection(),
                        slot.getWeekStart(), slot.getWeekEnd())) {
                    return R.fail("与已选课程时间冲突，无法选课");
                }
            }
        }
        // 先修课
        List<Long> pres = queryMapper.selectPrereqPairs(List.of(cc.getCourseId())).stream()
                .map(PrereqPairVo::getPreCourseId).collect(Collectors.toList());
        if (!pres.isEmpty()) {
            Set<Long> passed = new HashSet<>(queryMapper.selectPassedCourseIds(studentId));
            if (!passed.containsAll(pres)) {
                return R.fail("先修课未通过，无法选课");
            }
        }
        // 学分上限
        if (round.getMaxCredit() != null) {
            BigDecimal used = queryMapper.sumSemesterRecordCredit(studentId, cc.getSemesterId());
            BigDecimal credit = cc.getCredit() == null ? BigDecimal.ZERO : cc.getCredit();
            if (used.add(credit).compareTo(round.getMaxCredit()) > 0) {
                return R.fail("已超出本轮学分上限（" + round.getMaxCredit() + "学分），无法选课");
            }
        }
        // 门数上限
        if (round.getMaxCourseCount() != null) {
            Long usedCount = recordMapper.selectCount(new LambdaQueryWrapper<SelectionRecordEntity>()
                    .eq(SelectionRecordEntity::getStudentId, studentId)
                    .eq(SelectionRecordEntity::getSemesterId, cc.getSemesterId())
                    .eq(SelectionRecordEntity::getStatus, 1L));
            if (usedCount != null && usedCount + 1 > round.getMaxCourseCount()) {
                return R.fail("已超出本轮课程门数上限（" + round.getMaxCourseCount() + "门），无法选课");
            }
        }
        // 原子容量扣减：影响行数>0 选课成功，=0 已满进入候补
        int rows = queryMapper.incrSelectedCount(bo.getCourseClassId());
        if (rows > 0) {
            recordSupport.upsertRecord(studentId, bo.getCourseClassId(), cc.getCourseId(), cc.getSemesterId(), round.getId(), 2L);
            return R.ok("选课成功");
        }
        // 满员：写入候补（DB waitlist 表，priority=入队时间戳）
        long priority = System.currentTimeMillis();
        WaitlistEntity wait = new WaitlistEntity();
        wait.setStudentId(studentId);
        wait.setCourseClassId(bo.getCourseClassId());
        wait.setSemesterId(cc.getSemesterId());
        wait.setPriority(priority);
        wait.setStatus(0L);
        wait.setCreateTime(new Date());
        waitlistMapper.insert(wait);
        Long queueSize = waitlistMapper.selectCount(new LambdaQueryWrapper<WaitlistEntity>()
                .eq(WaitlistEntity::getCourseClassId, bo.getCourseClassId())
                .eq(WaitlistEntity::getStatus, 0L));
        return R.ok("课程已满，已加入候补队列第" + (queueSize == null ? 1 : queueSize) + "位");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public R<String> withdraw(ClassIdBo bo) {
        Long studentId = LoginHelper.getLoginUser().getId();
        ClassDetailVo cc = queryMapper.selectClassDetail(bo.getCourseClassId());
        if (cc == null) {
            return R.fail("教学班不存在");
        }
        SelectionRecordEntity record = recordMapper.selectOne(new LambdaQueryWrapper<SelectionRecordEntity>()
                .eq(SelectionRecordEntity::getStudentId, studentId)
                .eq(SelectionRecordEntity::getCourseClassId, bo.getCourseClassId())
                .eq(SelectionRecordEntity::getStatus, 1L));
        if (record == null) {
            return R.fail("您未选择该教学班，无法退课");
        }
        // 本人记录置为已退
        record.setStatus(2L);
        record.setUpdateTime(new Date());
        recordMapper.updateById(record);
        // 原子容量扣减
        queryMapper.decrSelectedCount(bo.getCourseClassId());
        // 候补递补
        promoteWaitlist(cc, record.getRoundId());
        // 给退课学生发确认消息
        queryMapper.insertMessage(IdWorker.getId(), studentId, "退课成功",
                "您已成功退出《" + cc.getCourseName() + "(" + cc.getClassCode() + ")》课程。", new Date());
        return R.ok("退课成功");
    }

    /**
     * 候补递补：按 priority 从早到晚依次尝试原子容量扣减，成功即转正一位
     */
    private void promoteWaitlist(ClassDetailVo cc, Long roundId) {
        List<WaitlistEntity> queue = waitlistMapper.selectList(new LambdaQueryWrapper<WaitlistEntity>()
                .eq(WaitlistEntity::getCourseClassId, cc.getId())
                .eq(WaitlistEntity::getStatus, 0L)
                .orderByAsc(WaitlistEntity::getPriority));
        for (WaitlistEntity wait : queue) {
            // 余量可能已被并发请求占用，失败则继续尝试下一条
            int rows = queryMapper.incrSelectedCount(cc.getId());
            if (rows > 0) {
                recordSupport.upsertRecord(wait.getStudentId(), cc.getId(), cc.getCourseId(), cc.getSemesterId(), roundId, 3L);
                wait.setStatus(1L);
                wait.setUpdateTime(new Date());
                waitlistMapper.updateById(wait);
                queryMapper.insertMessage(IdWorker.getId(), wait.getStudentId(),
                        "候补转正成功",
                        "您候补的《" + cc.getCourseName() + "(" + cc.getClassCode() + ")》已转正，请及时查看课表。", new Date());
                return;
            }
        }
    }

    @Override
    public R<String> cancelWaitlist(ClassIdBo bo) {
        Long studentId = LoginHelper.getLoginUser().getId();
        WaitlistEntity wait = waitlistMapper.selectOne(new LambdaQueryWrapper<WaitlistEntity>()
                .eq(WaitlistEntity::getStudentId, studentId)
                .eq(WaitlistEntity::getCourseClassId, bo.getCourseClassId())
                .eq(WaitlistEntity::getStatus, 0L));
        if (wait == null) {
            return R.fail("您不在该教学班的候补队列中");
        }
        wait.setStatus(2L);
        wait.setUpdateTime(new Date());
        waitlistMapper.updateById(wait);
        return R.ok("已取消候补");
    }

    @Override
    public R<MySelectionVo> mySelection() {
        Long studentId = LoginHelper.getLoginUser().getId();
        Long semesterId = queryMapper.selectCurrentSemesterId();
        if (semesterId == null) {
            SelectionRoundEntity activeRound = currentActiveRound();
            if (activeRound != null) {
                semesterId = activeRound.getSemesterId();
            }
        }
        if (semesterId == null) {
            return R.fail("未找到当前学期数据");
        }
        MySelectionVo vo = new MySelectionVo();
        vo.setSemesterId(semesterId);
        vo.setSemesterName(queryMapper.selectSemesterName(semesterId));
        // 已选记录
        List<MyRecordVo> records = queryMapper.selectMyRecords(studentId, semesterId);
        if (!records.isEmpty()) {
            List<Long> ccIds = records.stream().map(MyRecordVo::getCourseClassId).collect(Collectors.toList());
            Map<Long, List<ScheduleVo>> scheduleMap = queryMapper.selectScheduleList(ccIds).stream()
                    .collect(Collectors.groupingBy(ScheduleVo::getCourseClassId));
            for (MyRecordVo rec : records) {
                List<ScheduleVo> schedules = scheduleMap.getOrDefault(rec.getCourseClassId(), List.of());
                rec.setSchedules(schedules);
                rec.setTimeDesc(SelectionUtil.buildTimeDesc(schedules));
                rec.setCourseTypeName(SelectionUtil.courseTypeName(rec.getCourseType()));
            }
        }
        vo.setRecords(records);
        // 志愿
        vo.setWishlist(queryMapper.selectMyWishlist(studentId, semesterId));
        // 候补（排名以 DB waitlist 表为准）
        List<MyWaitVo> waits = queryMapper.selectMyWaitlist(studentId, semesterId);
        for (MyWaitVo wait : waits) {
            Long before = waitlistMapper.selectCount(new LambdaQueryWrapper<WaitlistEntity>()
                    .eq(WaitlistEntity::getCourseClassId, wait.getCourseClassId())
                    .eq(WaitlistEntity::getStatus, 0L)
                    .lt(WaitlistEntity::getPriority, wait.getPriority()));
            wait.setRank((before == null ? 0 : before.intValue()) + 1);
        }
        vo.setWaitlist(waits);
        return R.ok(vo);
    }

    /**
     * 当前进行中的选课轮次（任意类型，取最新一个）
     */
    private SelectionRoundEntity currentActiveRound() {
        return roundMapper.selectOne(new LambdaQueryWrapper<SelectionRoundEntity>()
                .eq(SelectionRoundEntity::getStatus, 1L)
                .eq(SelectionRoundEntity::getDeleted, 0L)
                .orderByDesc(SelectionRoundEntity::getId)
                .last("limit 1"));
    }
}
