package com.yb.job;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.yb.entity.DisciplinaryRecordEntity;
import com.yb.entity.ExamScoreEntity;
import com.yb.entity.SmartScreeningEntity;
import com.yb.entity.StudentEntity;
import com.yb.service.DisciplinaryRecordService;
import com.yb.service.ExamScoreService;
import com.yb.service.SmartScreeningService;
import com.yb.service.StudentService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 智能筛查批处理：依据成绩、学籍、违纪记录生成 screening_result 数据。
 */
@Service
public class SmartScreeningJobService {

    private static final Logger log = LoggerFactory.getLogger(SmartScreeningJobService.class);

    private final SmartScreeningService smartScreeningService;
    private final StudentService studentService;
    private final ExamScoreService examScoreService;
    private final DisciplinaryRecordService disciplinaryRecordService;

    public SmartScreeningJobService(SmartScreeningService smartScreeningService,
                                    StudentService studentService,
                                    ExamScoreService examScoreService,
                                    DisciplinaryRecordService disciplinaryRecordService) {
        this.smartScreeningService = smartScreeningService;
        this.studentService = studentService;
        this.examScoreService = examScoreService;
        this.disciplinaryRecordService = disciplinaryRecordService;
    }

    @Transactional
    public Map<String, Object> runFullScreening() {
        smartScreeningService.remove(new QueryWrapper<>());

        List<StudentEntity> students = studentService.list(new QueryWrapper<>());
        int passCount = 0;
        int failCount = 0;
        List<SmartScreeningEntity> results = new ArrayList<>();

        for (StudentEntity stu : students) {
            SmartScreeningEntity result = new SmartScreeningEntity();
            result.setStudentNo(stu.getStudentNo());
            result.setStudentName(stu.getStudentName());
            result.setDepartment(stu.getDepartment());
            result.setClassName(stu.getClassName());
            result.setScreeningTime(new Date());

            long examCount = examScoreService.count(
                    new QueryWrapper<ExamScoreEntity>().eq("student_no", stu.getStudentNo()));
            result.setGradeCheck(examCount > 0 ? "通过" : "不通过");

            boolean enrolled = stu.getStudentNo() != null && !stu.getStudentNo().isEmpty()
                    && stu.getStudentName() != null && !stu.getStudentName().isEmpty()
                    && stu.getDepartment() != null && !stu.getDepartment().isEmpty();
            result.setEnrollmentCheck(enrolled ? "通过" : "不通过");

            long discCount = disciplinaryRecordService.count(
                    new QueryWrapper<DisciplinaryRecordEntity>()
                            .eq("student_no", stu.getStudentNo())
                            .eq("status", "有效"));
            result.setDisciplineCheck(discCount == 0 ? "通过" : "不通过");

            boolean overall = "通过".equals(result.getGradeCheck())
                    && "通过".equals(result.getEnrollmentCheck())
                    && "通过".equals(result.getDisciplineCheck());
            result.setOverallResult(overall ? "合格" : "不合格");

            results.add(result);
            if (overall) {
                passCount++;
            } else {
                failCount++;
            }
        }

        if (!results.isEmpty()) {
            smartScreeningService.saveBatch(results);
        }

        Map<String, Object> summary = new HashMap<>();
        summary.put("totalCount", students.size());
        summary.put("passCount", passCount);
        summary.put("failCount", failCount);
        summary.put("savedCount", results.size());
        log.info("智能筛查完成：总计 {} 人，合格 {} 人，不合格 {} 人", students.size(), passCount, failCount);
        return summary;
    }
}
