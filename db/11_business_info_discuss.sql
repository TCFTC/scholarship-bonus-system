-- 奖助学金项目评论（与评议投票评论共用 review_discussion，按 ref_table 区分）

ALTER TABLE `business_info`
  ADD COLUMN `discuss_count` int DEFAULT '0' COMMENT '评论数' AFTER `storeup_count`;

ALTER TABLE `review_discussion`
  ADD COLUMN `ref_table` varchar(32) DEFAULT 'review_vote' COMMENT '关联业务表：review_vote/business_info' AFTER `ref_id`;

UPDATE `review_discussion` SET `ref_table` = 'review_vote' WHERE `ref_table` IS NULL OR `ref_table` = '';
