package com.dxxkxt.basic.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dxxkxt.basic.bo.clazz.ClazzSaveBo;
import com.dxxkxt.basic.bo.clazz.SelectClazzBo;
import com.dxxkxt.basic.entity.ClazzEntity;
import com.dxxkxt.basic.vo.ClazzVo;
import com.dxxkxt.common.core.domain.R;
import java.util.List;

/**
 * 班级服务
 */
public interface ClazzService {

    /**
     * 分页查询班级
     */
    Page<ClazzEntity> selectPage(SelectClazzBo bo);

    /**
     * 新增班级
     */
    R<String> add(ClazzSaveBo bo);

    /**
     * 修改班级
     */
    R<String> update(ClazzSaveBo bo);

    /**
     * 删除班级（逻辑删除，需校验无学生引用）
     */
    R<String> delete(Long id);

    /**
     * 根据id查询班级
     */
    R<ClazzEntity> getById(Long id);

    /**
     * 查询全部未删除班级（下拉框，含专业名称）
     */
    List<ClazzVo> listAll();
}
