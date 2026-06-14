-- 唐乘风（学号 202201150129）考试成绩：避免各科均为 100 分，便于演示
UPDATE exam_score SET score = '82' WHERE student_no = '202201150129' AND subject = '高等数学';
UPDATE exam_score SET score = '78' WHERE student_no = '202201150129' AND subject = '大学英语';
UPDATE exam_score SET score = '85' WHERE student_no = '202201150129' AND subject = '大学物理';
UPDATE exam_score SET score = '88' WHERE student_no = '202201150129' AND subject = '线性代数';
UPDATE exam_score SET score = '92' WHERE student_no = '202201150129' AND subject = '程序设计基础';
UPDATE exam_score SET score = '86' WHERE student_no = '202201150129' AND subject = '软件工程导论';

-- 综合排名表中的汇总成绩（约等于各科平均）
UPDATE comprehensive_ranking SET score = '85' WHERE student_no = '202201150129';
