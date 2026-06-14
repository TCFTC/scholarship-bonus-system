package com.yb.service;

import com.alibaba.excel.EasyExcel;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.yb.dto.export.AcademicWarningExcelRow;
import com.yb.entity.ExamScoreEntity;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 学业预警扫描：识别存在单科成绩低于阈值的学生（默认 70 分）
 */
@Service
public class AcademicWarningScanService {

    public static final double DEFAULT_THRESHOLD = 70.0;

    @Autowired
    private ExamScoreService examScoreService;

    @Autowired
    private AiExportFileService exportFileService;

    public ScanResult scan(String className, String department, Double scoreThreshold) {
        double threshold = scoreThreshold != null && scoreThreshold > 0 ? scoreThreshold : DEFAULT_THRESHOLD;

        QueryWrapper<ExamScoreEntity> wrapper = new QueryWrapper<>();
        if (StringUtils.isNotBlank(className)) {
            wrapper.eq("class_name", className.trim());
        }
        if (StringUtils.isNotBlank(department)) {
            wrapper.eq("department", department.trim());
        }
        wrapper.orderByAsc("class_name", "student_no", "id");

        List<ExamScoreEntity> allScores = examScoreService.list(wrapper);
        if (allScores.isEmpty()) {
            String scope = describeScope(className, department);
            throw new IllegalArgumentException("未找到" + scope + "的考试成绩记录");
        }

        Map<String, StudentWarning> byStudent = new LinkedHashMap<>();
        int scannedStudents = 0;

        Map<String, List<ExamScoreEntity>> grouped = allScores.stream()
                .filter(s -> StringUtils.isNotBlank(s.getStudentNo()))
                .collect(Collectors.groupingBy(s -> s.getStudentNo().trim(), LinkedHashMap::new, Collectors.toList()));

        scannedStudents = grouped.size();

        for (Map.Entry<String, List<ExamScoreEntity>> entry : grouped.entrySet()) {
            List<ExamScoreEntity> scores = entry.getValue();
            ExamScoreEntity first = scores.get(0);
            List<FailingSubject> failing = new ArrayList<>();

            for (ExamScoreEntity e : scores) {
                Double num = parseScore(e.getScore());
                if (num != null && num < threshold) {
                    failing.add(new FailingSubject(
                            StringUtils.defaultString(e.getSubject(), "未知科目"),
                            num));
                }
            }

            if (!failing.isEmpty()) {
                StudentWarning w = new StudentWarning();
                w.studentNo = entry.getKey();
                w.studentName = StringUtils.defaultString(first.getStudentName(), entry.getKey());
                w.department = StringUtils.defaultString(first.getDepartment(), "");
                w.className = StringUtils.defaultString(first.getClassName(), "");
                w.failingSubjects = failing;
                byStudent.put(entry.getKey(), w);
            }
        }

        ScanResult result = new ScanResult();
        result.threshold = threshold;
        result.className = StringUtils.trimToNull(className);
        result.department = StringUtils.trimToNull(department);
        result.scannedStudentCount = scannedStudents;
        result.warningStudentCount = byStudent.size();
        result.students = new ArrayList<>(byStudent.values());
        return result;
    }

    public String formatScanReport(ScanResult result, int maxList) {
        StringBuilder sb = new StringBuilder();
        sb.append("学业预警扫描完成（单科低于 ").append(String.format("%.0f", result.threshold)).append(" 分）\n");
        sb.append("范围：").append(describeScope(result.className, result.department)).append("\n");
        sb.append("扫描学生数：").append(result.scannedStudentCount).append("\n");
        sb.append("预警学生数：").append(result.warningStudentCount).append("\n\n");

        if (result.warningStudentCount == 0) {
            sb.append("未发现学业预警学生。");
            return sb.toString();
        }

        int limit = maxList > 0 ? maxList : 50;
        int shown = 0;
        for (StudentWarning w : result.students) {
            if (shown >= limit) {
                sb.append("\n… 另有 ").append(result.warningStudentCount - limit)
                        .append(" 名预警学生未列出，可调用 export_academic_warning_students_excel 导出完整名单。");
                break;
            }
            sb.append("【").append(w.studentName).append("】").append(w.studentNo)
                    .append("（").append(w.className).append("）\n");
            for (FailingSubject f : w.failingSubjects) {
                sb.append("  - ").append(f.subject).append(": ").append(String.format("%.1f", f.score)).append(" 分\n");
            }
            shown++;
        }
        return sb.toString();
    }

