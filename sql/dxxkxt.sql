-- =============================================================
-- 大学选课系统（dxxkxt）建库初始化脚本
-- 环境：MySQL 8.x，字符集 utf8mb4
-- 默认账号密码均为：123456（BCrypt 加密存储）
--   admin    管理员
--   teacher  教师
--   student  学生
-- =============================================================

CREATE DATABASE IF NOT EXISTS dxxkxt DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE dxxkxt;

-- ----------------------------
-- 用户类型表
-- ----------------------------
DROP TABLE IF EXISTS `user_type`;
CREATE TABLE `user_type` (
    `type_dm`   BIGINT       NOT NULL COMMENT '类型代码',
    `id`        BIGINT       NULL     COMMENT 'ID',
    `type_name` VARCHAR(50)  NULL     COMMENT '类型名称',
    PRIMARY KEY (`type_dm`)
) ENGINE = InnoDB COMMENT = '用户类型表';

INSERT INTO `user_type` (`type_dm`, `id`, `type_name`) VALUES
(1, 1, '学生'),
(2, 2, '教师'),
(3, 3, '管理员');

-- ----------------------------
-- 用户表
-- ----------------------------
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user` (
    `id`             BIGINT       NOT NULL COMMENT '用户ID（雪花）',
    `username`       VARCHAR(64)  NOT NULL COMMENT '用户名',
    `name`           VARCHAR(64)  NULL     COMMENT '姓名',
    `password`       VARCHAR(128) NOT NULL COMMENT '密码（BCrypt）',
    `sex`            BIGINT       NULL     COMMENT '性别：0女 1男 2未知',
    `phone`          VARCHAR(20)  NULL     COMMENT '手机号',
    `address`        VARCHAR(255) NULL     COMMENT '地址',
    `email`          VARCHAR(128) NULL     COMMENT '邮箱',
    `presentation`   VARCHAR(500) NULL     COMMENT '个人介绍',
    `last_login_time` DATETIME    NULL     COMMENT '最后登录时间',
    `create_time`    DATETIME     NULL     COMMENT '创建时间',
    `update_time`    DATETIME     NULL     COMMENT '更新时间',
    `disable`        BIGINT       NULL DEFAULT 0 COMMENT '是否禁用，0为否，1为是',
    `user_type_dm`   BIGINT       NULL     COMMENT '用户类型代码',
    `user_type_name` VARCHAR(50)  NULL     COMMENT '用户类型名称',
    `user_pic`       VARCHAR(255) NULL     COMMENT '用户头像',
    `birthday`       VARCHAR(20)  NULL     COMMENT '生日',
    `deleted`        BIGINT       NULL DEFAULT 0 COMMENT '逻辑删除标识，0未删除，1已删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_username` (`username`)
) ENGINE = InnoDB COMMENT = '用户表';

