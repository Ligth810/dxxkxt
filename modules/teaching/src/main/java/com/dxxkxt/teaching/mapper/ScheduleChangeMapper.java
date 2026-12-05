package com.dxxkxt.teaching.mapper;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dxxkxt.common.mybatisPlus.mapper.BaseMapperPlus;
import com.dxxkxt.teaching.entity.ScheduleChangeEntity;
import com.dxxkxt.teaching.vo.scheduleChange.ScheduleChangeVo;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Date;

/**
 * 调停课Mapper
 */
@Mapper
public interface ScheduleChangeMapper extends BaseMapperPlus<ScheduleChangeMapper, ScheduleChangeEntity> {

    /**
     * 教师本人申请分页
     */
    Page<ScheduleChangeVo> selectTeacherPage(Page<ScheduleChangeVo> page, @Param("teacherId") Long teacherId);

    /**
     * 管理端申请分页（可按状态筛选）
     */
    Page<ScheduleChangeVo> selectAdminPage(Page<ScheduleChangeVo> page, @Param("status") Long status);

    /**
     * 插入站内消息（message 表无实体，审核通过后通知选课学生用）
     */
    @Insert("INSERT INTO message (id, user_id, title, content, is_read, create_time) " +
            "VALUES (#{id}, #{userId}, #{title}, #{content}, 0, #{createTime})")
    int insertMessage(@Param("id") Long id, @Param("userId") Long userId, @Param("title") String title,
                      @Param("content") String content, @Param("createTime") Date createTime);
}