    public Map<String, String> exportExcel(String className, String department, Double scoreThreshold) throws IOException {
        ScanResult result = scan(className, department, scoreThreshold);

        List<AcademicWarningExcelRow> rows = new ArrayList<>();
        for (StudentWarning w : result.students) {
            for (FailingSubject f : w.failingSubjects) {
                AcademicWarningExcelRow row = new AcademicWarningExcelRow();
                row.setStudentNo(w.studentNo);
                row.setStudentName(w.studentName);
                row.setDepartment(w.department);
                row.setClassName(w.className);
                row.setSubject(f.subject);
                row.setScore(f.score);
                row.setThreshold(result.threshold);
                row.setRemark("单科低于预警线");
                rows.add(row);
            }
        }

        if (rows.isEmpty()) {
            AcademicWarningExcelRow empty = new AcademicWarningExcelRow();
            empty.setRemark("本次扫描未发现学业预警学生");
            rows.add(empty);
        }

        byte[] bytes;
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            EasyExcel.write(out, AcademicWarningExcelRow.class).sheet("学业预警名单").doWrite(rows);
            bytes = out.toByteArray();
        }

        String scopeSuffix = buildScopeSuffix(className, department);
        String displayName = "学业预警名单" + scopeSuffix + ".xlsx";
        String storageKey = "warning_" + System.currentTimeMillis() + ".xlsx";
        exportFileService.saveBytes(storageKey, bytes);

        Map<String, String> extra = new HashMap<>();
        extra.put("exportType", "academic_warning");
        extra.put("scannedStudentCount", String.valueOf(result.scannedStudentCount));
        extra.put("warningStudentCount", String.valueOf(result.warningStudentCount));
        extra.put("threshold", String.format("%.0f", result.threshold));
        if (result.className != null) {
            extra.put("className", result.className);
        }
        if (result.department != null) {
            extra.put("department", result.department);
        }
        extra.put("recordCount", String.valueOf(rows.size()));
        return exportFileService.saveAndPackage(storageKey, displayName, extra);
    }

    private static String describeScope(String className, String department) {
        if (StringUtils.isNotBlank(className)) {
            return "班级「" + className.trim() + "」";
        }
        if (StringUtils.isNotBlank(department)) {
            return "院系「" + department.trim() + "」";
        }
        return "全库";
    }

    private static String buildScopeSuffix(String className, String department) {
        if (StringUtils.isNotBlank(className)) {
            return "_" + AiExportFileService.sanitizeFileName(className);
        }
        if (StringUtils.isNotBlank(department)) {
            return "_" + AiExportFileService.sanitizeFileName(department);
        }
        return "_全库";
    }

    private static Double parseScore(String scoreStr) {
        if (StringUtils.isBlank(scoreStr)) {
            return null;
        }
        try {
            return Double.parseDouble(scoreStr.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public static class ScanResult {
        public double threshold;
        public String className;
        public String department;
        public int scannedStudentCount;
        public int warningStudentCount;
        public List<StudentWarning> students = new ArrayList<>();
    }

    public static class StudentWarning {
        public String studentNo;
        public String studentName;
        public String department;
        public String className;
        public List<FailingSubject> failingSubjects = new ArrayList<>();
    }

    public static class FailingSubject {
        public final String subject;
        public final double score;

        public FailingSubject(String subject, double score) {
            this.subject = subject;
            this.score = score;
        }
    }
}
