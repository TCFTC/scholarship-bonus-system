-- 整理 XXL-JOB 任务：修复中文乱码、去重、补全智能筛查任务（可重复执行）
USE `xxl_job`;
SET NAMES utf8mb4;

UPDATE `xxl_job_group`
SET `title` = '奖助学金执行器', `update_time` = NOW()
WHERE `app_name` = 'scholarship-executor';

SET @gid := (SELECT `id` FROM `xxl_job_group` WHERE `app_name` = 'scholarship-executor' LIMIT 1);

-- 删除同一 handler 的重复任务，保留 id 最小的一条
DELETE t1 FROM `xxl_job_info` t1
INNER JOIN `xxl_job_info` t2
  ON t1.`executor_handler` = t2.`executor_handler`
 AND t1.`job_group` = t2.`job_group`
 AND t1.`id` > t2.`id`
WHERE t1.`job_group` = @gid;

UPDATE `xxl_job_info` SET `job_desc` = '评议投票截止处理', `author` = 'system', `update_time` = NOW()
WHERE `job_group` = @gid AND `executor_handler` = 'reviewVoteExpireJob';

UPDATE `xxl_job_info` SET `job_desc` = '待审申请催办辅导员', `author` = 'system', `update_time` = NOW()
WHERE `job_group` = @gid AND `executor_handler` = 'applicationPendingRemindJob';

UPDATE `xxl_job_info` SET `job_desc` = '待审异议催办辅导员', `author` = 'system', `update_time` = NOW()
WHERE `job_group` = @gid AND `executor_handler` = 'objectionPendingRemindJob';

UPDATE `xxl_job_info` SET `job_desc` = '评议投票教务审核催办', `author` = 'system', `update_time` = NOW()
WHERE `job_group` = @gid AND `executor_handler` = 'reviewVoteAcademicRemindJob';

UPDATE `xxl_job_info` SET `job_desc` = '评定结果待审核催办', `author` = 'system', `update_time` = NOW()
WHERE `job_group` = @gid AND `executor_handler` = 'evaluationPendingRemindJob';

UPDATE `xxl_job_info` SET `job_desc` = '奖金发放到期提醒', `author` = 'system', `update_time` = NOW()
WHERE `job_group` = @gid AND `executor_handler` = 'bonusDistributionRemindJob';

UPDATE `xxl_job_info` SET `job_desc` = '已读系统通知清理', `author` = 'system', `update_time` = NOW()
WHERE `job_group` = @gid AND `executor_handler` = 'systemNoticeCleanJob';

UPDATE `xxl_job_info` SET `job_desc` = '业务每日统计快照', `author` = 'system', `update_time` = NOW()
WHERE `job_group` = @gid AND `executor_handler` = 'dailyStatisticsJob';

INSERT INTO `xxl_job_info`(`job_group`, `job_desc`, `add_time`, `update_time`, `author`, `schedule_type`, `schedule_conf`,
  `misfire_strategy`, `executor_route_strategy`, `executor_handler`, `executor_block_strategy`,
  `executor_timeout`, `executor_fail_retry_count`, `glue_type`, `glue_remark`, `glue_updatetime`, `trigger_status`)
SELECT @gid, '智能筛查数据同步', NOW(), NOW(), 'system', 'CRON', '0 0 3 * * ?',
  'DO_NOTHING', 'FIRST', 'smartScreeningJob', 'SERIAL_EXECUTION', 300, 1, 'BEAN', 'GLUE', NOW(), 1
FROM DUAL
WHERE @gid IS NOT NULL
  AND NOT EXISTS (
    SELECT 1 FROM `xxl_job_info` WHERE `job_group` = @gid AND `executor_handler` = 'smartScreeningJob'
  );

UPDATE `xxl_job_info`
SET `job_desc` = '智能筛查数据同步',
    `schedule_type` = 'CRON',
    `schedule_conf` = '0 0 3 * * ?',
    `trigger_status` = 1,
    `update_time` = NOW()
WHERE `job_group` = @gid AND `executor_handler` = 'smartScreeningJob';

INSERT INTO `xxl_job_info`(`job_group`, `job_desc`, `add_time`, `update_time`, `author`, `schedule_type`, `schedule_conf`,
  `misfire_strategy`, `executor_route_strategy`, `executor_handler`, `executor_block_strategy`,
  `executor_timeout`, `executor_fail_retry_count`, `glue_type`, `glue_remark`, `glue_updatetime`, `trigger_status`)
SELECT @gid, '综合排名生成', NOW(), NOW(), 'system', 'CRON', '0 0 3 * * ?',
  'DO_NOTHING', 'FIRST', 'comprehensiveRankingJob', 'SERIAL_EXECUTION', 300, 1, 'BEAN', 'GLUE', NOW(), 1
FROM DUAL
WHERE @gid IS NOT NULL
  AND NOT EXISTS (
    SELECT 1 FROM `xxl_job_info` WHERE `job_group` = @gid AND `executor_handler` = 'comprehensiveRankingJob'
  );

UPDATE `xxl_job_info`
SET `job_desc` = '综合排名生成',
    `schedule_type` = 'CRON',
    `schedule_conf` = '0 0 3 * * ?',
    `trigger_status` = 1,
    `update_time` = NOW()
WHERE `job_group` = @gid AND `executor_handler` = 'comprehensiveRankingJob';
