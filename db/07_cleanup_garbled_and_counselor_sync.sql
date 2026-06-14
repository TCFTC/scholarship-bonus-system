-- ============================================
-- 数据清理：乱码院系 + 辅导员姓名与 counselor 表对齐
-- 在 springboot3w7p13w26 库执行（可重复执行，已做存在性判断）
-- ============================================

SET NAMES utf8mb4;

-- ---------- 1. 院系表字段与实体对齐（department） ----------
SET @db = DATABASE();

SET @has_dept_col = (
    SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'department_info' AND COLUMN_NAME = 'department'
);
SET @has_dept_name_col = (
    SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'department_info' AND COLUMN_NAME = 'department_name'
);

SET @sql_norm_dept = IF(
    @has_dept_name_col > 0 AND @has_dept_col = 0,
    'ALTER TABLE `department_info` CHANGE COLUMN `department_name` `department` varchar(100) NOT NULL COMMENT ''院系''',
    IF(
        @has_dept_name_col > 0 AND @has_dept_col > 0,
        'UPDATE `department_info` SET `department` = `department_name` WHERE (`department` IS NULL OR `department` = '''') AND `department_name` IS NOT NULL',
        'SELECT 1'
    )
);
PREPARE stmt FROM @sql_norm_dept;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- ---------- 2. 识别乱码（UTF-8 被误读后的典型字符） ----------
-- 例：信息与通信工程学院 -> 淇℃伅涓庨?淇″伐绋嬪?闄

-- 2.1 删除院系表乱码记录
DELETE FROM `department_info`
WHERE (
    IFNULL(`department`, '') REGEXP '[淇¢℃‰″闄]'
    OR IFNULL(`department`, '') LIKE '%?%'
);

-- 2.2 将业务表中的乱码院系名修正为标准名称
UPDATE `student`
SET `department` = '信息与通信工程学院'
WHERE `department` REGEXP '[淇¢℃‰″闄]' OR `department` LIKE '%?%';

UPDATE `exam_score` e
INNER JOIN `counselor` c ON e.`counselor_account` = c.`counselor_account`
SET e.`department` = c.`department`
WHERE e.`department` REGEXP '[淇¢℃‰″闄]' OR e.`department` LIKE '%?%';

UPDATE `comprehensive_ranking` r
INNER JOIN `counselor` c ON r.`counselor_account` = c.`counselor_account`
SET r.`department` = c.`department`
WHERE r.`department` REGEXP '[淇¢℃‰″闄]' OR r.`department` LIKE '%?%';

UPDATE `counselor`
SET `department` = '信息与通信工程学院'
WHERE `department` REGEXP '[淇¢℃‰″闄]' OR `department` LIKE '%?%';

-- ---------- 3. 辅导员姓名：以 counselor 表为准同步 ----------
UPDATE `exam_score` e
INNER JOIN `counselor` c ON e.`counselor_account` = c.`counselor_account`
SET e.`counselor_name` = c.`counselor_name`
WHERE e.`counselor_account` IS NOT NULL AND e.`counselor_account` <> '';

UPDATE `comprehensive_ranking` r
INNER JOIN `counselor` c ON r.`counselor_account` = c.`counselor_account`
SET r.`counselor_name` = c.`counselor_name`
WHERE r.`counselor_account` IS NOT NULL AND r.`counselor_account` <> '';

UPDATE `review_vote` v
INNER JOIN `counselor` c ON v.`counselor_account` = c.`counselor_account`
SET v.`counselor_name` = c.`counselor_name`
WHERE v.`counselor_account` IS NOT NULL AND v.`counselor_account` <> '';

UPDATE `class_announcement` a
INNER JOIN `counselor` c ON a.`counselor_account` = c.`counselor_account`
SET a.`counselor_name` = c.`counselor_name`
WHERE a.`counselor_account` IS NOT NULL AND a.`counselor_account` <> '';

UPDATE `evaluation_result` er
INNER JOIN `counselor` c ON er.`counselor_account` = c.`counselor_account`
SET er.`counselor_name` = c.`counselor_name`
WHERE er.`counselor_account` IS NOT NULL AND er.`counselor_account` <> '';

-- 无效辅导账号清空，避免脏关联
UPDATE `exam_score` SET `counselor_account` = NULL, `counselor_name` = NULL
WHERE `counselor_account` IS NOT NULL AND `counselor_account` <> ''
  AND `counselor_account` NOT IN (SELECT `counselor_account` FROM `counselor`);

UPDATE `comprehensive_ranking` SET `counselor_account` = NULL, `counselor_name` = NULL
WHERE `counselor_account` IS NOT NULL AND `counselor_account` <> ''
  AND `counselor_account` NOT IN (SELECT `counselor_account` FROM `counselor`);

-- ---------- 4. 外键：counselor_account -> counselor(counselor_account) ----------
-- 若 migrate_fix_schema.sql 已执行可跳过；此处仅在没有 FK 时添加

SET @fk_exam = (
    SELECT COUNT(*) FROM information_schema.TABLE_CONSTRAINTS
    WHERE CONSTRAINT_SCHEMA = @db AND TABLE_NAME = 'exam_score'
      AND CONSTRAINT_NAME = 'fk_exam_score_counselor' AND CONSTRAINT_TYPE = 'FOREIGN KEY'
);
SET @sql_fk_exam = IF(
    @fk_exam = 0,
    'ALTER TABLE `exam_score` ADD CONSTRAINT `fk_exam_score_counselor` FOREIGN KEY (`counselor_account`) REFERENCES `counselor` (`counselor_account`) ON DELETE SET NULL ON UPDATE CASCADE',
    'SELECT 1'
);
PREPARE stmt FROM @sql_fk_exam;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @fk_rank = (
    SELECT COUNT(*) FROM information_schema.TABLE_CONSTRAINTS
    WHERE CONSTRAINT_SCHEMA = @db AND TABLE_NAME = 'comprehensive_ranking'
      AND CONSTRAINT_NAME = 'fk_ranking_counselor' AND CONSTRAINT_TYPE = 'FOREIGN KEY'
);
SET @sql_fk_rank = IF(
    @fk_rank = 0,
    'ALTER TABLE `comprehensive_ranking` ADD CONSTRAINT `fk_ranking_counselor` FOREIGN KEY (`counselor_account`) REFERENCES `counselor` (`counselor_account`) ON DELETE SET NULL ON UPDATE CASCADE',
    'SELECT 1'
);
PREPARE stmt FROM @sql_fk_rank;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- ---------- 5. 触发器：修改辅导员姓名时级联更新业务表（可选） ----------
DROP TRIGGER IF EXISTS `tr_counselor_name_sync_update`;

DELIMITER //
CREATE TRIGGER `tr_counselor_name_sync_update`
AFTER UPDATE ON `counselor`
FOR EACH ROW
BEGIN
    IF NEW.counselor_name <> OLD.counselor_name OR NEW.counselor_account <> OLD.counselor_account THEN
        UPDATE `exam_score` SET `counselor_name` = NEW.counselor_name
        WHERE `counselor_account` = NEW.counselor_account;
        UPDATE `comprehensive_ranking` SET `counselor_name` = NEW.counselor_name
        WHERE `counselor_account` = NEW.counselor_account;
        UPDATE `review_vote` SET `counselor_name` = NEW.counselor_name
        WHERE `counselor_account` = NEW.counselor_account;
        UPDATE `class_announcement` SET `counselor_name` = NEW.counselor_name
        WHERE `counselor_account` = NEW.counselor_account;
        UPDATE `evaluation_result` SET `counselor_name` = NEW.counselor_name
        WHERE `counselor_account` = NEW.counselor_account;
    END IF;
END//
DELIMITER ;

SELECT 'cleanup_garbled_and_counselor_sync done' AS status;
