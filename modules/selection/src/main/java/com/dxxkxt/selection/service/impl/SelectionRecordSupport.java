package com.dxxkxt.selection.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.dxxkxt.selection.entity.SelectionRecordEntity;
import com.dxxkxt.selection.mapper.SelectionRecordMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;

import java.util.Date;

/**
 * 选课记录落库公共组件（抽签中签/补选直选/候补转正共用）
 */
@Component
public class SelectionRecordSupport {

    @Resource
    private SelectionRecordMapper recordMapper;

    /**
     * 落库选课记录：同教学班已有记录（如已退）则复用更新，避免唯一键冲突；否则插入新记录
     */
    public void upsertRecord(Long studentId, Long courseClassId, Long courseId, Long semesterId,
                             Long roundId, Long type) {
        SelectionRecordEntity exist = recordMapper.selectOne(new LambdaQueryWrapper<SelectionRecordEntity>()
                .eq(SelectionRecordEntity::getStudentId, studentId)
                .eq(SelectionRecordEntity::getCourseClassId, courseClassId));
        Date now = new Date();
        if (exist != null) {
            exist.setType(type);
            exist.setStatus(1L);
            exist.setRoundId(roundId);
            exist.setUpdateTime(now);
            recordMapper.updateById(exist);
        } else {
            SelectionRecordEntity record = new SelectionRecordEntity();
            record.setStudentId(studentId);
            record.setCourseClassId(courseClassId);
            record.setCourseId(courseId);
            record.setSemesterId(semesterId);
            record.setRoundId(roundId);
            record.setType(type);
            record.setStatus(1L);
            record.setCreateTime(now);
            recordMapper.insert(record);
        }
    }
}
