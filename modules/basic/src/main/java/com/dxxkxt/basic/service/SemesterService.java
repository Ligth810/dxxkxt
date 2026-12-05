package com.dxxkxt.basic.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dxxkxt.basic.bo.semester.SelectSemesterBo;
import com.dxxkxt.basic.bo.semester.SemesterSaveBo;
import com.dxxkxt.basic.entity.SemesterEntity;
import com.dxxkxt.basic.vo.SemesterVo;
import com.dxxkxt.common.core.domain.R;
import java.util.List;

/**
 * 学期服务
 */
public interface SemesterService {

    /**
     * 分页查询学期
     */
    Page<SemesterEntity> selectPage(SelectSemesterBo bo);

    /**
     * 新增学期
     */
    R<String> add(SemesterSaveBo bo);

    /**
     * 修改学期
     */
    R<String> update(SemesterSaveBo bo);

    /**
     * 删除学期（逻辑删除）
     */
    R<String> delete(Long id);

    /**
     * 根据id查询学期
     */
    R<SemesterEntity> getById(Long id);

    /**
     * 查询全部未删除学期（下拉框）
     */
    List<SemesterVo> listAll();

    /**
     * 设置当前学期（先把所有学期 is_current 置0，再置该条为1）
     */
    R<String> setCurrent(Long id);
}
