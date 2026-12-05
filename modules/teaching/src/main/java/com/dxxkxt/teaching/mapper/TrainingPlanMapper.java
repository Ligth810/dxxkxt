package com.dxxkxt.teaching.mapper;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dxxkxt.common.mybatisPlus.mapper.BaseMapperPlus;
import com.dxxkxt.teaching.entity.TrainingPlanEntity;
import com.dxxkxt.teaching.vo.trainingPlan.TrainingPlanVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 培养方案Mapper
 */
@Mapper
public interface TrainingPlanMapper extends BaseMapperPlus<TrainingPlanMapper, TrainingPlanEntity> {

    /**
     * 培养方案分页（联查专业名称）
     */
    Page<TrainingPlanVo> selectPlanPage(Page<TrainingPlanVo> page, @Param("planName") String planName, @Param("majorId") Long majorId);
}
