-- Docker 初始化：将旧列名/缺列安全对齐到当前实体（可重复执行）
USE `springboot3w7p13w26`;

-- department_info: department_name -> department
SET @has_old := (
  SELECT COUNT(*) FROM information_schema.COLUMNS
  WHERE TABLE_SCHEMA = 'springboot3w7p13w26' AND TABLE_NAME = 'department_info' AND COLUMN_NAME = 'department_name'
);
SET @sql := IF(@has_old > 0,
  'ALTER TABLE `department_info` CHANGE COLUMN `department_name` `department` varchar(100) NOT NULL COMMENT ''院系名称''',
  'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- bonus_distribution: 银行卡字段
SET @c := (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA='springboot3w7p13w26' AND TABLE_NAME='bonus_distribution' AND COLUMN_NAME='bank_card_no');
SET @sql := IF(@c=0, 'ALTER TABLE `bonus_distribution` ADD COLUMN `bank_card_no` varchar(50) DEFAULT NULL COMMENT ''银行卡号''', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @c := (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA='springboot3w7p13w26' AND TABLE_NAME='bonus_distribution' AND COLUMN_NAME='bank_name');
SET @sql := IF(@c=0, 'ALTER TABLE `bonus_distribution` ADD COLUMN `bank_name` varchar(100) DEFAULT NULL COMMENT ''开户银行''', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @c := (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA='springboot3w7p13w26' AND TABLE_NAME='bonus_distribution' AND COLUMN_NAME='card_holder_name');
SET @sql := IF(@c=0, 'ALTER TABLE `bonus_distribution` ADD COLUMN `card_holder_name` varchar(50) DEFAULT NULL COMMENT ''持卡人姓名''', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- review_vote: 教务审核与投票状态（与 migrate_review_vote_*.sql 互补）
SET @c := (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA='springboot3w7p13w26' AND TABLE_NAME='review_vote' AND COLUMN_NAME='submit_to_academic');
SET @sql := IF(@c=0, 'ALTER TABLE `review_vote` ADD COLUMN `submit_to_academic` varchar(10) DEFAULT ''否'' COMMENT ''是否提交教务审核''', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @c := (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA='springboot3w7p13w26' AND TABLE_NAME='review_vote' AND COLUMN_NAME='academic_audit_status');
SET @sql := IF(@c=0, 'ALTER TABLE `review_vote` ADD COLUMN `academic_audit_status` varchar(20) DEFAULT ''无需审核'' COMMENT ''教务审核状态''', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @c := (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA='springboot3w7p13w26' AND TABLE_NAME='review_vote' AND COLUMN_NAME='academic_audit_reply');
SET @sql := IF(@c=0, 'ALTER TABLE `review_vote` ADD COLUMN `academic_audit_reply` varchar(200) DEFAULT NULL COMMENT ''教务审核意见''', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @c := (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA='springboot3w7p13w26' AND TABLE_NAME='review_vote' AND COLUMN_NAME='vote_status');
SET @sql := IF(@c=0, 'ALTER TABLE `review_vote` ADD COLUMN `vote_status` varchar(20) DEFAULT ''进行中'' COMMENT ''投票状态''', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- evaluation_result: 跨表关联评议投票（评定按钮「已提交」校验依赖此字段）
SET @c := (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA='springboot3w7p13w26' AND TABLE_NAME='evaluation_result' AND COLUMN_NAME='cross_user_id');
SET @sql := IF(@c=0, 'ALTER TABLE `evaluation_result` ADD COLUMN `cross_user_id` bigint DEFAULT NULL COMMENT ''跨表用户id''', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @c := (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA='springboot3w7p13w26' AND TABLE_NAME='evaluation_result' AND COLUMN_NAME='cross_ref_id');
SET @sql := IF(@c=0, 'ALTER TABLE `evaluation_result` ADD COLUMN `cross_ref_id` bigint DEFAULT NULL COMMENT ''跨表主键id(review_vote.id)''', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

UPDATE `evaluation_result` er
INNER JOIN `review_vote` rv ON rv.`title` = er.`title` AND rv.`student_no` = er.`student_no`
SET er.`cross_ref_id` = rv.`id`
WHERE er.`cross_ref_id` IS NULL;

-- MinIO 桶由应用启动时创建；此处仅保证表结构就绪
