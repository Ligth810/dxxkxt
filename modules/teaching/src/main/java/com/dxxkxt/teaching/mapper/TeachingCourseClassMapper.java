package com.dxxkxt.teaching.mapper;

import com.dxxkxt.teaching.vo.score.CourseClassItemVo;
import com.dxxkxt.teaching.vo.timetable.TimetableVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 教学班联查Mapper（course_class 无实体，JOIN 出 VO）
 */
@Mapper
public interface TeachingCourseClassMapper {

    /**
     * 查询教师任教教学班列表（联查课程/学期）
     */
    @Select("SELECT cc.id, cc.class_code AS classCode, cc.course_id AS courseId, c.course_name AS courseName, " +
            "c.credit, cc.semester_id AS semesterId, s.name AS semesterName, cc.teacher_id AS teacherId, " +
            "cc.selected_count AS selectedCount, cc.capacity, cc.status " +
            "FROM course_class cc " +
            "JOIN course c ON cc.course_id = c.id " +
            "JOIN semester s ON cc.semester_id = s.id " +
            "WHERE cc.teacher_id = #{teacherId} AND cc.deleted = 0 " +
            "ORDER BY cc.id DESC")
    List<CourseClassItemVo> selectTeacherClassList(@Param("teacherId") Long teacherId);

    /**
     * 按ID查询教学班（联查课程/学期，排除已删除）
     */
    @Select("SELECT cc.id, cc.class_code AS classCode, cc.course_id AS courseId, c.course_name AS courseName, " +
            "c.credit, cc.semester_id AS semesterId, s.name AS semesterName, cc.teacher_id AS teacherId, " +
            "cc.selected_count AS selectedCount, cc.capacity, cc.status " +
            "FROM course_class cc " +
            "JOIN course c ON cc.course_id = c.id " +
            "JOIN semester s ON cc.semester_id = s.id " +
            "WHERE cc.id = #{id} AND cc.deleted = 0")
    CourseClassItemVo selectClassById(@Param("id") Long id);

    /**
     * 查询当前学期ID
     */
    @Select("SELECT id FROM semester WHERE is_current = 1 AND deleted = 0 ORDER BY id DESC LIMIT 1")
    Long selectCurrentSemesterId();

    /**
     * 学生本人课表（选课记录联查排课时间/课程/教师/教室）
     */
    List<TimetableVo> selectStudentTimetable(@Param("studentId") Long studentId, @Param("semesterId") Long semesterId);

    /**
     * 教师本人授课课表（排课时间联查课程/教室）
     */
    List<TimetableVo> selectTeacherTimetable(@Param("teacherId") Long teacherId, @Param("semesterId") Long semesterId);
}
