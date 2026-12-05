package com.dxxkxt.selection.controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import cn.dev33.satoken.annotation.SaMode;
import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateUtil;
import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.support.ExcelTypeEnum;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dxxkxt.common.core.domain.R;
import com.dxxkxt.common.core.utils.ServletUtils;
import com.dxxkxt.common.file.FileUtils;
import com.dxxkxt.common.log.annotation.Log;
import com.dxxkxt.common.log.enums.BusinessType;
import com.dxxkxt.selection.bo.selection.ClassIdBo;
import com.dxxkxt.selection.bo.selection.StudentPageBo;
import com.dxxkxt.selection.service.TeacherSelectionService;
import com.dxxkxt.selection.vo.teacher.StudentListVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Date;
import java.util.List;

/**
 * 教师选课管理（教师查本人教学班，管理员可查任意教学班）
 */
@Validated
@RestController
@RequestMapping("/selectionTeacher")
@SaCheckRole(value = {"teacher", "admin"}, mode = SaMode.OR)
@Tag(name = "教师选课管理")
public class TeacherSelectionController {

    @Autowired
    private TeacherSelectionService teacherSelectionService;

    @PostMapping("/students")
    @Operation(summary = "分页查询教学班选课学生名单（教师仅限本人教学班，管理员不限；导出可不传分页参数或传大 pageSize）")
    @Log(title = "查询选课学生名单", businessType = BusinessType.SELECT)
    public R<Page<StudentListVo>> students(@Valid @RequestBody StudentPageBo bo) {
        return R.ok(teacherSelectionService.studentPage(bo));
    }

    @PostMapping("/exportStudents")
    @Operation(summary = "导出教学班选课学生名单 xlsx")
    @Log(title = "导出选课学生名单", businessType = BusinessType.EXPORT)
    public void exportStudents(@Valid @RequestBody ClassIdBo bo) {
        List<StudentListVo> data = teacherSelectionService.studentList(bo.getCourseClassId());
        try {
            final HttpServletResponse response = ServletUtils.getResponse();
            FileUtils.setAttachmentResponseHeader(response, "选课学生名单" + DateUtil.format(new Date(), DatePattern.PURE_DATETIME_PATTERN) + ".xlsx");
            EasyExcel.write(response.getOutputStream(), StudentListVo.class)
                    .excelType(ExcelTypeEnum.XLSX)
                    //一定要设置true，否则写入结束时不会自动关闭文件流
                    .autoCloseStream(true)
                    .sheet("学生名单")
                    .doWrite(data);
        } catch (Exception e) {
            e.printStackTrace();
            R.serviceException("导出失败", e.getMessage());
        }
    }
}
