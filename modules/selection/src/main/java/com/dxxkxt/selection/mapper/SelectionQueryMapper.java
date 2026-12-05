package com.dxxkxt.selection.mapper;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dxxkxt.selection.bo.selection.AvailableBo;
import com.dxxkxt.selection.bo.selection.StudentPageBo;
import com.dxxkxt.selection.vo.selection.*;
import com.dxxkxt.selection.vo.teacher.StudentListVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 选课模块跨表查询 Mapper（course/course_class 等非本模块表仅在此 JOIN，不建实体）
 */
@Mapper
public interface SelectionQueryMapper {

    /**
     * 余量+1（原子条件更新：仅当已选人数小于容量）
     */
    int incrSelectedCount(@Param("courseClassId") Long courseClassId);

    /**
     * 余量-1（原子条件更新：仅当已选人数大于0）
     */
    int decrSelectedCount(@Param("courseClassId") Long courseClassId);

    /**
     * 教学班详情（联查课程）
     */
    ClassDetailVo selectClassDetail(@Param("courseClassId") Long courseClassId);

    /**
     * 分页查询当前轮次可选教学班（JOIN course/user/semester/classroom/department）
     */
    Page<AvailableClassVo> selectAvailablePage(Page<AvailableClassVo> page,
                                               @Param("semesterId") Long semesterId,
                                               @Param("bo") AvailableBo bo);

    /**
     * 批量查询教学班的上课时间安排（含教室名）
     */
    List<ScheduleVo> selectScheduleList(@Param("ccIds") List<Long> ccIds);

    /**
     * 查询学生已选课程（同学期 status=1）的时间片（含周次，用于冲突检测）
     */
    List<SlotVo> selectStudentSlots(@Param("studentId") Long studentId, @Param("semesterId") Long semesterId);

    /**
     * 查询学生某轮次已填志愿教学班的时间片（可排除某一教学班）
     */
    List<SlotVo> selectWishSlots(@Param("studentId") Long studentId,
                                 @Param("roundId") Long roundId,
                                 @Param("excludeCcId") Long excludeCcId);

    /**
     * 查询课程组的先修课关系
     */
    List<PrereqPairVo> selectPrereqPairs(@Param("courseIds") List<Long> courseIds);

    /**
     * 查询学生已通过的课程ID（score status=1 且 score>=60）
     */
    List<Long> selectPassedCourseIds(@Param("studentId") Long studentId);

    /**
     * 分页查询教学班选课学生名单（JOIN user/clazz/major）
     */
    Page<StudentListVo> selectStudentPage(Page<StudentListVo> page, @Param("bo") StudentPageBo bo);

    /**
     * 查询教学班全部选课学生名单（导出用）
     */
    List<StudentListVo> selectStudentList(@Param("courseClassId") Long courseClassId);

    /**
     * 直接插入站内消息
     */
    int insertMessage(@Param("id") Long id, @Param("userId") Long userId,
                      @Param("title") String title, @Param("content") String content,
                      @Param("createTime") Date createTime);

    /**
     * 统计学生某轮次已填志愿课程的学分和
     */
    BigDecimal sumWishCredit(@Param("studentId") Long studentId, @Param("roundId") Long roundId);

    /**
     * 统计学生某轮次已中签（status=1）课程的学分和
     */
    BigDecimal sumRoundRecordCredit(@Param("studentId") Long studentId, @Param("roundId") Long roundId);

    /**
     * 统计学生同学期已选（status=1）课程的学分和
     */
    BigDecimal sumSemesterRecordCredit(@Param("studentId") Long studentId, @Param("semesterId") Long semesterId);

    /**
     * 查询当前学期ID（is_current=1）
     */
    Long selectCurrentSemesterId();

    /**
     * 查询学期名称
     */
    String selectSemesterName(@Param("semesterId") Long semesterId);

    /**
     * 查询我的选课记录列表（JOIN course_class/course/user）
     */
    List<MyRecordVo> selectMyRecords(@Param("studentId") Long studentId, @Param("semesterId") Long semesterId);

    /**
     * 查询我的预选志愿列表（JOIN course_class/course）
     */
    List<MyWishVo> selectMyWishlist(@Param("studentId") Long studentId, @Param("semesterId") Long semesterId);

    /**
     * 查询我的候补队列列表（status=0，JOIN course_class/course）
     */
    List<MyWaitVo> selectMyWaitlist(@Param("studentId") Long studentId, @Param("semesterId") Long semesterId);
}
