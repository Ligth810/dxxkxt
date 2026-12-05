package com.dxxkxt.teaching.controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import com.dxxkxt.common.core.domain.R;
import com.dxxkxt.common.log.annotation.Log;
import com.dxxkxt.common.log.enums.BusinessType;
import com.dxxkxt.teaching.bo.timetable.TimetableMyBo;
import com.dxxkxt.teaching.service.TimetableService;
import com.dxxkxt.teaching.vo.timetable.TimetableVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 课表查询
 */
@Validated
@RestController
@RequestMapping("/timetable")
@Tag(name = "课表查询")
public class TimetableController {

    @Autowired
    private TimetableService timetableService;

    @SaCheckRole("student")
    @PostMapping("/my")
    @Operation(summary = "学生本人课表（semesterId为空取当前学期）")
    @Log(title = "查询学生课表", businessType = BusinessType.OTHER)
    public R<List<TimetableVo>> my(@RequestBody(required = false) TimetableMyBo bo) {
        return timetableService.myTimetable(bo);
    }

    @SaCheckRole("teacher")
    @PostMapping("/myTeacher")
    @Operation(summary = "教师本人授课课表（semesterId为空取当前学期）")
    @Log(title = "查询教师课表", businessType = BusinessType.OTHER)
    public R<List<TimetableVo>> myTeacher(@RequestBody(required = false) TimetableMyBo bo) {
        return timetableService.myTeacherTimetable(bo);
    }
}
