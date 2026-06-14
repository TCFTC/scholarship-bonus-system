-- ============================================
-- Migration: Fix table schemas to match entity classes
-- MySQL 8.0 compatible. Run once to fix schema after
-- upgrading from old springboot3w7p13w26.sql schema.
-- NOTE: These statements will error if columns already
-- exist. Run each section as needed for your DB state.
-- ============================================

-- 1. Fix counselor: change PK from id to counselor_account
-- Drop FKs from tables referencing counselor(id) first
ALTER TABLE `school_class` DROP FOREIGN KEY `fk_class_fudaoyuan`;
ALTER TABLE `school_class` DROP INDEX `fk_class_fudaoyuan`;
ALTER TABLE `class_announcement` DROP FOREIGN KEY `fk_class_announcement_counselor`;
ALTER TABLE `class_announcement` DROP INDEX `fk_class_announcement_counselor`;
ALTER TABLE `application_info` DROP FOREIGN KEY `fk_application_info_reviewer`;
ALTER TABLE `application_info` DROP INDEX `fk_application_info_reviewer`;
ALTER TABLE `review_vote` DROP FOREIGN KEY `fk_review_vote_counselor`;
ALTER TABLE `review_vote` DROP INDEX `fk_review_vote_counselor`;

-- Now modify counselor table
ALTER TABLE `counselor`
    DROP PRIMARY KEY,
    DROP COLUMN `id`,
    DROP COLUMN `status`,
    DROP FOREIGN KEY `fk_counselor_yuanxi`,
    DROP INDEX `fk_counselor_yuanxi`,
    CHANGE COLUMN `department_id` `department` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '院系',
    ADD COLUMN `class_name` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '班级',
    ADD PRIMARY KEY (`counselor_account`);

-- 2. Fix exam_score
ALTER TABLE `exam_score`
    DROP FOREIGN KEY `fk_exam_score_student`,
    DROP FOREIGN KEY `fk_exam_score_jiaowu`,
    DROP INDEX `fk_exam_score_student`,
    DROP INDEX `fk_exam_score_jiaowu`,
    DROP COLUMN `student_id`,
    DROP COLUMN `jiaowu_id`,
    DROP COLUMN `exam_name`,
    DROP COLUMN `teacher_name`,
    CHANGE COLUMN `exam_date` `exam_time` datetime DEFAULT NULL COMMENT '考试时间',
    CHANGE COLUMN `remarks` `remark` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '备注',
    ADD COLUMN `student_no` varchar(20) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '学号' AFTER `add_time`,
    ADD COLUMN `student_name` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '学生姓名' AFTER `student_no`,
    ADD COLUMN `department` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '院系' AFTER `student_name`,
    ADD COLUMN `class_name` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '班级' AFTER `department`,
    ADD COLUMN `avatar` longtext COLLATE utf8mb4_unicode_ci COMMENT '头像' AFTER `class_name`,
    ADD COLUMN `counselor_account` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '辅导账号' AFTER `remark`,
    ADD COLUMN `counselor_name` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '辅导姓名' AFTER `counselor_account`,
    ADD COLUMN `academic_affairs_id` bigint(20) DEFAULT NULL COMMENT '教务ID' AFTER `counselor_name`,
    ADD INDEX `idx_exam_student_no` (`student_no`),
    ADD INDEX `idx_exam_counselor_account` (`counselor_account`),
    ADD CONSTRAINT `fk_exam_score_counselor` FOREIGN KEY (`counselor_account`) REFERENCES `counselor` (`counselor_account`) ON DELETE SET NULL;

-- 3. Fix comprehensive_ranking
ALTER TABLE `comprehensive_ranking`
    DROP FOREIGN KEY `fk_comprehensive_ranking_student`,
    DROP INDEX `fk_comprehensive_ranking_student`,
    DROP COLUMN `student_id`,
    DROP COLUMN `total_score`,
    DROP COLUMN `academic_score`,
    DROP COLUMN `practice_score`,
    DROP COLUMN `moral_score`,
    DROP COLUMN `evaluation_date`,
    ADD COLUMN `student_no` varchar(20) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '学号' AFTER `add_time`,
    ADD COLUMN `student_name` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '学生姓名' AFTER `student_no`,
    ADD COLUMN `department` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '院系' AFTER `student_name`,
    ADD COLUMN `class_name` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '班级' AFTER `department`,
    ADD COLUMN `credit` double DEFAULT NULL COMMENT '学分' AFTER `class_name`,
    ADD COLUMN `score` double DEFAULT NULL COMMENT '成绩' AFTER `credit`,
    ADD COLUMN `avatar` longtext COLLATE utf8mb4_unicode_ci COMMENT '头像' AFTER `ranking`,
    ADD COLUMN `counselor_account` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '辅导账号' AFTER `avatar`,
    ADD COLUMN `counselor_name` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '辅导姓名' AFTER `counselor_account`,
    ADD INDEX `idx_ranking_student_no` (`student_no`),
    ADD INDEX `idx_ranking_counselor_account` (`counselor_account`),
    ADD CONSTRAINT `fk_ranking_counselor` FOREIGN KEY (`counselor_account`) REFERENCES `counselor` (`counselor_account`) ON DELETE SET NULL;

