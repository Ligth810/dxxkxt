package com.dxxkxt.teaching.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dxxkxt.common.core.domain.R;
import com.dxxkxt.common.satoken.utils.LoginHelper;
import com.dxxkxt.teaching.bo.scheduleChange.ScheduleChangeAdminPageBo;
import com.dxxkxt.teaching.bo.scheduleChange.ScheduleChangeApplyBo;
import com.dxxkxt.teaching.bo.scheduleChange.ScheduleChangeAuditBo;
import com.dxxkxt.teaching.bo.scheduleChange.ScheduleChangeMyBo;
import com.dxxkxt.teaching.entity.ScheduleChangeEntity;
import com.dxxkxt.teaching.mapper.TeachingCourseClassMapper;
import com.dxxkxt.teaching.mapper.ScheduleChangeMapper;
import com.dxxkxt.teaching.mapper.TeachingCommonMapper;
import com.dxxkxt.teaching.service.ScheduleChangeService;
import com.dxxkxt.teaching.vo.scheduleChange.ScheduleChangeVo;
import com.dxxkxt.teaching.vo.score.CourseClassItemVo;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

/**
 * 调停课服务实现
 */
@Service
@Transactional
public class ScheduleChangeServiceImpl implements ScheduleChangeService {

    /** 类型：调课 */
    private static final long TYPE_CHANGE = 1L;
    /** 审核通过 */
    private static final long STATUS_PASS = 1L;
    /** 待审核 */
    private static final long STATUS_PENDING = 0L;

    @Resource
    private ScheduleChangeMapper scheduleChangeMapper;

    @Resource
    private TeachingCourseClassMapper teachingCourseClassMapper;

    @Resource
    private TeachingCommonMapper teachingCommonMapper;

    @Override
    public R<String> apply(ScheduleChangeApplyBo bo) {
        Long teacherId = LoginHelper.getLoginUser().getId();
        CourseClassItemVo courseClass = teachingCourseClassMapper.selectClassById(bo.getCourseClassId());
        if (courseClass == null) {
            R.serviceException("教学班不存在");
        }
        if (!courseClass.getTeacherId().equals(teacherId)) {
            R.serviceException("只能对自己任教的教学班申请调停课");
        }
        if (bo.getType() == TYPE_CHANGE && (bo.getNewDesc() == null || bo.getNewDesc().isBlank())) {
            R.serviceException("调课申请必须填写调整后时间");
        }
        ScheduleChangeEntity entity = new ScheduleChangeEntity();
        entity.setCourseClassId(bo.getCourseClassId());
        entity.setTeacherId(teacherId);
        entity.setType(bo.getType());
        entity.setOriginDesc(bo.getOriginDesc());
        entity.setNewDesc(bo.getNewDesc());
        entity.setReason(bo.getReason());
        entity.setStatus(STATUS_PENDING);
        Date now = new Date();
        entity.setCreateTime(now);
        entity.setUpdateTime(now);
        scheduleChangeMapper.insert(entity);
        return R.ok("申请已提交，等待审核");
    }

    @Override
    public R<Page<ScheduleChangeVo>> my(ScheduleChangeMyBo bo) {
        Long teacherId = LoginHelper.getLoginUser().getId();
        return R.ok(scheduleChangeMapper.selectTeacherPage(bo.build(), teacherId));
    }

    @Override
    public R<Page<ScheduleChangeVo>> adminPage(ScheduleChangeAdminPageBo bo) {
        return R.ok(scheduleChangeMapper.selectAdminPage(bo.build(), bo.getStatus()));
    }

    @Override
    public R<String> audit(ScheduleChangeAuditBo bo) {
        ScheduleChangeEntity change = scheduleChangeMapper.selectById(bo.getId());
        if (change == null) {
            return R.fail("申请不存在");
        }
        if (change.getStatus() == null || change.getStatus() != STATUS_PENDING) {
            return R.fail("该申请已审核，请勿重复审核");
        }
        change.setStatus(bo.getStatus());
        change.setAuditRemark(bo.getAuditRemark());
        change.setUpdateTime(new Date());
        scheduleChangeMapper.updateById(change);
        // 审核通过：通知该教学班全部选课学生
        if (bo.getStatus() == STATUS_PASS) {
            notifyStudents(change);
        }
        return R.ok("审核完成");
    }

    /**
     * 审核通过后给选课学生发送站内消息
     */
    private void notifyStudents(ScheduleChangeEntity change) {
        CourseClassItemVo courseClass = teachingCourseClassMapper.selectClassById(change.getCourseClassId());
        String courseName = courseClass == null ? "" : courseClass.getCourseName();
        List<Long> studentIds = teachingCommonMapper.selectClassStudentIds(change.getCourseClassId());
        if (CollUtil.isEmpty(studentIds)) {
            return;
        }
        StringBuilder content = new StringBuilder("您的《").append(courseName).append("》课程调停课通知：");
        if (change.getType() != null && change.getType() == TYPE_CHANGE) {
            content.append("课程时间调整为").append(change.getNewDesc() == null ? "" : change.getNewDesc()).append("。");
        } else {
            content.append("课程停课。");
        }
        if (change.getReason() != null && !change.getReason().isBlank()) {
            content.append("原因：").append(change.getReason());
        }
        String title = "调停课通知";
        Date now = new Date();
        for (Long studentId : studentIds) {
            scheduleChangeMapper.insertMessage(IdWorker.getId(),
                    studentId, title, content.toString(), now);
        }
    }
}
