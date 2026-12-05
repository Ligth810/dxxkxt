-- =============================================================
-- 大学选课系统（dxxkxt）业务表初始化脚本
-- 环境：MySQL 8.x，字符集 utf8mb4
-- 说明：包含基础数据、课程、选课、成绩、培养方案、评教、公告、消息等
--       全部业务表及演示用种子数据
-- =============================================================

USE dxxkxt;

-- ----------------------------
-- 用户表扩展字段（学号/专业/班级/年级）
-- ----------------------------
ALTER TABLE `user`
    ADD COLUMN `student_no` VARCHAR(20)  NULL COMMENT '学号' AFTER `user_pic`,
    ADD COLUMN `major_id`   BIGINT       NULL COMMENT '专业ID' AFTER `student_no`,
    ADD COLUMN `clazz_id`   BIGINT       NULL COMMENT '班级ID' AFTER `major_id`,
    ADD COLUMN `grade`      VARCHAR(10)  NULL COMMENT '年级' AFTER `clazz_id`;

-- ----------------------------
-- 院系表
-- ----------------------------
DROP TABLE IF EXISTS `department`;
CREATE TABLE `department` (
    `id`          BIGINT       NOT NULL COMMENT '院系ID',
    `dept_code`   VARCHAR(20)  NOT NULL COMMENT '院系编码',
    `dept_name`   VARCHAR(64)  NOT NULL COMMENT '院系名称',
    `intro`       VARCHAR(500) NULL     COMMENT '简介',
    `create_time` DATETIME     NULL     COMMENT '创建时间',
    `update_time` DATETIME     NULL     COMMENT '更新时间',
    `deleted`     BIGINT       NULL DEFAULT 0 COMMENT '逻辑删除标识',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_department_code` (`dept_code`)
) ENGINE = InnoDB COMMENT = '院系表';

-- ----------------------------
-- 专业表
-- ----------------------------
DROP TABLE IF EXISTS `major`;
CREATE TABLE `major` (
    `id`          BIGINT       NOT NULL COMMENT '专业ID',
    `major_code`  VARCHAR(20)  NOT NULL COMMENT '专业编码',
    `major_name`  VARCHAR(64)  NOT NULL COMMENT '专业名称',
    `dept_id`     BIGINT       NOT NULL COMMENT '所属院系ID',
    `degree_type` VARCHAR(20)  NULL     COMMENT '学位类型',
    `duration`    INT          NULL     COMMENT '学制（年）',
    `create_time` DATETIME     NULL     COMMENT '创建时间',
    `update_time` DATETIME     NULL     COMMENT '更新时间',
    `deleted`     BIGINT       NULL DEFAULT 0 COMMENT '逻辑删除标识',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_major_code` (`major_code`),
    KEY `idx_major_dept_id` (`dept_id`)
) ENGINE = InnoDB COMMENT = '专业表';

-- ----------------------------
-- 班级表
-- ----------------------------
DROP TABLE IF EXISTS `clazz`;
CREATE TABLE `clazz` (
    `id`          BIGINT      NOT NULL COMMENT '班级ID',
    `clazz_name`  VARCHAR(64) NOT NULL COMMENT '班级名称',
    `major_id`    BIGINT      NOT NULL COMMENT '所属专业ID',
    `grade`       VARCHAR(10) NULL     COMMENT '年级',
    `create_time` DATETIME    NULL     COMMENT '创建时间',
    `update_time` DATETIME    NULL     COMMENT '更新时间',
    `deleted`     BIGINT      NULL DEFAULT 0 COMMENT '逻辑删除标识',
    PRIMARY KEY (`id`),
    KEY `idx_clazz_major_id` (`major_id`)
) ENGINE = InnoDB COMMENT = '班级表';

