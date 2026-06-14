-- 奖助政策文档表 - 用于RAG检索增强生成
CREATE TABLE IF NOT EXISTS `policy_document` (
    `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
    `title` varchar(200) NOT NULL COMMENT '政策标题',
    `content` longtext NOT NULL COMMENT '政策内容',
    `category` varchar(50) DEFAULT NULL COMMENT '分类: 奖学金/助学金/申请流程/评审标准/发放规则',
    `status` varchar(20) DEFAULT 'active' COMMENT '状态: active/archived',
    `chunk_count` int(11) DEFAULT 0 COMMENT '分块数量',
    `chroma_collection` varchar(100) DEFAULT NULL COMMENT 'ChromaDB集合名称',
    `created_at` timestamp DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` timestamp DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    INDEX `idx_category` (`category`),
    INDEX `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='奖助政策文档';

-- 插入默认政策数据
INSERT INTO `policy_document` (`title`, `content`, `category`, `status`) VALUES
('国家奖学金申请条件',
 '国家奖学金申请条件：\n1. 具有中华人民共和国国籍；\n2. 热爱社会主义祖国，拥护中国共产党的领导；\n3. 遵守宪法和法律，遵守学校规章制度；\n4. 诚实守信，道德品质优良；\n5. 在校期间学习成绩优异，社会实践、创新能力、综合素质等方面特别突出；\n6. 学习成绩排名与综合考评成绩排名均位于前10%（含10%）；\n7. 无任何违纪违规记录。\n\n奖励标准：每人每年8000元。',
 '奖学金', 'active'),

('国家助学金申请条件',
 '国家助学金申请条件：\n1. 具有中华人民共和国国籍；\n2. 热爱社会主义祖国，拥护中国共产党的领导；\n3. 遵守宪法和法律，遵守学校规章制度；\n4. 诚实守信，道德品质优良；\n5. 家庭经济困难，生活俭朴；\n6. 已通过学校家庭经济困难学生认定。\n\n资助标准：\n- 一等助学金：每人每年4000元\n- 二等助学金：每人每年3000元\n- 三等助学金：每人每年2000元\n\n注意：挂科不影响助学金申请资格，但会影响奖学金评审。',
 '助学金', 'active'),

('奖学金申请流程',
 '奖学金申请流程：\n1. 学生登录系统，进入"申请信息"页面；\n2. 选择要申请的奖学金类型，填写申请表；\n3. 上传所需证明材料（成绩单、获奖证书等）；\n4. 提交申请，等待辅导员初审；\n5. 辅导员初审通过后，提交教务处终审；\n6. 终审通过后进行公示（公示期5个工作日）；\n7. 公示无异议后，发放奖学金至学生银行卡。\n\n所需材料：\n- 身份证或学生证复印件\n- 上一学年成绩单\n- 获奖证书复印件（如有）\n- 个人申请书\n- 其他补充材料',
 '申请流程', 'active'),

('助学金申请流程',
 '助学金申请流程：\n1. 学生登录系统，进入"申请信息"页面；\n2. 选择助学金类型，填写家庭经济情况；\n3. 上传贫困证明材料（民政部门出具的贫困证明）；\n4. 上传成绩单（用于综合评估）；\n5. 提交申请，等待辅导员初审；\n6. 辅导员核实家庭情况，给出初审意见；\n7. 教务处终审，确定资助等级；\n8. 公示后发放助学金。\n\n注意：申请材料不完整将被退回，请仔细核对后再提交。',
 '申请流程', 'active'),

('评审标准与规则',
 '奖助学金评审标准：\n1. 学业成绩（占50%）：以教务处提供的学年成绩为准，计算平均分；\n2. 综合素质（占30%）：包括社会实践、志愿服务、学科竞赛等；\n3. 德育表现（占20%）：包括思想政治表现、遵纪守法情况、集体活动参与度等。\n\n一票否决条件：\n- 有考试作弊记录者\n- 受到记过及以上处分者\n- 未按规定完成学费缴纳者（助学贷款除外）\n- 提供虚假材料者\n\n同等条件下优先考虑：\n- 家庭经济特别困难者\n- 参加志愿服务表现突出者\n- 获得省级以上竞赛奖励者',
 '评审标准', 'active'),

('发放规则与时间',
 '奖助学金发放规则：\n1. 公示期结束后15个工作日内完成发放；\n2. 发放至学生在系统中登记的银行卡号；\n3. 奖学金一次性全额发放；\n4. 助学金按学期分两次发放；\n5. 如学生在发放前受到纪律处分，取消当次奖助资格。\n\n发放时间安排：\n- 秋季学期：10月申请，11月评审，12月发放\n- 春季学期：3月申请，4月评审，5月发放\n\n查询方式：登录系统 → 奖金发放页面 → 查看发放状态',
 '发放规则', 'active');