-- ----------------------------
-- 角色表
-- ----------------------------
DROP TABLE IF EXISTS `role`;
CREATE TABLE `role` (
    `id`        BIGINT      NOT NULL AUTO_INCREMENT COMMENT '角色ID',
    `role_name` VARCHAR(50) NULL COMMENT '角色名称',
    `role_key`  VARCHAR(50) NULL COMMENT '角色标识',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB COMMENT = '角色表';

INSERT INTO `role` (`id`, `role_name`, `role_key`) VALUES
(1, '学生', 'student'),
(2, '教师', 'teacher'),
(3, '管理员', 'admin');

-- ----------------------------
-- 用户角色关联表
-- ----------------------------
DROP TABLE IF EXISTS `user_role`;
CREATE TABLE `user_role` (
    `id`      BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `role_id` BIGINT NOT NULL COMMENT '角色ID',
    PRIMARY KEY (`id`),
    KEY `idx_user_role_user_id` (`user_id`)
) ENGINE = InnoDB COMMENT = '用户角色关联表';

-- ----------------------------
-- 事件日志表
-- ----------------------------
DROP TABLE IF EXISTS `event_log`;
CREATE TABLE `event_log` (
    `id`              BIGINT       NOT NULL COMMENT '日志ID（雪花）',
    `user_id`         BIGINT       NULL     COMMENT '用户id',
    `username`        VARCHAR(64)  NULL     COMMENT '用户名',
    `type`            VARCHAR(32)  NULL     COMMENT '类型',
    `user_type_dm`    BIGINT       NULL     COMMENT '用户类型代码',
    `user_type_name`  VARCHAR(50)  NULL     COMMENT '用户类型名称',
    `time`            DATETIME     NULL     COMMENT '时间',
    `event`           VARCHAR(1000) NULL    COMMENT '事件内容',
    `rate`            VARCHAR(20)  NULL     COMMENT '级别',
    PRIMARY KEY (`id`),
    KEY `idx_event_log_user_id` (`user_id`)
) ENGINE = InnoDB COMMENT = '系统事件日志表';

-- ----------------------------
-- 操作日志表
-- ----------------------------
DROP TABLE IF EXISTS `system_log`;
CREATE TABLE `system_log` (
    `id`             BIGINT        NOT NULL COMMENT '日志主键（雪花）',
    `user_id`        BIGINT        NULL     COMMENT '用户id',
    `username`       VARCHAR(64)   NULL     COMMENT '用户名',
    `user_type_dm`   BIGINT        NULL     COMMENT '用户级别',
    `title`          VARCHAR(100)  NULL     COMMENT '操作模块',
    `business_type`  INT           NULL     COMMENT '业务类型',
    `method`         VARCHAR(255)  NULL     COMMENT '请求方法',
    `request_method` VARCHAR(20)   NULL     COMMENT '请求方式',
    `operator_type`  INT           NULL     COMMENT '操作类别（0其它 1后台用户 2手机端用户）',
    `url`            VARCHAR(255)  NULL     COMMENT '请求url',
    `ip`             VARCHAR(64)   NULL     COMMENT '操作地址',
    `location`       VARCHAR(255)  NULL     COMMENT '操作地点',
    `param`          TEXT          NULL     COMMENT '请求参数',
    `json_result`    TEXT          NULL     COMMENT '返回参数',
    `status`         INT           NULL     COMMENT '操作状态（0正常 1异常）',
    `error_msg`      VARCHAR(1000) NULL     COMMENT '错误消息',
    `time`           DATETIME      NULL     COMMENT '操作时间',
    `cost_time`      BIGINT        NULL     COMMENT '消耗时间（毫秒）',
    `rate`           VARCHAR(20)   NULL     COMMENT '日志级别',
    PRIMARY KEY (`id`),
    KEY `idx_system_log_user_id` (`user_id`)
) ENGINE = InnoDB COMMENT = '操作日志记录表';

-- ----------------------------
-- 初始账号（密码均为 123456）
-- ----------------------------
INSERT INTO `user` (`id`, `username`, `name`, `password`, `sex`, `disable`, `user_type_dm`, `user_type_name`, `create_time`, `deleted`) VALUES
(1, 'admin', '系统管理员', '$2a$10$E/rO0Scen.t.ZbzPOHHvP.jUsr2pR78IrCirPwllLK2ABXuIJ66Ty', 1, 0, 3, '管理员', NOW(), 0),
(2, 'teacher', '张老师', '$2a$10$E/rO0Scen.t.ZbzPOHHvP.jUsr2pR78IrCirPwllLK2ABXuIJ66Ty', 1, 0, 2, '教师', NOW(), 0),
(3, 'student', '李同学', '$2a$10$E/rO0Scen.t.ZbzPOHHvP.jUsr2pR78IrCirPwllLK2ABXuIJ66Ty', 1, 0, 1, '学生', NOW(), 0);

INSERT INTO `user_role` (`user_id`, `role_id`) VALUES
(1, 3),
(2, 2),
(3, 1);
