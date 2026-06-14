-- 系统公告表增加目标角色和目标用户字段
ALTER TABLE `systemnotice` ADD COLUMN IF NOT EXISTS `target_role` VARCHAR(50) DEFAULT 'all' COMMENT '目标角色: counselor/academic_affairs/student/all';
ALTER TABLE `systemnotice` ADD COLUMN IF NOT EXISTS `target_user_id` VARCHAR(50) DEFAULT NULL COMMENT '目标用户ID(学号), 为空则发给该角色所有人';
ALTER TABLE `systemnotice` ADD COLUMN IF NOT EXISTS `is_read` TINYINT(1) DEFAULT 0 COMMENT '是否已读: 0未读/1已读';
