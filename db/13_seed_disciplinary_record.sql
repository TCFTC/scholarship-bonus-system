-- 补充违纪记录测试数据（可重复执行：按学号+违纪日期去重）
USE `springboot3w7p13w26`;

INSERT INTO `disciplinary_record` (
  `student_no`, `student_name`, `department`, `class_name`,
  `violation_type`, `violation_description`, `violation_date`, `status`
)
SELECT * FROM (
  SELECT '010' AS student_no, '孙悦' AS student_name, '电子信息工程学院' AS department, '体育教育二十七班' AS class_name,
         '旷课' AS violation_type,
         '2025年3月累计旷课达20学时，经辅导员多次谈话教育仍未改正，给予警告处分。' AS violation_description,
         '2025-03-20' AS violation_date, '有效' AS status
  UNION ALL
  SELECT '013', '胡琳', '工学院', '心理学二十四班',
         '旷课',
         '2025年4月连续一周未参加早自习，累计旷课10学时。',
         '2025-04-10', '有效'
  UNION ALL
  SELECT '003', '王浩', '计算机科学与工程学院', '2022级软件工程一班',
         '考试作弊',
         '2025年5月程序设计基础课程期中考试中，使用手机查阅答案，监考老师已取证。',
         '2025-05-08', '有效'
  UNION ALL
  SELECT '020', '韩涛', '艺术学院', '统计学十九班',
         '处分',
         '2024年12月在宿舍使用违规大功率电器，造成线路短路，根据宿舍管理规定给予通报批评。',
         '2024-12-18', '已撤销'
  UNION ALL
  SELECT '202201150101', '云致远', '计算机科学与工程学院', '2022级软件工程一班',
         '其他',
         '2025年9月未经批准擅自组织校外集体活动，存在安全风险，予以批评教育并备案。',
         '2025-09-12', '有效'
) AS seed
WHERE NOT EXISTS (
  SELECT 1 FROM `disciplinary_record` dr
  WHERE dr.student_no = seed.student_no
    AND dr.violation_date = seed.violation_date
    AND dr.violation_type = seed.violation_type
);
