-- 修复界面出现「?」的乱码数据（UTF-8 误存/导入错误）
-- 在 springboot3w7p13w26 库执行：mysql ... < db/09_fix_garbled_question_marks.sql

SET NAMES utf8mb4;

-- 奖助学金项目类别与名称
UPDATE `business_info` SET `project_category` = '奖学金项目' WHERE id IN (1,3,4,5,6);
UPDATE `business_info` SET `project_category` = '助学金项目' WHERE id IN (2,7,8);
UPDATE `business_info` SET `project_category` = '优秀干部' WHERE id IN (9,10,11);
UPDATE `business_info` SET `project_category` = '其他' WHERE id IN (12,13);
UPDATE `business_info` SET `project_category` = '优秀干部' WHERE id IN (15,16);
UPDATE `business_info` SET `project_category` = '其他' WHERE id IN (17,18);

UPDATE `business_info` SET `business_name` = '国家奖学金' WHERE id = 1;
UPDATE `business_info` SET `business_name` = '国家励志奖学金' WHERE id = 2;
UPDATE `business_info` SET `business_name` = '校级一等奖学金' WHERE id = 3;
UPDATE `business_info` SET `business_name` = '校级二等奖学金' WHERE id = 4;
UPDATE `business_info` SET `business_name` = '校级三等奖学金' WHERE id = 5;
UPDATE `business_info` SET `business_name` = '社会捐赠奖学金' WHERE id = 6;
UPDATE `business_info` SET `business_name` = '专项助学金' WHERE id = 7;
UPDATE `business_info` SET `business_name` = '临时困难补助' WHERE id = 8;

-- 含问号或典型乱码片段的文本字段
UPDATE `users` SET `role` = '管理员' WHERE `username` = 'admin' AND (`role` LIKE '%?%' OR `role` IS NULL OR `role` = '');
UPDATE `student` SET `department` = '信息与通信工程学院'
WHERE `department` LIKE '%?%' OR `department` REGEXP '[淇¢℃‰″闄]';
UPDATE `counselor` SET `department` = '信息与通信工程学院'
WHERE `department` LIKE '%?%' OR `department` REGEXP '[淇¢℃‰″闄]';
UPDATE `review_vote` SET `department` = '信息与通信工程学院'
WHERE `department` LIKE '%?%' OR `department` REGEXP '[淇¢℃‰″闄]';
UPDATE `application_info` SET `department` = '信息与通信工程学院'
WHERE `department` LIKE '%?%' OR `department` REGEXP '[淇¢℃‰″闄]';

-- 同步辅导员姓名（乱码时显示为 ?）
UPDATE `review_vote` v
INNER JOIN `counselor` c ON v.`counselor_account` = c.`counselor_account`
SET v.`counselor_name` = c.`counselor_name`
WHERE v.`counselor_account` IS NOT NULL AND v.`counselor_account` <> ''
  AND (v.`counselor_name` LIKE '%?%' OR v.`counselor_name` IS NULL OR v.`counselor_name` = '');

SELECT 'garbled fix done' AS result;
