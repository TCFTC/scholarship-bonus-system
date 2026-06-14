-- AI证明材料智能审核表
CREATE TABLE `certificate_material` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `student_no` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '学号',
  `student_name` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '学生姓名',
  `department` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '院系',
  `class_name` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '班级',
  `certificate_type` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '证件类型: 贫困证明/低保/村委证明/获奖证书',
  `image_path` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '材料图片路径',
  `ocr_text` longtext COLLATE utf8mb4_unicode_ci COMMENT 'OCR提取文本',
  `ocr_status` varchar(20) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT 'OCR状态: 成功/失败',
  `review_status` varchar(20) COLLATE utf8mb4_unicode_ci DEFAULT '待审核' COMMENT '审核状态: 待审核/已审核/审核失败',
  `review_result` varchar(20) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '综合结果: 通过/存疑/不通过',
  `missing_material` varchar(20) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '材料缺失: 正常/缺失',
  `fraud_risk` varchar(20) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '信息造假: 正常/可疑',
  `format_error` varchar(20) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '格式错误: 正常/异常',
  `consistency_check` varchar(20) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '信息一致性: 正常/不一致',
  `authenticity_check` varchar(20) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '证件真伪: 正常/存疑',
  `review_detail` longtext COLLATE utf8mb4_unicode_ci COMMENT 'AI详细审核报告(JSON)',
  `review_time` datetime DEFAULT NULL COMMENT '审核时间',
  `add_time` datetime DEFAULT NULL COMMENT '创建时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='AI证明材料智能审核';
