-- MySQL 8.0 兼容的迁移脚本（替代原 migrate_systemnotice.sql 中的 IF NOT EXISTS）
-- 系统公告表增加目标角色、目标用户、已读字段

DELIMITER //

CREATE PROCEDURE IF NOT EXISTS safe_add_columns()
BEGIN
    DECLARE col_count INT;

    -- 添加 target_role 列
    SELECT COUNT(*) INTO col_count
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = 'springboot3w7p13w26'
      AND TABLE_NAME = 'systemnotice'
      AND COLUMN_NAME = 'target_role';

    IF col_count = 0 THEN
        ALTER TABLE `systemnotice`
            ADD COLUMN `target_role` VARCHAR(50) DEFAULT 'all'
            COMMENT '目标角色: counselor/academic_affairs/student/all';
    END IF;

    -- 添加 target_user_id 列
    SELECT COUNT(*) INTO col_count
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = 'springboot3w7p13w26'
      AND TABLE_NAME = 'systemnotice'
      AND COLUMN_NAME = 'target_user_id';

    IF col_count = 0 THEN
        ALTER TABLE `systemnotice`
            ADD COLUMN `target_user_id` VARCHAR(50) DEFAULT NULL
            COMMENT '目标用户ID(学号)';
    END IF;

    -- 添加 is_read 列
    SELECT COUNT(*) INTO col_count
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = 'springboot3w7p13w26'
      AND TABLE_NAME = 'systemnotice'
      AND COLUMN_NAME = 'is_read';

    IF col_count = 0 THEN
        ALTER TABLE `systemnotice`
            ADD COLUMN `is_read` TINYINT(1) DEFAULT 0
            COMMENT '是否已读: 0未读/1已读';
    END IF;

END //

DELIMITER ;

CALL safe_add_columns();
DROP PROCEDURE IF EXISTS safe_add_columns;
