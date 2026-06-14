-- 奖助学金/优秀干部等申请分类
ALTER TABLE `business_info`
    ADD COLUMN `project_category` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '项目类别' AFTER `business_name`;

ALTER TABLE `application_info`
    ADD COLUMN `application_category` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '申请类别' AFTER `business_name`;

UPDATE `business_info` SET `project_category` = '奖学金项目' WHERE `business_name` IN (
    '国家奖学金','校级一等奖学金','校级二等奖学金','校级三等奖学金','社会捐赠奖学金'
);
UPDATE `business_info` SET `project_category` = '助学金项目' WHERE `business_name` IN (
    '国家励志奖学金','专项助学金','临时困难补助'
);

INSERT INTO `business_info` (`add_time`, `business_name`, `project_category`, `amount`, `required_file`, `storeup_count`)
SELECT NOW(), '校级优秀学生干部', '优秀干部', 0, '申请表、事迹材料', 0 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `business_info` WHERE `business_name` = '校级优秀学生干部');

INSERT INTO `business_info` (`add_time`, `business_name`, `project_category`, `amount`, `required_file`, `storeup_count`)
SELECT NOW(), '院级优秀学生干部', '优秀干部', 0, '申请表、事迹材料', 0 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `business_info` WHERE `business_name` = '院级优秀学生干部');

INSERT INTO `business_info` (`add_time`, `business_name`, `project_category`, `amount`, `required_file`, `storeup_count`)
SELECT NOW(), '三好学生', '优秀干部', 0, '申请表、成绩单', 0 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `business_info` WHERE `business_name` = '三好学生');

INSERT INTO `business_info` (`add_time`, `business_name`, `project_category`, `amount`, `required_file`, `storeup_count`)
SELECT NOW(), '其他评优项目', '其他', 0, '按通知提交材料', 0 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `business_info` WHERE `business_name` = '其他评优项目');

INSERT INTO `business_info` (`add_time`, `business_name`, `project_category`, `amount`, `required_file`, `storeup_count`)
SELECT NOW(), '特殊困难补助（其他）', '其他', 0, '证明材料', 0 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `business_info` WHERE `business_name` = '特殊困难补助（其他）');
