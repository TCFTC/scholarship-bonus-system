-- 评议投票：终止期限
SET @db := DATABASE();

SET @sql := IF(
  (SELECT COUNT(*) FROM information_schema.COLUMNS
   WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'review_vote' AND COLUMN_NAME = 'termination_deadline') = 0,
  'ALTER TABLE `review_vote` ADD COLUMN `termination_deadline` datetime DEFAULT NULL COMMENT ''终止期限'' AFTER `publish_time`',
  'SELECT 1'
);
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;
