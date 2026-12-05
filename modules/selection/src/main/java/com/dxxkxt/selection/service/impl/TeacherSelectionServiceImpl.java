package com.dxxkxt.selection.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dxxkxt.common.core.domain.R;
import com.dxxkxt.common.satoken.utils.LoginHelper;
import com.dxxkxt.selection.bo.selection.StudentPageBo;
import com.dxxkxt.selection.mapper.SelectionQueryMapper;
import com.dxxkxt.selection.service.TeacherSelectionService;
import com.dxxkxt.selection.vo.selection.ClassDetailVo;
import com.dxxkxt.selection.vo.teacher.StudentListVo;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 教师选课管理服务实现
 */
@Service
public class TeacherSelectionServiceImpl implements TeacherSelectionService {

    @Resource
    private SelectionQueryMapper queryMapper;

    @Override
    public Page<StudentListVo> studentPage(StudentPageBo bo) {
        checkPermission(bo.getCourseClassId());
        return queryMapper.selectStudentPage(bo.build(), bo);
    }

    @Override
    public List<StudentListVo> studentList(Long courseClassId) {
        checkPermission(courseClassId);
        return queryMapper.selectStudentList(courseClassId);
    }

    /**
     * 权限校验：教师仅可查看本人教学班，管理员不限
     */
    private void checkPermission(Long courseClassId) {
        if (StpUtil.hasRole("admin")) {
            return;
        }
        Long userId = LoginHelper.getLoginUser().getId();
        ClassDetailVo cc = queryMapper.selectClassDetail(courseClassId);
        if (cc == null) {
            R.serviceException("教学班不存在");
        }
        if (!userId.equals(cc.getTeacherId())) {
            R.serviceException("无权查看该教学班的学生名单");
        }
    }
}
