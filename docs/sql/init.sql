-- ========================================
-- 在线教育直播互动平台 数据库初始化脚本
-- ========================================

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ========================================
-- 用户服务数据库
-- ========================================
CREATE DATABASE IF NOT EXISTS edu_user DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE edu_user;

CREATE TABLE IF NOT EXISTS `user` (
    `id`          BIGINT       NOT NULL COMMENT '主键ID',
    `username`    VARCHAR(50)  NOT NULL COMMENT '用户名',
    `password`    VARCHAR(100) NOT NULL COMMENT '密码(BCrypt加密)',
    `nickname`    VARCHAR(50)  DEFAULT NULL COMMENT '昵称',
    `phone`       VARCHAR(20)  DEFAULT NULL COMMENT '手机号',
    `email`       VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
    `avatar`      VARCHAR(500) DEFAULT NULL COMMENT '头像URL',
    `bio`         VARCHAR(500) DEFAULT NULL COMMENT '个人简介',
    `status`      TINYINT      NOT NULL DEFAULT 1 COMMENT '状态:0-禁用 1-正常',
    `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted`     TINYINT      NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`),
    UNIQUE KEY `uk_phone` (`phone`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

CREATE TABLE IF NOT EXISTS `role` (
    `id`          BIGINT      NOT NULL COMMENT '主键ID',
    `role_code`   VARCHAR(30) NOT NULL COMMENT '角色编码',
    `role_name`   VARCHAR(50) NOT NULL COMMENT '角色名称',
    `description` VARCHAR(200) DEFAULT NULL,
    `create_time` DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted`     TINYINT     NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_role_code` (`role_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色表';

CREATE TABLE IF NOT EXISTS `user_role` (
    `id`      BIGINT NOT NULL COMMENT '主键ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `role_id` BIGINT NOT NULL COMMENT '角色ID',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户角色关联表';

-- 初始化角色数据
INSERT IGNORE INTO `role` (`id`, `role_code`, `role_name`, `description`) VALUES
(1, 'STUDENT',  '学生', '平台学习者'),
(2, 'TEACHER',  '教师', '课程讲师'),
(3, 'ADMIN',    '管理员', '平台管理者');

-- 初始化管理员账号 (密码: admin123456 BCrypt加密)
INSERT IGNORE INTO `user` (`id`, `username`, `password`, `nickname`, `status`) VALUES
(1, 'admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '管理员', 1);

INSERT IGNORE INTO `user_role` (`id`, `user_id`, `role_id`) VALUES (1, 1, 3);


-- ========================================
-- 直播服务数据库
-- ========================================
CREATE DATABASE IF NOT EXISTS edu_live DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE edu_live;

CREATE TABLE IF NOT EXISTS `live_room` (
    `id`               BIGINT       NOT NULL COMMENT '主键ID',
    `title`            VARCHAR(200) NOT NULL COMMENT '直播间标题',
    `description`      TEXT         DEFAULT NULL COMMENT '直播间简介',
    `cover_url`        VARCHAR(500) DEFAULT NULL COMMENT '封面URL',
    `teacher_id`       BIGINT       NOT NULL COMMENT '教师ID',
    `teacher_name`     VARCHAR(50)  NOT NULL COMMENT '教师姓名',
    `status`           TINYINT      NOT NULL DEFAULT 0 COMMENT '状态:0-未开始 1-直播中 2-已结束',
    `stream_key`       VARCHAR(100) DEFAULT NULL COMMENT '推流密钥',
    `push_url`         VARCHAR(500) DEFAULT NULL COMMENT '推流地址',
    `pull_url`         VARCHAR(500) DEFAULT NULL COMMENT '拉流地址',
    `scheduled_time`   DATETIME     DEFAULT NULL COMMENT '预定直播时间',
    `start_time`       DATETIME     DEFAULT NULL COMMENT '实际开始时间',
    `end_time`         DATETIME     DEFAULT NULL COMMENT '结束时间',
    `viewer_count`     INT          NOT NULL DEFAULT 0 COMMENT '当前在线人数',
    `max_viewer_count` INT          NOT NULL DEFAULT 0 COMMENT '最高在线人数',
    `category_id`      VARCHAR(50)  DEFAULT NULL COMMENT '分类ID',
    `create_time`      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time`      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted`          TINYINT      NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    KEY `idx_teacher_id` (`teacher_id`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='直播间表';

CREATE TABLE IF NOT EXISTS `live_replay` (
    `id`           BIGINT       NOT NULL COMMENT '主键ID',
    `room_id`      BIGINT       NOT NULL COMMENT '直播间ID',
    `title`        VARCHAR(200) NOT NULL COMMENT '回放标题',
    `video_url`    VARCHAR(500) NOT NULL COMMENT '视频URL',
    `duration`     BIGINT       DEFAULT 0 COMMENT '时长（秒）',
    `file_size`    BIGINT       DEFAULT 0 COMMENT '文件大小（字节）',
    `view_count`   INT          NOT NULL DEFAULT 0 COMMENT '播放次数',
    `create_time`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted`      TINYINT      NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    KEY `idx_room_id` (`room_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='直播回放表';


-- ========================================
-- 互动服务数据库
-- ========================================
CREATE DATABASE IF NOT EXISTS edu_interactive DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE edu_interactive;

CREATE TABLE IF NOT EXISTS `chat_message` (
    `id`          BIGINT       NOT NULL COMMENT '主键ID',
    `room_id`     BIGINT       NOT NULL COMMENT '直播间ID',
    `user_id`     BIGINT       NOT NULL COMMENT '用户ID',
    `username`    VARCHAR(50)  NOT NULL COMMENT '用户名',
    `avatar`      VARCHAR(500) DEFAULT NULL COMMENT '头像',
    `content`     VARCHAR(500) NOT NULL COMMENT '消息内容',
    `type`        TINYINT      NOT NULL DEFAULT 0 COMMENT '类型:0-文字 1-表情 2-图片 3-系统',
    `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted`     TINYINT      NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    KEY `idx_room_id` (`room_id`),
    KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='聊天消息表';

CREATE TABLE IF NOT EXISTS `quiz` (
    `id`                BIGINT       NOT NULL COMMENT '主键ID',
    `room_id`           BIGINT       NOT NULL COMMENT '直播间ID',
    `teacher_id`        BIGINT       NOT NULL COMMENT '教师ID',
    `title`             VARCHAR(200) NOT NULL COMMENT '答题标题',
    `status`            TINYINT      NOT NULL DEFAULT 0 COMMENT '状态:0-未开始 1-进行中 2-已结束',
    `duration`          INT          DEFAULT 60 COMMENT '答题时限（秒）',
    `participant_count` INT          NOT NULL DEFAULT 0 COMMENT '参与人数',
    `create_time`       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time`       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted`           TINYINT      NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    KEY `idx_room_id` (`room_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='答题活动表';

CREATE TABLE IF NOT EXISTS `quiz_question` (
    `id`             BIGINT       NOT NULL COMMENT '主键ID',
    `quiz_id`        BIGINT       NOT NULL COMMENT '答题ID',
    `content`        VARCHAR(500) NOT NULL COMMENT '题目内容',
    `type`           TINYINT      NOT NULL DEFAULT 0 COMMENT '类型:0-单选 1-多选 2-判断',
    `options`        JSON         DEFAULT NULL COMMENT '选项(JSON数组)',
    `correct_answer` VARCHAR(50)  NOT NULL COMMENT '正确答案',
    `sort_order`     INT          NOT NULL DEFAULT 1 COMMENT '排序',
    `create_time`    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time`    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted`        TINYINT      NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    KEY `idx_quiz_id` (`quiz_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='答题题目表';

CREATE TABLE IF NOT EXISTS `quiz_answer` (
    `id`          BIGINT      NOT NULL COMMENT '主键ID',
    `quiz_id`     BIGINT      NOT NULL COMMENT '答题ID',
    `question_id` BIGINT      NOT NULL COMMENT '题目ID',
    `user_id`     BIGINT      NOT NULL COMMENT '用户ID',
    `username`    VARCHAR(50) NOT NULL COMMENT '用户名',
    `answer`      VARCHAR(50) NOT NULL COMMENT '提交答案',
    `correct`     TINYINT(1)  NOT NULL DEFAULT 0 COMMENT '是否正确',
    `create_time` DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted`     TINYINT     NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    KEY `idx_quiz_user` (`quiz_id`, `user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='答题记录表';

CREATE TABLE IF NOT EXISTS `mic_request` (
    `id`          BIGINT      NOT NULL COMMENT '主键ID',
    `room_id`     BIGINT      NOT NULL COMMENT '直播间ID',
    `user_id`     BIGINT      NOT NULL COMMENT '用户ID',
    `username`    VARCHAR(50) NOT NULL COMMENT '用户名',
    `status`      TINYINT     NOT NULL DEFAULT 0 COMMENT '状态:0-待审批 1-同意 2-拒绝 3-结束',
    `create_time` DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted`     TINYINT     NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    KEY `idx_room_id` (`room_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='连麦请求表';

CREATE TABLE IF NOT EXISTS `discussion_group` (
    `id`              BIGINT       NOT NULL COMMENT '主键ID',
    `room_id`         BIGINT       NOT NULL COMMENT '直播间ID',
    `group_name`      VARCHAR(100) NOT NULL COMMENT '讨论组名称',
    `creator_id`      BIGINT       NOT NULL COMMENT '创建者ID',
    `max_members`     INT          NOT NULL DEFAULT 10,
    `current_members` INT          NOT NULL DEFAULT 0,
    `status`          TINYINT      NOT NULL DEFAULT 0 COMMENT '状态:0-进行中 1-已结束',
    `create_time`     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time`     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted`         TINYINT      NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    KEY `idx_room_id` (`room_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='讨论组表';


-- ========================================
-- 资源服务数据库
-- ========================================
CREATE DATABASE IF NOT EXISTS edu_resource DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE edu_resource;

CREATE TABLE IF NOT EXISTS `resource_category` (
    `id`          BIGINT      NOT NULL COMMENT '主键ID',
    `name`        VARCHAR(50) NOT NULL COMMENT '分类名称',
    `parent_id`   BIGINT      DEFAULT 0 COMMENT '父分类ID',
    `sort_order`  INT         NOT NULL DEFAULT 0,
    `create_time` DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted`     TINYINT     NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='资源分类表';

CREATE TABLE IF NOT EXISTS `resource` (
    `id`             BIGINT       NOT NULL COMMENT '主键ID',
    `title`          VARCHAR(200) NOT NULL COMMENT '资源标题',
    `description`    TEXT         DEFAULT NULL COMMENT '资源描述',
    `file_url`       VARCHAR(500) NOT NULL COMMENT '文件URL',
    `file_name`      VARCHAR(200) NOT NULL COMMENT '原始文件名',
    `file_size`      BIGINT       NOT NULL DEFAULT 0 COMMENT '文件大小（字节）',
    `file_type`      VARCHAR(20)  NOT NULL COMMENT '文件类型: pdf/ppt/doc/mp4/jpg/png',
    `uploader_id`    BIGINT       NOT NULL COMMENT '上传者ID',
    `uploader_name`  VARCHAR(50)  NOT NULL COMMENT '上传者姓名',
    `category_id`    BIGINT       DEFAULT NULL COMMENT '分类ID',
    `download_count` INT          NOT NULL DEFAULT 0 COMMENT '下载次数',
    `view_count`     INT          NOT NULL DEFAULT 0 COMMENT '浏览次数',
    `status`         TINYINT      NOT NULL DEFAULT 1 COMMENT '状态:0-待审核 1-已通过 2-已拒绝',
    `create_time`    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time`    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted`        TINYINT      NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    KEY `idx_uploader_id` (`uploader_id`),
    KEY `idx_category_id` (`category_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='资源表';

CREATE TABLE IF NOT EXISTS `user_behavior` (
    `id`            BIGINT   NOT NULL COMMENT '主键ID',
    `user_id`       BIGINT   NOT NULL COMMENT '用户ID',
    `resource_id`   BIGINT   NOT NULL COMMENT '资源ID',
    `behavior_type` TINYINT  NOT NULL DEFAULT 0 COMMENT '行为类型:0-浏览 1-下载 2-收藏',
    `score`         INT      NOT NULL DEFAULT 1 COMMENT '行为评分',
    `create_time`   DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time`   DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted`       TINYINT  NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    KEY `idx_user_resource` (`user_id`, `resource_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户行为记录表';

-- 初始化资源分类
INSERT IGNORE INTO `resource_category` (`id`, `name`, `parent_id`, `sort_order`) VALUES
(1, '课程课件', 0, 1),
(2, '教学视频', 0, 2),
(3, '练习资料', 0, 3),
(4, '参考文献', 0, 4);


-- ========================================
-- 数据分析服务数据库
-- ========================================
CREATE DATABASE IF NOT EXISTS edu_analytics DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE edu_analytics;

CREATE TABLE IF NOT EXISTS `learning_record` (
    `id`                   BIGINT   NOT NULL COMMENT '主键ID',
    `user_id`              BIGINT   NOT NULL COMMENT '用户ID',
    `room_id`              BIGINT   NOT NULL COMMENT '直播间ID',
    `watch_duration`       BIGINT   NOT NULL DEFAULT 0 COMMENT '观看时长（秒）',
    `interaction_count`    INT      NOT NULL DEFAULT 0 COMMENT '互动次数',
    `quiz_count`           INT      NOT NULL DEFAULT 0 COMMENT '参与答题次数',
    `quiz_correct_count`   INT      NOT NULL DEFAULT 0 COMMENT '答题正确次数',
    `type`                 TINYINT  NOT NULL DEFAULT 0 COMMENT '类型:0-直播 1-回放',
    `create_time`          DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time`          DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted`              TINYINT  NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_room_id` (`room_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学习记录表';


-- ========================================
-- 通知服务数据库
-- ========================================
CREATE DATABASE IF NOT EXISTS edu_notification DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE edu_notification;

CREATE TABLE IF NOT EXISTS `notification` (
    `id`          BIGINT       NOT NULL COMMENT '主键ID',
    `user_id`     BIGINT       DEFAULT NULL COMMENT '接收者ID，NULL表示全体',
    `title`       VARCHAR(200) NOT NULL COMMENT '通知标题',
    `content`     TEXT         DEFAULT NULL COMMENT '通知内容',
    `type`        TINYINT      NOT NULL DEFAULT 0 COMMENT '类型:0-系统公告 1-直播提醒 2-互动通知 3-审核结果',
    `is_read`     TINYINT      NOT NULL DEFAULT 0 COMMENT '是否已读:0-未读 1-已读',
    `related_id`  BIGINT       DEFAULT NULL COMMENT '关联业务ID',
    `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted`     TINYINT      NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_is_read` (`is_read`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='通知表';

SET FOREIGN_KEY_CHECKS = 1;
