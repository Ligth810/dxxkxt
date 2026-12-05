package com.dxxkxt.selection.util;

import com.dxxkxt.selection.vo.selection.ScheduleVo;

import java.util.List;

/**
 * 选课模块通用工具
 */
public class SelectionUtil {

    private static final String[] DAY_NAMES = {"", "周一", "周二", "周三", "周四", "周五", "周六", "周日"};
    private static final String[] COURSE_TYPE_NAMES = {"必修", "选修", "通识"};

    private SelectionUtil() {
    }

    /**
     * 星期序号转中文名
     */
    public static String dayName(Integer dayOfWeek) {
        if (dayOfWeek == null || dayOfWeek < 1 || dayOfWeek > 7) {
            return "";
        }
        return DAY_NAMES[dayOfWeek];
    }

    /**
     * 课程类型转中文名（0必修 1选修 2通识）
     */
    public static String courseTypeName(Long courseType) {
        if (courseType == null || courseType < 0 || courseType >= COURSE_TYPE_NAMES.length) {
            return "";
        }
        return COURSE_TYPE_NAMES[courseType.intValue()];
    }

    /**
     * 拼接上课时间描述，如：周一1-2节、周三3-4节
     */
    public static String buildTimeDesc(List<ScheduleVo> schedules) {
        if (schedules == null || schedules.isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (ScheduleVo s : schedules) {
            if (sb.length() > 0) {
                sb.append("、");
            }
            sb.append(dayName(s.getDayOfWeek()))
              .append(s.getStartSection()).append("-").append(s.getEndSection()).append("节");
        }
        return sb.toString();
    }

    /**
     * 判断两个时间片是否冲突：星期相同 + 节次区间重叠 + 周次重叠（周次为空视为全周）
     */
    public static boolean slotOverlap(Integer day1, Integer start1, Integer end1, Integer weekStart1, Integer weekEnd1,
                                      Integer day2, Integer start2, Integer end2, Integer weekStart2, Integer weekEnd2) {
        if (day1 == null || day2 == null || !day1.equals(day2)) {
            return false;
        }
        if (start1 == null || end1 == null || start2 == null || end2 == null) {
            return false;
        }
        // 节次区间重叠
        if (start1 > end2 || start2 > end1) {
            return false;
        }
        // 周次重叠
        int aStart = weekStart1 == null ? 1 : weekStart1;
        int aEnd = weekEnd1 == null ? Integer.MAX_VALUE : weekEnd1;
        int bStart = weekStart2 == null ? 1 : weekStart2;
        int bEnd = weekEnd2 == null ? Integer.MAX_VALUE : weekEnd2;
        return aStart <= bEnd && bStart <= aEnd;
    }
}
