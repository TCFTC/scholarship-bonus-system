-- 测试数据：评议投票 + 未审核的评定结果（同一标题/学生，供联调）
USE `springboot3w7p13w26`;
SET NAMES utf8mb4;

DELETE FROM `evaluation_result`
WHERE `title` = '国家励志奖学金班级评议（测试）' AND `student_no` = '202201150129';

DELETE FROM `review_vote`
WHERE `title` = '国家励志奖学金班级评议（测试）' AND `student_no` = '202201150129';

INSERT INTO `review_vote` (
  `add_time`, `title`, `student_no`, `student_name`, `department`, `class_name`,
  `avatar`, `vote_count`, `publish_time`, `termination_deadline`, `vote_status`,
  `counselor_account`, `counselor_name`, `discuss_count`,
  `submit_to_academic`, `academic_audit_status`, `academic_audit_reply`
) VALUES (
  NOW(), '国家励志奖学金班级评议（测试）', '202201150129', '唐乘风',
  '计算机科学与工程学院', '2022级软件工程一班', '', 5, NOW(),
  DATE_ADD(NOW(), INTERVAL 7 DAY), '进行中', '555555', '彭芳芳', 0,
  '否', '终审', NULL
);

INSERT INTO `evaluation_result` (
  `add_time`, `title`, `student_no`, `student_name`, `department`, `class_name`,
  `avatar`, `vote_count`, `submit_time`, `counselor_account`, `counselor_name`,
  `audit_status`, `audit_reply`
) VALUES (
  NOW(), '国家励志奖学金班级评议（测试）', '202201150129', '唐乘风',
  '计算机科学与工程学院', '2022级软件工程一班', '', 5, NOW(),
  '555555', '彭芳芳', '待审核', NULL
);

SELECT 'review_vote' AS tbl, id, title, vote_status, submit_to_academic, academic_audit_status
FROM `review_vote`
WHERE `title` = '国家励志奖学金班级评议（测试）'
UNION ALL
SELECT 'evaluation_result', id, title, NULL, NULL, audit_status
FROM `evaluation_result`
WHERE `title` = '国家励志奖学金班级评议（测试）';
