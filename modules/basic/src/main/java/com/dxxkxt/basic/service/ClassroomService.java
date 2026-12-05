package com.dxxkxt.basic.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dxxkxt.basic.bo.classroom.ClassroomSaveBo;
import com.dxxkxt.basic.bo.classroom.SelectClassroomBo;
import com.dxxkxt.basic.entity.ClassroomEntity;
import com.dxxkxt.basic.vo.ClassroomVo;
import com.dxxkxt.common.core.domain.R;
import java.util.List;

/**
 * 教室服务
 */
public interface ClassroomService {

    /**
     * 分页查询教室
     */
    Page<ClassroomEntity> selectPage(SelectClassroomBo bo);

    /**
     * 新增教室
     */
    R<String> add(ClassroomSaveBo bo);

    /**
     * 修改教室
     */
    R<String> update(ClassroomSaveBo bo);

    /**
     * 删除教室（逻辑删除）
     */
    R<String> delete(Long id);

    /**
     * 根据id查询教室
     */
    R<ClassroomEntity> getById(Long id);

    /**
     * 查询全部未删除教室（下拉框）
     */
    List<ClassroomVo> listAll();
}
