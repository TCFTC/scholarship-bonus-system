-- 评议投票：投票状态（进行中/已截止）
SET @db := DATABASE();

SET @sql := IF(
  (SELECT COUNT(*) FROM information_schema.COLUMNS
   WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'review_vote' AND COLUMN_NAME = 'vote_status') = 0,
  'ALTER TABLE `review_vote` ADD COLUMN `vote_status` varchar(20) DEFAULT ''进行中'' COMMENT ''投票状态'' AFTER `termination_deadline`',
  'SELECT 1'
);
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

UPDATE `review_vote` SET `vote_status` = '已截止'
WHERE `termination_deadline` IS NOT NULL AND `termination_deadline` < NOW()
  AND (`vote_status` IS NULL OR `vote_status` = '进行中');
