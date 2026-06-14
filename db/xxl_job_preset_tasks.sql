-- 奖助学金系统 XXL-JOB 预置执行器与任务（在 xxl_job_tables.sql 之后执行）
USE `xxl_job`;
SET NAMES utf8mb4;

INSERT INTO `xxl_job_group`(`id`, `app_name`, `title`, `address_type`, `address_list`, `update_time`)
SELECT 2, 'scholarship-executor', '奖助学金执行器', 0, NULL, NOW()
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `xxl_job_group` WHERE `app_name` = 'scholarship-executor');

SET @gid := (SELECT `id` FROM `xxl_job_group` WHERE `app_name` = 'scholarship-executor' LIMIT 1);

-- 1. 评议投票截止处理（每天 01:00）
INSERT INTO `xxl_job_info`(`job_group`, `job_desc`, `add_time`, `update_time`, `author`, `schedule_type`, `schedule_conf`,
  `misfire_strategy`, `executor_route_strategy`, `executor_handler`, `executor_block_strategy`,
  `executor_timeout`, `executor_fail_retry_count`, `glue_type`, `glue_remark`, `glue_updatetime`, `trigger_status`)
SELECT @gid, '评议投票截止处理', NOW(), NOW(), 'system', 'CRON', '0 0 1 * * ?',
  'DO_NOTHING', 'FIRST', 'reviewVoteExpireJob', 'SERIAL_EXECUTION', 120, 1, 'BEAN', 'GLUE', NOW(), 1
FROM DUAL WHERE @gid IS NOT NULL AND NOT EXISTS (
  SELECT 1 FROM `xxl_job_info` WHERE `job_group` = @gid AND `executor_handler` = 'reviewVoteExpireJob'
);

-- 2. 待审异议催办辅导员（工作日 09:30）
INSERT INTO `xxl_job_info`(`job_group`, `job_desc`, `add_time`, `update_time`, `author`, `schedule_type`, `schedule_conf`,
  `misfire_strategy`, `executor_route_strategy`, `executor_handler`, `executor_block_strategy`,
  `executor_timeout`, `executor_fail_retry_count`, `glue_type`, `glue_remark`, `glue_updatetime`, `trigger_status`)
SELECT @gid, '待审异议催办辅导员', NOW(), NOW(), 'system', 'CRON', '0 30 9 ? * MON-FRI',
  'DO_NOTHING', 'FIRST', 'objectionPendingRemindJob', 'SERIAL_EXECUTION', 120, 1, 'BEAN', 'GLUE', NOW(), 1
FROM DUAL WHERE @gid IS NOT NULL AND NOT EXISTS (
  SELECT 1 FROM `xxl_job_info` WHERE `job_group` = @gid AND `executor_handler` = 'objectionPendingRemindJob'
);

-- 3. 待审申请催办辅导员（工作日 09:00）
INSERT INTO `xxl_job_info`(`job_group`, `job_desc`, `add_time`, `update_time`, `author`, `schedule_type`, `schedule_conf`,
  `misfire_strategy`, `executor_route_strategy`, `executor_handler`, `executor_block_strategy`,
  `executor_timeout`, `executor_fail_retry_count`, `glue_type`, `glue_remark`, `glue_updatetime`, `trigger_status`)
SELECT @gid, '待审申请催办辅导员', NOW(), NOW(), 'system', 'CRON', '0 0 9 ? * MON-FRI',
  'DO_NOTHING', 'FIRST', 'applicationPendingRemindJob', 'SERIAL_EXECUTION', 120, 1, 'BEAN', 'GLUE', NOW(), 1
FROM DUAL WHERE @gid IS NOT NULL AND NOT EXISTS (
  SELECT 1 FROM `xxl_job_info` WHERE `job_group` = @gid AND `executor_handler` = 'applicationPendingRemindJob'
);

-- 3. 评议投票教务审核催办（工作日 10:00）
INSERT INTO `xxl_job_info`(`job_group`, `job_desc`, `add_time`, `update_time`, `author`, `schedule_type`, `schedule_conf`,
  `misfire_strategy`, `executor_route_strategy`, `executor_handler`, `executor_block_strategy`,
  `executor_timeout`, `executor_fail_retry_count`, `glue_type`, `glue_remark`, `glue_updatetime`, `trigger_status`)
SELECT @gid, '评议投票教务审核催办', NOW(), NOW(), 'system', 'CRON', '0 0 10 ? * MON-FRI',
  'DO_NOTHING', 'FIRST', 'reviewVoteAcademicRemindJob', 'SERIAL_EXECUTION', 120, 1, 'BEAN', 'GLUE', NOW(), 1
FROM DUAL WHERE @gid IS NOT NULL AND NOT EXISTS (
  SELECT 1 FROM `xxl_job_info` WHERE `job_group` = @gid AND `executor_handler` = 'reviewVoteAcademicRemindJob'
);

-- 4. 评定结果待审核催办教务（工作日 10:30）
INSERT INTO `xxl_job_info`(`job_group`, `job_desc`, `add_time`, `update_time`, `author`, `schedule_type`, `schedule_conf`,
  `misfire_strategy`, `executor_route_strategy`, `executor_handler`, `executor_block_strategy`,
  `executor_timeout`, `executor_fail_retry_count`, `glue_type`, `glue_remark`, `glue_updatetime`, `trigger_status`)
