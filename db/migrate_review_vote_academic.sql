-- 评议投票：是否提交教务审核、教务审核状态
ALTER TABLE `review_vote`
    ADD COLUMN `submit_to_academic` varchar(10) COLLATE utf8mb4_unicode_ci DEFAULT '否' COMMENT '是否提交教务审核(是/否)' AFTER `discuss_count`,
    ADD COLUMN `academic_audit_status` varchar(20) COLLATE utf8mb4_unicode_ci DEFAULT '无需审核' COMMENT '教务审核状态' AFTER `submit_to_academic`,
    ADD COLUMN `academic_audit_reply` longtext COLLATE utf8mb4_unicode_ci COMMENT '教务审核意见' AFTER `academic_audit_status`;

UPDATE `review_vote` SET `submit_to_academic` = '否', `academic_audit_status` = '无需审核'
WHERE `submit_to_academic` IS NULL OR `academic_audit_status` IS NULL;
