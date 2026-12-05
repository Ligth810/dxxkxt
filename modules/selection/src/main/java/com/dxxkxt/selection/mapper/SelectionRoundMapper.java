package com.dxxkxt.selection.mapper;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dxxkxt.common.mybatisPlus.mapper.BaseMapperPlus;
import com.dxxkxt.selection.bo.round.RoundPageBo;
import com.dxxkxt.selection.entity.SelectionRoundEntity;
import com.dxxkxt.selection.vo.round.SelectionRoundVo;
import org.apache.ibatis.annotations.Mapper;

/**
 * 选课轮次 Mapper
 */
@Mapper
public interface SelectionRoundMapper extends BaseMapperPlus<SelectionRoundMapper, SelectionRoundEntity> {

    /**
     * 分页查询轮次（联查学期名称）
     */
    Page<SelectionRoundVo> selectRoundPage(Page<SelectionRoundVo> page, RoundPageBo bo);
}