SELECT @gid, '评定结果待审核催办', NOW(), NOW(), 'system', 'CRON', '0 30 10 ? * MON-FRI',
  'DO_NOTHING', 'FIRST', 'evaluationPendingRemindJob', 'SERIAL_EXECUTION', 120, 1, 'BEAN', 'GLUE', NOW(), 1
FROM DUAL WHERE @gid IS NOT NULL AND NOT EXISTS (
  SELECT 1 FROM `xxl_job_info` WHERE `job_group` = @gid AND `executor_handler` = 'evaluationPendingRemindJob'
);

-- 5. 已读系统通知清理（每周日 03:00）
INSERT INTO `xxl_job_info`(`job_group`, `job_desc`, `add_time`, `update_time`, `author`, `schedule_type`, `schedule_conf`,
  `misfire_strategy`, `executor_route_strategy`, `executor_handler`, `executor_block_strategy`,
  `executor_timeout`, `executor_fail_retry_count`, `glue_type`, `glue_remark`, `glue_updatetime`, `trigger_status`)
SELECT @gid, '已读系统通知清理', NOW(), NOW(), 'system', 'CRON', '0 0 3 ? * SUN',
  'DO_NOTHING', 'FIRST', 'systemNoticeCleanJob', 'SERIAL_EXECUTION', 300, 0, 'BEAN', 'GLUE', NOW(), 1
FROM DUAL WHERE @gid IS NOT NULL AND NOT EXISTS (
  SELECT 1 FROM `xxl_job_info` WHERE `job_group` = @gid AND `executor_handler` = 'systemNoticeCleanJob'
);

-- 8. 奖金发放到期提醒（工作日 11:00）
INSERT INTO `xxl_job_info`(`job_group`, `job_desc`, `add_time`, `update_time`, `author`, `schedule_type`, `schedule_conf`,
  `misfire_strategy`, `executor_route_strategy`, `executor_handler`, `executor_block_strategy`,
  `executor_timeout`, `executor_fail_retry_count`, `glue_type`, `glue_remark`, `glue_updatetime`, `trigger_status`)
SELECT @gid, '奖金发放到期提醒', NOW(), NOW(), 'system', 'CRON', '0 0 11 ? * MON-FRI',
  'DO_NOTHING', 'FIRST', 'bonusDistributionRemindJob', 'SERIAL_EXECUTION', 120, 1, 'BEAN', 'GLUE', NOW(), 1
FROM DUAL WHERE @gid IS NOT NULL AND NOT EXISTS (
  SELECT 1 FROM `xxl_job_info` WHERE `job_group` = @gid AND `executor_handler` = 'bonusDistributionRemindJob'
);

-- 9. 业务每日统计快照（每天 00:10）
INSERT INTO `xxl_job_info`(`job_group`, `job_desc`, `add_time`, `update_time`, `author`, `schedule_type`, `schedule_conf`,
  `misfire_strategy`, `executor_route_strategy`, `executor_handler`, `executor_block_strategy`,
  `executor_timeout`, `executor_fail_retry_count`, `glue_type`, `glue_remark`, `glue_updatetime`, `trigger_status`)
SELECT @gid, '业务每日统计快照', NOW(), NOW(), 'system', 'CRON', '0 10 0 * * ?',
  'DO_NOTHING', 'FIRST', 'dailyStatisticsJob', 'SERIAL_EXECUTION', 60, 0, 'BEAN', 'GLUE', NOW(), 1
FROM DUAL WHERE @gid IS NOT NULL AND NOT EXISTS (
  SELECT 1 FROM `xxl_job_info` WHERE `job_group` = @gid AND `executor_handler` = 'dailyStatisticsJob'
);

-- 10. 智能筛查数据同步（每天 03:00）
INSERT INTO `xxl_job_info`(`job_group`, `job_desc`, `add_time`, `update_time`, `author`, `schedule_type`, `schedule_conf`,
  `misfire_strategy`, `executor_route_strategy`, `executor_handler`, `executor_block_strategy`,
  `executor_timeout`, `executor_fail_retry_count`, `glue_type`, `glue_remark`, `glue_updatetime`, `trigger_status`)
SELECT @gid, '智能筛查数据同步', NOW(), NOW(), 'system', 'CRON', '0 0 3 * * ?',
  'DO_NOTHING', 'FIRST', 'smartScreeningJob', 'SERIAL_EXECUTION', 300, 1, 'BEAN', 'GLUE', NOW(), 1
FROM DUAL WHERE @gid IS NOT NULL AND NOT EXISTS (
  SELECT 1 FROM `xxl_job_info` WHERE `job_group` = @gid AND `executor_handler` = 'smartScreeningJob'
);

-- 11. 综合排名生成（每天 03:00）
INSERT INTO `xxl_job_info`(`job_group`, `job_desc`, `add_time`, `update_time`, `author`, `schedule_type`, `schedule_conf`,
  `misfire_strategy`, `executor_route_strategy`, `executor_handler`, `executor_block_strategy`,
  `executor_timeout`, `executor_fail_retry_count`, `glue_type`, `glue_remark`, `glue_updatetime`, `trigger_status`)
SELECT @gid, '综合排名生成', NOW(), NOW(), 'system', 'CRON', '0 0 3 * * ?',
  'DO_NOTHING', 'FIRST', 'comprehensiveRankingJob', 'SERIAL_EXECUTION', 300, 1, 'BEAN', 'GLUE', NOW(), 1
FROM DUAL WHERE @gid IS NOT NULL AND NOT EXISTS (
  SELECT 1 FROM `xxl_job_info` WHERE `job_group` = @gid AND `executor_handler` = 'comprehensiveRankingJob'
);
