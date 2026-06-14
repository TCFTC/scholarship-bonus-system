-- 异议信息：审核状态「待审核」统一为「未审批」（可重复执行）
USE `springboot3w7p13w26`;

UPDATE `objection_info`
SET `audit_status` = '未审批'
WHERE `audit_status` IN ('待审核', 'pending', '1')
   OR `audit_status` IS NULL
   OR TRIM(`audit_status`) = '';

ALTER TABLE `objection_info`
  MODIFY COLUMN `audit_status` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT '未审批' COMMENT '审核状态';
