-- 教务处「公示与备案」演示数据（可重复执行，按标题/备案编号去重）
USE `springboot3w7p13w26`;

-- 修正已有公示期：标题与时间，确保当前处于公示中
UPDATE `publicity_period`
SET
  `title` = '2025-2026学年国家奖学金获奖名单公示',
  `business_type` = '奖助学金评定',
  `start_time` = '2026-05-18 08:00:00',
  `end_time` = '2026-05-30 18:00:00',
  `status` = '公示中',
  `remark` = '公示国家奖学金拟推荐名单，公示期内接受全校师生监督与反馈。',
  `creator_account` = COALESCE(`creator_account`, 'jw001')
WHERE `id` = 1;

INSERT INTO `publicity_period` (
  `title`, `business_type`, `start_time`, `end_time`, `status`, `remark`, `creator_account`
)
SELECT * FROM (
  SELECT '2025-2026学年春季助学金评定公示' AS title,
         '奖助学金评定' AS business_type,
         '2026-03-01 08:00:00' AS start_time,
         '2026-03-07 18:00:00' AS end_time,
         '已结束' AS status,
         '春季学期助学金评定结果公示，公示期已结束，待备案。' AS remark,
         'jw001' AS creator_account
  UNION ALL
  SELECT '2024-2025学年国家励志奖学金评定公示',
         '奖助学金评定',
         '2025-11-01 08:00:00',
         '2025-11-07 18:00:00',
         '已备案',
         '国家励志奖学金评定结果公示，已完成全校业务数据备案。',
         'jw001'
  UNION ALL
  SELECT '2026年秋季奖助学金初审名单公示',
         '奖助学金评定',
         '2026-09-01 08:00:00',
         '2026-09-07 18:00:00',
         '未开始',
         '秋季学期奖助学金初审名单，将于开学后启动公示。',
         'jw001'
) AS seed
WHERE NOT EXISTS (
  SELECT 1 FROM `publicity_period` p WHERE p.title = seed.title
);

SET @period_active := (SELECT id FROM `publicity_period` WHERE title = '2025-2026学年国家奖学金获奖名单公示' LIMIT 1);
SET @period_ended := (SELECT id FROM `publicity_period` WHERE title = '2025-2026学年春季助学金评定公示' LIMIT 1);
SET @period_filed := (SELECT id FROM `publicity_period` WHERE title = '2024-2025学年国家励志奖学金评定公示' LIMIT 1);

INSERT INTO `business_filing` (
  `filing_no`, `title`, `publicity_period_id`, `school_year`, `business_type`,
  `application_count`, `evaluation_count`, `review_vote_count`, `objection_count`,
  `summary`, `filing_status`, `creator_account`, `filing_time`
)
SELECT * FROM (
  SELECT 'BA20251107143000' AS filing_no,
         '2024-2025学年国家励志奖学金评定公示 - 全校业务数据备案' AS title,
         @period_filed AS publicity_period_id,
         '2025' AS school_year,
         '奖助学金评定' AS business_type,
         62 AS application_count,
         10 AS evaluation_count,
         15 AS review_vote_count,
         2 AS objection_count,
         '备案范围：申请信息 62 条，评定结果 10 条，评议投票 15 条；本公示期收到反馈意见（异议）2 条，均已审核完毕。' AS summary,
         '已备案' AS filing_status,
         'jw001' AS creator_account,
         '2025-11-08 10:30:00' AS filing_time
  UNION ALL
  SELECT 'BA20260308101500',
         '2025-2026学年春季助学金评定公示 - 全校业务数据备案',
         @period_ended,
         '2026',
         '奖助学金评定',
         62, 10, 15, 1,
         '备案范围：申请信息 62 条，评定结果 10 条，评议投票 15 条；本公示期收到反馈意见（异议）1 条。',
         '已备案',
         'jw001',
         '2026-03-08 10:15:00'
) AS seed
WHERE seed.publicity_period_id IS NOT NULL
  AND NOT EXISTS (
    SELECT 1 FROM `business_filing` bf WHERE bf.filing_no = seed.filing_no
  );

-- 将已结束的春季公示期同步为已备案（与备案记录一致）
UPDATE `publicity_period`
SET `status` = '已备案'
WHERE `id` = @period_ended
  AND EXISTS (SELECT 1 FROM `business_filing` WHERE `publicity_period_id` = @period_ended);

INSERT INTO `objection_info` (
  `title`, `student_no`, `student_name`, `department`, `class_name`,
  `counselor_account`, `counselor_name`, `appeal_material`, `appeal_time`,
  `audit_status`, `audit_reply`, `publicity_period_id`, `feedback_source`
)
SELECT * FROM (
  SELECT '对国家奖学金公示名单有异议' AS title,
         '003' AS student_no, '王浩' AS student_name,
         '计算机科学与工程学院' AS department, '2022级软件工程一班' AS class_name,
         '115' AS counselor_account, '徐梦琪' AS counselor_name,
         '认为综合排名核算未纳入最新竞赛加分，申请复核。' AS appeal_material,
         '2026-05-20 14:30:00' AS appeal_time,
         '未审批' AS audit_status, NULL AS audit_reply,
         @period_active AS publicity_period_id, '公示期反馈' AS feedback_source
  UNION ALL
  SELECT '对评议投票结果公示有异议',
         '007', '周凯', '新闻与传播学院', '金融学十班',
         '115', '徐梦琪',
         '公示期反馈：对班级评议投票计票方式存疑，请核实。',
         '2026-05-21 09:15:00', '初审', '已转交辅导员核实', @period_active, '公示期反馈'
  UNION ALL
  SELECT '对国家奖学金公示名单有异议',
         '202201150129', '唐乘风', '计算机科学与工程学院', '2022级软件工程一班',
         '115', '徐梦琪',
         '公示期反馈：材料公示不完整，缺少家庭经济情况说明附件。',
         '2026-05-22 16:40:00', '未审批', NULL, @period_active, '公示期反馈'
  UNION ALL
  SELECT '对春季助学金评定公示有异议',
         '010', '孙悦', '电子信息工程学院', '体育教育二十七班',
         '116', '马子轩',
         '认为评定标准与学院通知不一致，申请复核。',
         '2026-03-03 11:20:00', '终审', '经复核维持原评定结果', @period_ended, '公示期反馈'
  UNION ALL
  SELECT '对国家励志奖学金评定公示有异议',
         '019', '谢敏', '土木工程学院', '环境工程二十二班',
         '126', '罗欣怡',
         '对公示名单中同分排序规则有疑问。',
         '2025-11-03 10:05:00', '结束', '已答复并归档', @period_filed, '公示期反馈'
  UNION ALL
  SELECT '对国家励志奖学金评定公示有异议',
         '013', '胡琳', '工学院', '心理学二十四班',
         '126', '罗欣怡',
         '公示材料中成绩排名信息有误，已更正。',
         '2025-11-04 15:50:00', '结束', '信息已更正并重新公示说明', @period_filed, '公示期反馈'
) AS seed
WHERE seed.publicity_period_id IS NOT NULL
  AND NOT EXISTS (
    SELECT 1 FROM `objection_info` oi
    WHERE oi.student_no = seed.student_no
      AND oi.appeal_time = seed.appeal_time
      AND oi.feedback_source = '公示期反馈'
  );
