package com.dxxkxt.basic.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dxxkxt.basic.bo.department.DepartmentSaveBo;
import com.dxxkxt.basic.bo.department.SelectDepartmentBo;
import com.dxxkxt.basic.entity.DepartmentEntity;
import com.dxxkxt.basic.vo.DepartmentVo;
import com.dxxkxt.common.core.domain.R;
import java.util.List;

/**
 * 院系服务
 */
public interface DepartmentService {

    /**
     * 分页查询院系
     */
    Page<DepartmentEntity> selectPage(SelectDepartmentBo bo);

    /**
     * 新增院系
     */
    R<String> add(DepartmentSaveBo bo);

    /**
     * 修改院系
     */
    R<String> update(DepartmentSaveBo bo);

    /**
     * 删除院系（逻辑删除）
     */
    R<String> delete(Long id);

    /**
     * 根据id查询院系
     */
    R<DepartmentEntity> getById(Long id);

    /**
     * 查询全部未删除院系（下拉框）
     */
    List<DepartmentVo> listAll();
}
