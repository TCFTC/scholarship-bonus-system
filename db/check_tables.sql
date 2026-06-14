-- 云服务器检查库表：在 MySQL 中执行
-- docker exec -i scholarship-mysql mysql -uroot -p123456 < db/check_tables.sql

SELECT '=== 数据库表数量（业务库，不含 xxl_job）===' AS info;
SELECT COUNT(*) AS business_table_count
FROM information_schema.tables
WHERE table_schema = 'springboot3w7p13w26'
  AND table_type = 'BASE TABLE';

SELECT '=== 业务表清单 ===' AS info;
SELECT table_name AS tbl, table_rows AS approx_rows
FROM information_schema.tables
WHERE table_schema = 'springboot3w7p13w26'
  AND table_type = 'BASE TABLE'
ORDER BY table_name;

SELECT '=== 期望存在的关键表（应为 1）===' AS info;
SELECT table_name,
       CASE WHEN table_name IS NOT NULL THEN 1 ELSE 0 END AS exists_flag
FROM (
  SELECT 'application_info' AS need UNION ALL SELECT 'student' UNION ALL SELECT 'vote_info'
  UNION ALL SELECT 'evaluation_result' UNION ALL SELECT 'review_vote' UNION ALL SELECT 'certificate_material'
  UNION ALL SELECT 'audit_log' UNION ALL SELECT 'chat_memory' UNION ALL SELECT 'policy_document'
  UNION ALL SELECT 'screening_result' UNION ALL SELECT 'objection_chat'
) expected
LEFT JOIN information_schema.tables t
  ON t.table_schema = 'springboot3w7p13w26' AND t.table_name = expected.need;

SELECT '=== xxl_job 调度库 ===' AS info;
SELECT COUNT(*) AS xxl_table_count
FROM information_schema.tables
WHERE table_schema = 'xxl_job';