-- 4. Fix application_info
ALTER TABLE `application_info`
    DROP FOREIGN KEY `fk_application_info_student`,
    DROP INDEX `fk_application_info_student`,
    DROP COLUMN `student_id`,
    DROP COLUMN `reviewer_id`,
    DROP COLUMN `review_date`,
    CHANGE COLUMN `application_type` `business_name` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '申请名称',
    CHANGE COLUMN `amount` `total_amount` double DEFAULT NULL COMMENT '金额',
    CHANGE COLUMN `document_type` `file_type` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '文件类型',
    CHANGE COLUMN `uploaded_files` `uploaded_file` longtext COLLATE utf8mb4_unicode_ci COMMENT '上传文件',
    CHANGE COLUMN `application_date` `application_time` datetime DEFAULT NULL COMMENT '申请时间',
    CHANGE COLUMN `review_status` `audit_status` varchar(20) COLLATE utf8mb4_unicode_ci DEFAULT '未审批' COMMENT '审核状态',
    CHANGE COLUMN `review_comment` `audit_reply` longtext COLLATE utf8mb4_unicode_ci COMMENT '审核回复',
    ADD COLUMN `student_no` varchar(20) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '学号' AFTER `file_type`,
    ADD COLUMN `student_name` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '学生姓名' AFTER `student_no`,
    ADD COLUMN `avatar` longtext COLLATE utf8mb4_unicode_ci COMMENT '头像' AFTER `student_name`,
    ADD COLUMN `department` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '院系' AFTER `avatar`,
    ADD COLUMN `class_name` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '班级' AFTER `department`,
    ADD INDEX `idx_app_student_no` (`student_no`),
    ADD INDEX `idx_app_audit_status` (`audit_status`);

-- 5. Fix business_info
ALTER TABLE `business_info`
    DROP COLUMN `description`,
    DROP COLUMN `status`,
    CHANGE COLUMN `required_documents` `required_file` longtext COLLATE utf8mb4_unicode_ci COMMENT '所需文件',
    CHANGE COLUMN `images` `picture` longtext COLLATE utf8mb4_unicode_ci COMMENT '图片',
    CHANGE COLUMN `last_click_time` `click_time` datetime DEFAULT NULL COMMENT '最近点击时间',
    CHANGE COLUMN `favorite_count` `storeup_count` int(11) DEFAULT '0' COMMENT '收藏数';

-- 6. Fix systemnotice: add target_role and target_user_id columns
ALTER TABLE `systemnotice`
    ADD COLUMN `target_role` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '目标角色' AFTER `content`,
    ADD COLUMN `target_user_id` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '目标用户ID' AFTER `target_role`;

-- 7. Fix school_class FK column
ALTER TABLE `school_class`
    CHANGE COLUMN `counselor_id` `counselor_account` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '辅导员账号',
    ADD INDEX `idx_class_counselor_account` (`counselor_account`);

-- 8. Fix class_announcement
ALTER TABLE `class_announcement`
    DROP FOREIGN KEY `fk_class_announcement_banji`,
    DROP INDEX `fk_class_announcement_banji`,
    DROP COLUMN `class_id`,
    DROP COLUMN `images`,
    DROP COLUMN `countdown_end`,
    DROP COLUMN `status`,
    CHANGE COLUMN `counselor_id` `counselor_account` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '辅导员账号',
    CHANGE COLUMN `publish_date` `publish_time` datetime DEFAULT NULL COMMENT '发布时间',
    ADD COLUMN `counselor_name` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '辅导姓名' AFTER `counselor_account`,
    ADD COLUMN `department` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '院系' AFTER `counselor_name`,
    ADD COLUMN `class_name` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '班级' AFTER `department`,
    ADD COLUMN `picture` longtext COLLATE utf8mb4_unicode_ci COMMENT '图片' AFTER `class_name`,
    ADD COLUMN `reverse_time` datetime DEFAULT NULL COMMENT '倒计结束时间' AFTER `picture`,
    ADD INDEX `idx_announce_counselor_account` (`counselor_account`);

-- 9. Fix review_vote
ALTER TABLE `review_vote`
    DROP FOREIGN KEY `fk_review_vote_student`,
    DROP INDEX `fk_review_vote_student`,
    DROP COLUMN `student_id`,
    DROP COLUMN `comment_count`,
    DROP COLUMN `status`,
    DROP COLUMN `description`,
    CHANGE COLUMN `publish_date` `publish_time` datetime DEFAULT NULL COMMENT '发布时间',
    ADD COLUMN `student_no` varchar(20) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '学号' AFTER `title`,
    ADD COLUMN `student_name` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '学生姓名' AFTER `student_no`,
    ADD COLUMN `department` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '院系' AFTER `student_name`,
    ADD COLUMN `class_name` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '班级' AFTER `department`,
    ADD COLUMN `counselor_name` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '辅导姓名' AFTER `counselor_account`,
    ADD INDEX `idx_vote_student_no` (`student_no`),
    ADD INDEX `idx_vote_counselor_account` (`counselor_account`);

-- 10. Fix evaluation_result
ALTER TABLE `evaluation_result`
    DROP COLUMN `cross_user_id`,
    DROP COLUMN `cross_ref_id`,
    ADD COLUMN `counselor_account` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '辅导员账号' AFTER `vote_count`,
    ADD COLUMN `counselor_name` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '辅导姓名' AFTER `counselor_account`;
