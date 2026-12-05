package com.dxxkxt.basic.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dxxkxt.basic.bo.major.MajorSaveBo;
import com.dxxkxt.basic.bo.major.SelectMajorBo;
import com.dxxkxt.basic.entity.MajorEntity;
import com.dxxkxt.basic.vo.MajorVo;
import com.dxxkxt.common.core.domain.R;
import java.util.List;

/**
 * 专业服务
 */
public interface MajorService {

    /**
     * 分页查询专业
     */
    Page<MajorEntity> selectPage(SelectMajorBo bo);

    /**
     * 新增专业
     */
    R<String> add(MajorSaveBo bo);

    /**
     * 修改专业
     */
    R<String> update(MajorSaveBo bo);

    /**
     * 删除专业（逻辑删除，需校验无班级/学生/培养方案引用）
     */
    R<String> delete(Long id);

    /**
     * 根据id查询专业
     */
    R<MajorEntity> getById(Long id);

    /**
     * 查询全部未删除专业（下拉框，含院系名称）
     */
    List<MajorVo> listAll();
}