-- ----------------------------
-- 教室表
-- ----------------------------
DROP TABLE IF EXISTS `classroom`;
CREATE TABLE `classroom` (
    `id`          BIGINT      NOT NULL COMMENT '教室ID',
    `room_name`   VARCHAR(64) NOT NULL COMMENT '教室名称',
    `building`    VARCHAR(64) NULL     COMMENT '教学楼',
    `capacity`    INT         NULL     COMMENT '容纳人数',
    `room_type`   BIGINT      NULL DEFAULT 0 COMMENT '教室类型：0普通 1机房 2实验室 3报告厅',
    `create_time` DATETIME    NULL     COMMENT '创建时间',
    `update_time` DATETIME    NULL     COMMENT '更新时间',
    `deleted`     BIGINT      NULL DEFAULT 0 COMMENT '逻辑删除标识',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB COMMENT = '教室表';

-- ----------------------------
-- 学期表
-- ----------------------------
DROP TABLE IF EXISTS `semester`;
CREATE TABLE `semester` (
    `id`          BIGINT      NOT NULL COMMENT '学期ID',
    `name`        VARCHAR(32) NOT NULL COMMENT '学期名称，如 2025-2026-1',
    `start_date`  DATE        NULL     COMMENT '开始日期',
    `end_date`    DATE        NULL     COMMENT '结束日期',
    `week_count`  INT         NULL     COMMENT '教学周数',
    `is_current`  BIGINT      NULL DEFAULT 0 COMMENT '是否当前学期，0否 1是',
    `create_time` DATETIME    NULL     COMMENT '创建时间',
    `update_time` DATETIME    NULL     COMMENT '更新时间',
    `deleted`     BIGINT      NULL DEFAULT 0 COMMENT '逻辑删除标识',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB COMMENT = '学期表';

-- ----------------------------
-- 课程库表
-- ----------------------------
DROP TABLE IF EXISTS `course`;
CREATE TABLE `course` (
    `id`          BIGINT       NOT NULL COMMENT '课程ID',
    `course_code` VARCHAR(20)  NOT NULL COMMENT '课程编码',
    `course_name` VARCHAR(64)  NOT NULL COMMENT '课程名称',
    `credit`      DECIMAL(4,1) NOT NULL COMMENT '学分',
    `hours`       INT          NULL     COMMENT '学时',
    `dept_id`     BIGINT       NULL     COMMENT '开课院系ID',
    `course_type` BIGINT       NULL COMMENT '课程类型：0必修 1选修 2通识',
    `description` VARCHAR(1000) NULL    COMMENT '课程简介',
    `create_time` DATETIME     NULL     COMMENT '创建时间',
    `update_time` DATETIME     NULL     COMMENT '更新时间',
    `deleted`     BIGINT       NULL DEFAULT 0 COMMENT '逻辑删除标识',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_course_code` (`course_code`),
    KEY `idx_course_dept_id` (`dept_id`)
) ENGINE = InnoDB COMMENT = '课程库表';

-- ----------------------------
-- 先修课关系表
-- ----------------------------
DROP TABLE IF EXISTS `prerequisite`;
CREATE TABLE `prerequisite` (
    `id`            BIGINT NOT NULL COMMENT '主键',
    `course_id`     BIGINT NOT NULL COMMENT '课程ID',
    `pre_course_id` BIGINT NOT NULL COMMENT '先修课程ID',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_prerequisite` (`course_id`, `pre_course_id`)
) ENGINE = InnoDB COMMENT = '先修课关系表';

-- ----------------------------
-- 教学班表（一门课程的一个授课班级，教师开课申请即创建此表记录）
-- status：0待审核 1开课中 2已拒绝 3已停开
-- ----------------------------
DROP TABLE IF EXISTS `course_class`;
CREATE TABLE `course_class` (
    `id`             BIGINT       NOT NULL COMMENT '教学班ID',
    `class_code`     VARCHAR(32)  NOT NULL COMMENT '教学班编号，如 DS101-01',
    `course_id`      BIGINT       NOT NULL COMMENT '课程ID',
    `semester_id`    BIGINT       NOT NULL COMMENT '学期ID',
    `teacher_id`     BIGINT       NOT NULL COMMENT '授课教师用户ID',
    `classroom_id`   BIGINT       NULL     COMMENT '教室ID',
    `capacity`       INT          NOT NULL DEFAULT 0 COMMENT '容量（选课人数上限）',
    `selected_count` INT          NOT NULL DEFAULT 0 COMMENT '已选人数',
    `week_start`     INT          NULL     COMMENT '起始周',
    `week_end`       INT          NULL     COMMENT '结束周',
    `exam_type`      VARCHAR(20)  NULL     COMMENT '考核方式：考试/考查',
    `apply_reason`   VARCHAR(500) NULL     COMMENT '开课申请说明（status=0时）',
    `status`         BIGINT       NOT NULL DEFAULT 0 COMMENT '状态：0待审核 1开课中 2已拒绝 3已停开',
    `create_time`    DATETIME     NULL     COMMENT '创建时间',
    `update_time`    DATETIME     NULL     COMMENT '更新时间',
    `deleted`        BIGINT       NULL DEFAULT 0 COMMENT '逻辑删除标识',
    PRIMARY KEY (`id`),
    KEY `idx_cc_course_id` (`course_id`),
    KEY `idx_cc_semester_id` (`semester_id`),
    KEY `idx_cc_teacher_id` (`teacher_id`)
) ENGINE = InnoDB COMMENT = '教学班表';

-- ----------------------------
-- 排课时间表（周课表数据来源）
-- ----------------------------
DROP TABLE IF EXISTS `class_schedule`;
CREATE TABLE `class_schedule` (
    `id`              BIGINT NOT NULL COMMENT '主键',
    `course_class_id` BIGINT NOT NULL COMMENT '教学班ID',
    `day_of_week`     INT    NOT NULL COMMENT '星期：1-7（周一到周日）',
    `start_section`   INT    NOT NULL COMMENT '开始节次：1-12',
    `end_section`     INT    NOT NULL COMMENT '结束节次：1-12',
    `classroom_id`    BIGINT NULL COMMENT '教室ID',
    PRIMARY KEY (`id`),
    KEY `idx_schedule_cc_id` (`course_class_id`)
) ENGINE = InnoDB COMMENT = '排课时间表';

-- ----------------------------
-- 选课轮次表
-- round_type：1预选（志愿抽签） 2补选（先到先得） 3退改选
-- status：0未开始 1进行中 2已结束
-- ----------------------------
DROP TABLE IF EXISTS `selection_round`;
CREATE TABLE `selection_round` (
    `id`              BIGINT      NOT NULL COMMENT '轮次ID',
    `semester_id`     BIGINT      NOT NULL COMMENT '学期ID',
    `name`            VARCHAR(64) NOT NULL COMMENT '轮次名称',
    `round_type`      BIGINT      NOT NULL COMMENT '轮次类型：1预选 2补选 3退改选',
    `start_time`      DATETIME    NOT NULL COMMENT '开始时间',
    `end_time`        DATETIME    NOT NULL COMMENT '结束时间',
    `max_credit`      DECIMAL(4,1) NULL    COMMENT '本轮学分上限',
    `max_course_count` INT        NULL     COMMENT '本轮课程门数上限',
    `lottery_done`    BIGINT      NULL DEFAULT 0 COMMENT '预选抽签是否已执行，0否 1是',
    `status`          BIGINT      NOT NULL DEFAULT 0 COMMENT '状态：0未开始 1进行中 2已结束',
    `create_time`     DATETIME    NULL     COMMENT '创建时间',
    `update_time`     DATETIME    NULL     COMMENT '更新时间',
    `deleted`         BIGINT      NULL DEFAULT 0 COMMENT '逻辑删除标识',
    PRIMARY KEY (`id`),
    KEY `idx_round_semester_id` (`semester_id`)
) ENGINE = InnoDB COMMENT = '选课轮次表';

-- ----------------------------
-- 预选志愿表（预选阶段学生提交的志愿，按 wish_order 抽签）
-- ----------------------------
DROP TABLE IF EXISTS `selection_wishlist`;
CREATE TABLE `selection_wishlist` (
    `id`              BIGINT   NOT NULL COMMENT '主键',
    `student_id`      BIGINT   NOT NULL COMMENT '学生用户ID',
    `course_class_id` BIGINT   NOT NULL COMMENT '教学班ID',
    `semester_id`     BIGINT   NOT NULL COMMENT '学期ID',
    `round_id`        BIGINT   NOT NULL COMMENT '轮次ID',
    `wish_order`      INT      NOT NULL COMMENT '志愿序号：1第一志愿 2第二志愿...',
    `create_time`     DATETIME NULL     COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_wishlist` (`student_id`, `course_class_id`, `round_id`),
    KEY `idx_wishlist_student` (`student_id`),
    KEY `idx_wishlist_cc` (`course_class_id`)
) ENGINE = InnoDB COMMENT = '预选志愿表';

-- ----------------------------
-- 选课记录表
-- type：1预选中签 2补选直选 3候补转正
-- status：1已选 2已退
-- ----------------------------
DROP TABLE IF EXISTS `selection_record`;
CREATE TABLE `selection_record` (
    `id`              BIGINT      NOT NULL COMMENT '主键',
    `student_id`      BIGINT      NOT NULL COMMENT '学生用户ID',
    `course_class_id` BIGINT      NOT NULL COMMENT '教学班ID',
    `course_id`       BIGINT      NOT NULL COMMENT '课程ID',
    `semester_id`     BIGINT      NOT NULL COMMENT '学期ID',
    `round_id`        BIGINT      NULL     COMMENT '轮次ID',
    `type`            BIGINT      NOT NULL COMMENT '选课方式：1预选中签 2补选直选 3候补转正',
    `status`          BIGINT      NOT NULL DEFAULT 1 COMMENT '状态：1已选 2已退',
    `create_time`     DATETIME    NULL     COMMENT '选课时间',
    `update_time`     DATETIME    NULL     COMMENT '退课时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_record_student_cc` (`student_id`, `course_class_id`),
    KEY `idx_record_student` (`student_id`),
    KEY `idx_record_cc` (`course_class_id`),
    KEY `idx_record_semester` (`semester_id`)
) ENGINE = InnoDB COMMENT = '选课记录表';

-- ----------------------------
-- 候补队列表（补选阶段余量不足时排队，余量释放后自动递补）
-- status：0排队中 1已转正 2已取消
-- ----------------------------
DROP TABLE IF EXISTS `waitlist`;
CREATE TABLE `waitlist` (
    `id`              BIGINT   NOT NULL COMMENT '主键',
    `student_id`      BIGINT   NOT NULL COMMENT '学生用户ID',
    `course_class_id` BIGINT   NOT NULL COMMENT '教学班ID',
    `semester_id`     BIGINT   NOT NULL COMMENT '学期ID',
    `priority`        BIGINT   NULL COMMENT '排队优先级（时间戳，先排先递补）',
    `status`          BIGINT   NOT NULL DEFAULT 0 COMMENT '状态：0排队中 1已转正 2已取消',
    `create_time`     DATETIME NULL     COMMENT '排队时间',
    `update_time`     DATETIME NULL     COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_waitlist_cc` (`course_class_id`),
    KEY `idx_waitlist_student` (`student_id`)
) ENGINE = InnoDB COMMENT = '候补队列表';

-- ----------------------------
-- 成绩表
-- status：0草稿 1已提交
-- ----------------------------
DROP TABLE IF EXISTS `score`;
CREATE TABLE `score` (
    `id`              BIGINT        NOT NULL COMMENT '主键',
    `student_id`      BIGINT        NOT NULL COMMENT '学生用户ID',
    `course_class_id` BIGINT        NOT NULL COMMENT '教学班ID',
    `course_id`       BIGINT        NOT NULL COMMENT '课程ID',
    `semester_id`     BIGINT        NOT NULL COMMENT '学期ID',
    `score`           DECIMAL(5,1)  NULL     COMMENT '百分制成绩',
    `gpa_point`       DECIMAL(3,1)  NULL     COMMENT '绩点',
    `grade_level`     VARCHAR(20)   NULL     COMMENT '等级：优秀/良好/中等/及格/不及格',
    `status`          BIGINT        NOT NULL DEFAULT 0 COMMENT '状态：0草稿 1已提交',
    `create_time`     DATETIME      NULL     COMMENT '创建时间',
    `update_time`     DATETIME      NULL     COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_score_student_cc` (`student_id`, `course_class_id`),
    KEY `idx_score_student` (`student_id`),
    KEY `idx_score_cc` (`course_class_id`),
    KEY `idx_score_semester` (`semester_id`)
) ENGINE = InnoDB COMMENT = '成绩表';

-- ----------------------------
-- 培养方案表
-- ----------------------------
DROP TABLE IF EXISTS `training_plan`;
CREATE TABLE `training_plan` (
    `id`           BIGINT      NOT NULL COMMENT '方案ID',
    `plan_name`    VARCHAR(64) NOT NULL COMMENT '方案名称',
    `major_id`     BIGINT      NOT NULL COMMENT '专业ID',
    `grade`        VARCHAR(10) NULL     COMMENT '适用年级',
    `total_credit` DECIMAL(5,1) NULL    COMMENT '毕业总学分要求',
    `create_time`  DATETIME    NULL     COMMENT '创建时间',
    `update_time`  DATETIME    NULL     COMMENT '更新时间',
    `deleted`      BIGINT      NULL DEFAULT 0 COMMENT '逻辑删除标识',
    PRIMARY KEY (`id`),
    KEY `idx_plan_major_id` (`major_id`)
) ENGINE = InnoDB COMMENT = '培养方案表';

-- ----------------------------
-- 培养方案课程表
-- course_type：0必修 1选修 2通识；suggest_term：建议修读学期序号（第几学期）
-- ----------------------------
DROP TABLE IF EXISTS `plan_course`;
CREATE TABLE `plan_course` (
    `id`           BIGINT      NOT NULL COMMENT '主键',
    `plan_id`      BIGINT      NOT NULL COMMENT '培养方案ID',
    `course_id`    BIGINT      NOT NULL COMMENT '课程ID',
    `course_type`  BIGINT      NULL COMMENT '课程类型：0必修 1选修 2通识',
    `suggest_term` INT         NULL     COMMENT '建议修读学期（第几学期）',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_plan_course` (`plan_id`, `course_id`)
) ENGINE = InnoDB COMMENT = '培养方案课程表';

-- ----------------------------
-- 评教表
-- ----------------------------
DROP TABLE IF EXISTS `evaluation`;
CREATE TABLE `evaluation` (
    `id`              BIGINT       NOT NULL COMMENT '主键',
    `student_id`      BIGINT       NOT NULL COMMENT '学生用户ID',
    `course_class_id` BIGINT       NOT NULL COMMENT '教学班ID',
    `teacher_id`      BIGINT       NOT NULL COMMENT '教师用户ID',
    `semester_id`     BIGINT       NOT NULL COMMENT '学期ID',
    `rating`          INT          NOT NULL COMMENT '评分：1-5星',
    `content`         VARCHAR(500) NULL     COMMENT '评语',
    `anonymous`       BIGINT       NULL DEFAULT 0 COMMENT '是否匿名，0否 1是',
    `create_time`     DATETIME     NULL     COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_evaluation` (`student_id`, `course_class_id`),
    KEY `idx_evaluation_teacher` (`teacher_id`)
) ENGINE = InnoDB COMMENT = '评教表';

-- ----------------------------
-- 公告表
-- ----------------------------
DROP TABLE IF EXISTS `notice`;
CREATE TABLE `notice` (
    `id`           BIGINT       NOT NULL COMMENT '公告ID',
    `title`        VARCHAR(128) NOT NULL COMMENT '标题',
    `content`      TEXT         NULL     COMMENT '内容',
    `publisher_id` BIGINT       NULL     COMMENT '发布人ID',
    `publisher`    VARCHAR(64)  NULL     COMMENT '发布人姓名',
    `top_flag`     BIGINT       NULL DEFAULT 0 COMMENT '是否置顶，0否 1是',
    `create_time`  DATETIME     NULL     COMMENT '发布时间',
    `update_time`  DATETIME     NULL     COMMENT '更新时间',
    `deleted`      BIGINT       NULL DEFAULT 0 COMMENT '逻辑删除标识',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB COMMENT = '公告表';

-- ----------------------------
-- 站内消息表
-- ----------------------------
DROP TABLE IF EXISTS `message`;
CREATE TABLE `message` (
    `id`          BIGINT       NOT NULL COMMENT '消息ID',
    `user_id`     BIGINT       NOT NULL COMMENT '接收用户ID',
    `title`       VARCHAR(128) NOT NULL COMMENT '标题',
    `content`     VARCHAR(1000) NULL    COMMENT '内容',
    `is_read`     BIGINT       NULL DEFAULT 0 COMMENT '是否已读，0否 1是',
    `create_time` DATETIME     NULL     COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_message_user_id` (`user_id`)
) ENGINE = InnoDB COMMENT = '站内消息表';

-- ----------------------------
-- 调停课申请表
-- type：1调课 2停课；status：0待审核 1通过 2拒绝
-- ----------------------------
DROP TABLE IF EXISTS `schedule_change`;
CREATE TABLE `schedule_change` (
    `id`              BIGINT       NOT NULL COMMENT '主键',
    `course_class_id` BIGINT       NOT NULL COMMENT '教学班ID',
    `teacher_id`      BIGINT       NOT NULL COMMENT '申请教师ID',
    `type`            BIGINT       NOT NULL COMMENT '类型：1调课 2停课',
    `origin_desc`     VARCHAR(255) NULL     COMMENT '原上课时间描述',
    `new_desc`        VARCHAR(255) NULL     COMMENT '调整后时间描述',
    `reason`          VARCHAR(500) NULL     COMMENT '原因',
    `status`          BIGINT       NOT NULL DEFAULT 0 COMMENT '状态：0待审核 1通过 2拒绝',
    `audit_remark`    VARCHAR(255) NULL     COMMENT '审核备注',
    `create_time`     DATETIME     NULL     COMMENT '创建时间',
    `update_time`     DATETIME     NULL     COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_change_cc` (`course_class_id`),
    KEY `idx_change_teacher` (`teacher_id`)
) ENGINE = InnoDB COMMENT = '调停课申请表';

-- =============================================================
-- 演示种子数据
-- =============================================================

-- 学生演示账号补充信息
UPDATE `user` SET `student_no` = '20230101', `major_id` = 2001, `clazz_id` = 3001, `grade` = '2023' WHERE `id` = 3;

-- 院系
INSERT INTO `department` (`id`, `dept_code`, `dept_name`, `intro`, `create_time`) VALUES
(1001, 'CS',   '计算机学院', '计算机科学与技术、软件工程等', NOW()),
(1002, 'IE',   '电子信息学院', '通信工程、电子信息工程等', NOW()),
(1003, 'SEM',  '经济管理学院', '会计学、工商管理等', NOW()),
(1004, 'FL',   '外国语学院', '英语、日语等', NOW());

-- 专业
INSERT INTO `major` (`id`, `major_code`, `major_name`, `dept_id`, `degree_type`, `duration`, `create_time`) VALUES
(2001, 'CS01', '计算机科学与技术', 1001, '工学', 4, NOW()),
(2002, 'CS02', '软件工程',         1001, '工学', 4, NOW()),
(2003, 'IE01', '通信工程',         1002, '工学', 4, NOW()),
(2004, 'SEM01','会计学',           1003, '管理学', 4, NOW()),
(2005, 'FL01', '英语',             1004, '文学', 4, NOW());

-- 班级
INSERT INTO `clazz` (`id`, `clazz_name`, `major_id`, `grade`, `create_time`) VALUES
(3001, '计算机2301', 2001, '2023', NOW()),
(3002, '软件2301',   2002, '2023', NOW()),
(3003, '通信2301',   2003, '2023', NOW()),
(3004, '会计2301',   2004, '2023', NOW()),
(3005, '英语2301',   2005, '2023', NOW());

-- 教室
INSERT INTO `classroom` (`id`, `room_name`, `building`, `capacity`, `room_type`, `create_time`) VALUES
(4001, '教一101',   '第一教学楼', 120, 0, NOW()),
(4002, '教二202',   '第二教学楼', 90,  0, NOW()),
(4003, '实验楼301', '实验楼',     60,  1, NOW()),
(4004, '图书馆报告厅', '图书馆',  200, 3, NOW());

-- 学期
INSERT INTO `semester` (`id`, `name`, `start_date`, `end_date`, `week_count`, `is_current`, `create_time`) VALUES
(9001, '2025-2026-1', '2025-09-01', '2026-01-18', 20, 1, NOW()),
(9002, '2025-2026-2', '2026-02-23', '2026-07-05', 20, 0, NOW());

-- 课程库
INSERT INTO `course` (`id`, `course_code`, `course_name`, `credit`, `hours`, `dept_id`, `course_type`, `description`, `create_time`) VALUES
(6001, 'MATH101', '高等数学',       4.0, 64, 1003, 0, '一元微积分与线性代数基础', NOW()),
(6002, 'CS201',   '数据结构',       3.5, 56, 1001, 0, '线性表、树、图及常用算法', NOW()),
(6003, 'CS301',   '操作系统',       3.5, 56, 1001, 0, '进程管理、内存管理、文件系统', NOW()),
(6004, 'GE101',   '大学英语',       2.0, 32, 1004, 2, '大学英语综合能力训练', NOW()),
(6005, 'CS401',   '人工智能导论',   2.0, 32, 1001, 1, '机器学习与深度学习入门', NOW()),
(6006, 'PE101',   '大学体育',       1.0, 32, 1003, 2, '球类与体能训练', NOW()),
(6007, 'CS302',   '计算机网络',     3.5, 56, 1001, 0, 'TCP/IP协议栈与网络编程', NOW());

-- 先修课
INSERT INTO `prerequisite` (`id`, `course_id`, `pre_course_id`) VALUES
(1, 6003, 6002),
(2, 6007, 6002);

-- 教学班（teacher_id=2 为种子教师账号）
INSERT INTO `course_class` (`id`, `class_code`, `course_id`, `semester_id`, `teacher_id`, `classroom_id`, `capacity`, `selected_count`, `week_start`, `week_end`, `exam_type`, `status`, `create_time`) VALUES
(7001, 'CS201-01', 6002, 9001, 2, 4001, 80,  1, 1, 16, '考试', 1, NOW()),
(7002, 'CS201-02', 6002, 9001, 2, 4002, 60,  0, 1, 16, '考试', 1, NOW()),
(7003, 'CS301-01', 6003, 9001, 2, 4003, 50,  0, 1, 16, '考试', 1, NOW()),
(7004, 'GE101-01', 6004, 9001, 2, 4004, 100, 0, 1, 16, '考查', 1, NOW()),
(7005, 'CS401-01', 6005, 9001, 2, 4002, 40,  0, 1, 16, '考查', 1, NOW());

-- 排课时间
INSERT INTO `class_schedule` (`id`, `course_class_id`, `day_of_week`, `start_section`, `end_section`, `classroom_id`) VALUES
(1, 7001, 1, 1, 2, 4001),
(2, 7001, 3, 3, 4, 4001),
(3, 7002, 2, 1, 2, 4002),
(4, 7002, 4, 3, 4, 4002),
(5, 7003, 3, 1, 2, 4003),
(6, 7003, 5, 1, 2, 4003),
(7, 7004, 1, 3, 4, 4004),
(8, 7005, 4, 1, 2, 4002);

-- 选课轮次（预选已结束，补选进行中，便于演示）
INSERT INTO `selection_round` (`id`, `semester_id`, `name`, `round_type`, `start_time`, `end_time`, `max_credit`, `max_course_count`, `lottery_done`, `status`, `create_time`) VALUES
(9101, 9001, '第一轮预选（志愿抽签）', 1, DATE_SUB(NOW(), INTERVAL 7 DAY), DATE_SUB(NOW(), INTERVAL 1 DAY), 30.0, 8, 0, 2, NOW()),
(9102, 9001, '第二轮补选（先到先得）', 2, DATE_SUB(NOW(), INTERVAL 1 HOUR), DATE_ADD(NOW(), INTERVAL 7 DAY), 30.0, 8, 0, 1, NOW());

-- 学生已有选课记录（便于演示课表/成绩/评教）
INSERT INTO `selection_record` (`id`, `student_id`, `course_class_id`, `course_id`, `semester_id`, `round_id`, `type`, `status`, `create_time`) VALUES
(1, 3, 7001, 6002, 9001, 9102, 2, 1, NOW());

-- 培养方案
INSERT INTO `training_plan` (`id`, `plan_name`, `major_id`, `grade`, `total_credit`, `create_time`) VALUES
(8101, '计算机科学与技术2023级培养方案', 2001, '2023', 160.0, NOW());

INSERT INTO `plan_course` (`id`, `plan_id`, `course_id`, `course_type`, `suggest_term`) VALUES
(1, 8101, 6001, 0, 1),
(2, 8101, 6002, 0, 3),
(3, 8101, 6003, 0, 5),
(4, 8101, 6004, 2, 1),
(5, 8101, 6005, 1, 5),
(6, 8101, 6007, 0, 5),
(7, 8101, 6006, 2, 2);

-- 公告
INSERT INTO `notice` (`id`, `title`, `content`, `publisher_id`, `publisher`, `top_flag`, `create_time`) VALUES
(1, '2025-2026-1学期补选通知', '第二轮补选（先到先得）现已开始，请各位同学在轮次结束前完成补选，注意查看培养方案学分要求。', 1, '系统管理员', 1, NOW()),
(2, '教务处关于期末考核安排的通知', '本学期期末考试将于第17-18周进行，请各位同学合理安排复习时间。', 1, '系统管理员', 0, NOW());

-- 消息
INSERT INTO `message` (`id`, `user_id`, `title`, `content`, `is_read`, `create_time`) VALUES
(1, 3, '选课成功提醒', '您已成功选修《数据结构 CS201-01》，上课时间：周一1-2节、周三3-4节。', 0, NOW());
