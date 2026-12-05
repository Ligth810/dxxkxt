package com.dxxkxt.selection.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dxxkxt.selection.bo.selection.StudentPageBo;
import com.dxxkxt.selection.vo.teacher.StudentListVo;

import java.util.List;

/**
 * 教师选课管理服务
 */
public interface TeacherSelectionService {

    /**
     * 分页查询本人（或管理员任意）教学班的选课学生名单
     */
    Page<StudentListVo> studentPage(StudentPageBo bo);

    /**
     * 查询教学班全部选课学生名单（导出用）
     */
    List<StudentListVo> studentList(Long courseClassId);
}
