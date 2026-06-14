SET NAMES utf8mb4;

UPDATE `business_info` SET `project_category` = '奖学金项目' WHERE id IN (1,3,4,5,6);
UPDATE `business_info` SET `project_category` = '助学金项目' WHERE id IN (2,7,8);
UPDATE `business_info` SET `project_category` = '优秀干部' WHERE `amount` = 0 AND (`business_name` LIKE '%干部%' OR `business_name` = '三好学生');
UPDATE `business_info` SET `project_category` = '其他' WHERE `amount` = 0 AND (`business_name` LIKE '%其他%' OR `business_name` LIKE '%评优%');
