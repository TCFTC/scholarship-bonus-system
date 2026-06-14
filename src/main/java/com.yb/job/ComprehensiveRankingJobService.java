package com.yb.job;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.yb.entity.ComprehensiveRankingEntity;
import com.yb.entity.ExamScoreEntity;
import com.yb.entity.StudentEntity;
import com.yb.service.ComprehensiveRankingService;
import com.yb.service.ExamScoreService;
import com.yb.service.StudentService;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 综合排名批处理：汇总全部考试成绩，按班级计算平均分并排序写入 comprehensive_ranking。
 */
@Service
public class ComprehensiveRankingJobService {

    private static final Logger log = LoggerFactory.getLogger(ComprehensiveRankingJobService.class);

    private final ComprehensiveRankingService comprehensiveRankingService;
    private final ExamScoreService examScoreService;
    private final StudentService studentService;

    public ComprehensiveRankingJobService(ComprehensiveRankingService comprehensiveRankingService,
                                          ExamScoreService examScoreService,
                                          StudentService studentService) {
        this.comprehensiveRankingService = comprehensiveRankingService;
        this.examScoreService = examScoreService;
        this.studentService = studentService;
    }

    @Transactional
    public Map<String, Object> runFullRanking() {
        List<ExamScoreEntity> examScores = examScoreService.list(new QueryWrapper<>());
        Map<String, StudentAggregate> aggregates = new LinkedHashMap<>();

        for (ExamScoreEntity examScore : examScores) {
            if (examScore == null || StringUtils.isBlank(examScore.getStudentNo())) {
                continue;
            }
            Double scoreValue = parseScore(examScore.getScore());
            if (scoreValue == null) {
                continue;
            }

            StudentAggregate aggregate = aggregates.computeIfAbsent(
                    examScore.getStudentNo().trim(),
                    key -> new StudentAggregate(examScore));
            aggregate.merge(examScore, scoreValue);
        }

        Map<String, StudentEntity> studentCache = new HashMap<>();
        for (StudentEntity student : studentService.list(new QueryWrapper<>())) {
            if (student != null && StringUtils.isNotBlank(student.getStudentNo())) {
                studentCache.put(student.getStudentNo().trim(), student);
            }
        }

        Map<String, List<StudentAggregate>> classGroups = new LinkedHashMap<>();
        for (StudentAggregate aggregate : aggregates.values()) {
            StudentEntity student = studentCache.get(aggregate.studentNo);
            if (student != null) {
                aggregate.applyStudent(student);
            }
            classGroups.computeIfAbsent(aggregate.classKey(), key -> new ArrayList<>()).add(aggregate);
        }

        comprehensiveRankingService.remove(new QueryWrapper<>());

        List<ComprehensiveRankingEntity> rankings = new ArrayList<>();
        for (List<StudentAggregate> classGroup : classGroups.values()) {
            classGroup.sort(Comparator
                    .comparingDouble(StudentAggregate::averageScore).reversed()
                    .thenComparing(aggregate -> aggregate.studentNo));
            int rank = 1;
            for (StudentAggregate aggregate : classGroup) {
                ComprehensiveRankingEntity ranking = aggregate.toEntity();
                ranking.setRanking(rank++);
                ranking.setAddTime(new Date());
                rankings.add(ranking);
            }
        }

        if (!rankings.isEmpty()) {
            comprehensiveRankingService.saveBatch(rankings);
        }

        Map<String, Object> summary = new HashMap<>();
        summary.put("examCount", examScores.size());
        summary.put("studentCount", aggregates.size());
        summary.put("classCount", classGroups.size());
        summary.put("savedCount", rankings.size());
        log.info("综合排名生成完成：成绩 {} 条，学生 {} 人，班级 {} 个，写入 {} 条",
                examScores.size(), aggregates.size(), classGroups.size(), rankings.size());
        return summary;
    }

    private static Double parseScore(String score) {
        if (StringUtils.isBlank(score)) {
            return null;
        }
        try {
            return Double.parseDouble(score.trim());
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    private static final class StudentAggregate {
        private String studentNo;
        private String studentName;
        private String department;
        private String className;
        private String avatar;
        private String counselorAccount;
        private String counselorName;
        private double scoreSum;
        private int scoreCount;

        private StudentAggregate(ExamScoreEntity seed) {
            this.studentNo = StringUtils.defaultString(seed.getStudentNo()).trim();
            this.studentName = seed.getStudentName();
            this.department = seed.getDepartment();
            this.className = seed.getClassName();
            this.avatar = seed.getAvatar();
            this.counselorAccount = seed.getCounselorAccount();
            this.counselorName = seed.getCounselorName();
        }

        private void merge(ExamScoreEntity examScore, double scoreValue) {
            if (StringUtils.isBlank(studentName) && StringUtils.isNotBlank(examScore.getStudentName())) {
                studentName = examScore.getStudentName();
            }
            if (StringUtils.isBlank(department) && StringUtils.isNotBlank(examScore.getDepartment())) {
                department = examScore.getDepartment();
            }
            if (StringUtils.isBlank(className) && StringUtils.isNotBlank(examScore.getClassName())) {
                className = examScore.getClassName();
            }
            if (StringUtils.isBlank(avatar) && StringUtils.isNotBlank(examScore.getAvatar())) {
                avatar = examScore.getAvatar();
            }
            if (StringUtils.isBlank(counselorAccount) && StringUtils.isNotBlank(examScore.getCounselorAccount())) {
                counselorAccount = examScore.getCounselorAccount();
            }
            if (StringUtils.isBlank(counselorName) && StringUtils.isNotBlank(examScore.getCounselorName())) {
                counselorName = examScore.getCounselorName();
            }
            scoreSum += scoreValue;
            scoreCount++;
        }

        private void applyStudent(StudentEntity student) {
            if (StringUtils.isBlank(studentName)) {
                studentName = student.getStudentName();
            }
            if (StringUtils.isBlank(department)) {
                department = student.getDepartment();
            }
            if (StringUtils.isBlank(className)) {
                className = student.getClassName();
            }
            if (StringUtils.isBlank(avatar)) {
                avatar = student.getAvatar();
            }
        }

        private double averageScore() {
            return scoreCount == 0 ? 0D : scoreSum / scoreCount;
        }

        private String classKey() {
            return StringUtils.defaultString(department) + "||" + StringUtils.defaultString(className);
        }

        private ComprehensiveRankingEntity toEntity() {
            ComprehensiveRankingEntity entity = new ComprehensiveRankingEntity();
            entity.setStudentNo(studentNo);
            entity.setStudentName(studentName);
            entity.setDepartment(department);
            entity.setClassName(className);
            entity.setAvatar(avatar);
            entity.setCounselorAccount(counselorAccount);
            entity.setCounselorName(counselorName);
            entity.setCredit((double) scoreCount);
            entity.setScore(averageScore());
            return entity;
        }
    }
}
