-- Docker 初始化补充表（主库 springboot3w7p13w26.sql 未包含的表）
USE `springboot3w7p13w26`;

CREATE TABLE IF NOT EXISTS `vote_info` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `add_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `title` varchar(200) DEFAULT NULL COMMENT '标题',
  `student_no` varchar(200) DEFAULT NULL COMMENT '学号',
  `student_name` varchar(200) DEFAULT NULL COMMENT '学生姓名',
  `department` varchar(200) DEFAULT NULL COMMENT '院系',
  `class_name` varchar(200) DEFAULT NULL COMMENT '班级',
  `avatar` varchar(200) DEFAULT NULL COMMENT '头像',
  `vote_count` int(11) DEFAULT NULL COMMENT '票数',
  `vote_time` datetime DEFAULT NULL COMMENT '投票时间',
  `counselor_account` varchar(200) DEFAULT NULL COMMENT '辅导账号',
  `counselor_name` varchar(200) DEFAULT NULL COMMENT '辅导姓名',
  `cross_user_id` bigint(20) DEFAULT NULL COMMENT '跨表用户id',
  `cross_ref_id` bigint(20) DEFAULT NULL COMMENT '跨表主键id',
  PRIMARY KEY (`id`),
  KEY `idx_vote_info_cross` (`cross_ref_id`, `cross_user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='投票信息';

CREATE TABLE IF NOT EXISTS `evaluation_result` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `add_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `title` varchar(200) DEFAULT NULL COMMENT '标题',
  `student_no` varchar(200) DEFAULT NULL COMMENT '学号',
  `student_name` varchar(200) DEFAULT NULL COMMENT '学生姓名',
  `department` varchar(200) DEFAULT NULL COMMENT '院系',
  `class_name` varchar(200) DEFAULT NULL COMMENT '班级',
  `avatar` varchar(200) DEFAULT NULL COMMENT '头像',
  `vote_count` int(11) DEFAULT NULL COMMENT '票数',
  `submit_time` datetime DEFAULT NULL COMMENT '提交时间',
  `counselor_account` varchar(200) DEFAULT NULL COMMENT '辅导账号',
  `counselor_name` varchar(200) DEFAULT NULL COMMENT '辅导姓名',
  `audit_status` varchar(200) DEFAULT NULL COMMENT '是否审核',
  `audit_reply` varchar(200) DEFAULT NULL COMMENT '审核回复',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='评定结果';

CREATE TABLE IF NOT EXISTS `audit_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `table_name` varchar(100) DEFAULT NULL COMMENT '来源表名',
  `record_id` bigint(20) DEFAULT NULL COMMENT '记录ID',
  `from_status` varchar(50) DEFAULT NULL COMMENT '审核前状态',
  `to_status` varchar(50) DEFAULT NULL COMMENT '审核后状态',
  `auditor_role` varchar(50) DEFAULT NULL COMMENT '审核角色',
  `auditor_account` varchar(100) DEFAULT NULL COMMENT '审核账号',
  `audit_reply` varchar(500) DEFAULT NULL COMMENT '审核意见',
  `audit_time` datetime DEFAULT NULL COMMENT '审核时间',
  `application_name` varchar(200) DEFAULT NULL COMMENT '申请名称',
  `add_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='审核日志';

CREATE TABLE IF NOT EXISTS `disciplinary_record` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `student_no` varchar(50) DEFAULT NULL COMMENT '学号',
  `student_name` varchar(100) DEFAULT NULL COMMENT '学生姓名',
  `department` varchar(100) DEFAULT NULL COMMENT '院系',
  `class_name` varchar(100) DEFAULT NULL COMMENT '班级',
  `violation_type` varchar(100) DEFAULT NULL COMMENT '违纪类型',
  `violation_description` text COMMENT '违纪说明',
  `violation_date` datetime DEFAULT NULL COMMENT '违纪时间',
  `status` varchar(20) DEFAULT NULL COMMENT '处理状态',
  `add_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='违纪记录';

CREATE TABLE IF NOT EXISTS `screening_result` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `student_no` varchar(50) DEFAULT NULL COMMENT '学号',
  `student_name` varchar(100) DEFAULT NULL COMMENT '学生姓名',
  `department` varchar(100) DEFAULT NULL COMMENT '院系',
  `class_name` varchar(100) DEFAULT NULL COMMENT '班级',
  `grade_check` varchar(50) DEFAULT NULL COMMENT '成绩筛查',
  `enrollment_check` varchar(50) DEFAULT NULL COMMENT '学籍筛查',
  `discipline_check` varchar(50) DEFAULT NULL COMMENT '违纪筛查',
  `overall_result` varchar(50) DEFAULT NULL COMMENT '综合结论',
  `screening_time` datetime DEFAULT NULL COMMENT '筛查时间',
  `add_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='智能筛查结果';

CREATE TABLE IF NOT EXISTS `objection_chat` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `objection_id` bigint(20) DEFAULT NULL COMMENT '异议ID',
  `sender_name` varchar(100) DEFAULT NULL COMMENT '发送人姓名',
  `sender_role` varchar(50) DEFAULT NULL COMMENT '发送人角色',
  `message` text COMMENT '消息内容',
  `send_time` datetime DEFAULT NULL COMMENT '发送时间',
  `add_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_objection_chat_oid` (`objection_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='异议申诉聊天';

CREATE TABLE IF NOT EXISTS `certificate_material` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `student_no` varchar(50) DEFAULT NULL COMMENT '学号',
  `student_name` varchar(100) DEFAULT NULL COMMENT '学生姓名',
  `department` varchar(100) DEFAULT NULL COMMENT '院系',
  `class_name` varchar(100) DEFAULT NULL COMMENT '班级',
  `certificate_type` varchar(50) DEFAULT NULL COMMENT '证件类型',
  `image_path` varchar(500) DEFAULT NULL COMMENT '材料图片路径',
  `ocr_text` longtext COMMENT 'OCR提取文本',
  `ocr_status` varchar(20) DEFAULT NULL COMMENT 'OCR状态',
  `review_status` varchar(20) DEFAULT '待审核' COMMENT '审核状态',
  `review_result` varchar(20) DEFAULT NULL COMMENT '综合结果',
  `missing_material` varchar(20) DEFAULT NULL COMMENT '材料缺失',
  `fraud_risk` varchar(20) DEFAULT NULL COMMENT '信息造假',
  `format_error` varchar(20) DEFAULT NULL COMMENT '格式错误',
  `consistency_check` varchar(20) DEFAULT NULL COMMENT '信息一致性',
  `authenticity_check` varchar(20) DEFAULT NULL COMMENT '证件真伪',
  `review_detail` longtext COMMENT 'AI详细审核报告',
  `review_time` datetime DEFAULT NULL COMMENT '审核时间',
  `add_time` datetime DEFAULT NULL COMMENT '创建时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='AI证明材料智能审核';
