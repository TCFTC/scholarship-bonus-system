-- 公示期与业务备案（教务处）

CREATE TABLE IF NOT EXISTS `publicity_period` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `title` varchar(200) NOT NULL COMMENT '公示标题',
  `business_type` varchar(50) DEFAULT '奖助学金评定' COMMENT '业务类型',
  `start_time` datetime NOT NULL COMMENT '公示开始时间',
  `end_time` datetime NOT NULL COMMENT '公示结束时间',
  `status` varchar(20) DEFAULT '未开始' COMMENT '未开始/公示中/已结束/已备案',
  `remark` text COMMENT '备注',
  `creator_account` varchar(64) DEFAULT NULL COMMENT '创建人账号',
  `add_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_publicity_status` (`status`),
  KEY `idx_publicity_time` (`start_time`,`end_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='公示期';

CREATE TABLE IF NOT EXISTS `business_filing` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `filing_no` varchar(64) DEFAULT NULL COMMENT '备案编号',
  `title` varchar(200) NOT NULL COMMENT '备案标题',
  `publicity_period_id` bigint DEFAULT NULL COMMENT '关联公示期',
  `school_year` varchar(32) DEFAULT NULL COMMENT '学年',
  `business_type` varchar(50) DEFAULT NULL COMMENT '业务类型',
  `application_count` int DEFAULT 0 COMMENT '申请信息条数',
  `evaluation_count` int DEFAULT 0 COMMENT '评定结果条数',
  `review_vote_count` int DEFAULT 0 COMMENT '评议投票条数',
  `objection_count` int DEFAULT 0 COMMENT '公示期异议条数',
  `summary` text COMMENT '备案摘要',
  `filing_status` varchar(20) DEFAULT '已备案' COMMENT '备案状态',
  `creator_account` varchar(64) DEFAULT NULL COMMENT '备案人',
  `filing_time` datetime DEFAULT NULL COMMENT '备案时间',
  `add_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_filing_publicity` (`publicity_period_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='全业务数据备案';

-- objection_info 扩展（若列已存在可忽略报错）
ALTER TABLE `objection_info` ADD COLUMN `publicity_period_id` bigint DEFAULT NULL COMMENT '关联公示期' AFTER `audit_reply`;
ALTER TABLE `objection_info` ADD COLUMN `feedback_source` varchar(32) DEFAULT '日常异议' COMMENT '反馈来源' AFTER `publicity_period_id`;
