package com.yb.service;

import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.ExcelWriter;
import com.alibaba.excel.write.metadata.WriteSheet;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.yb.dto.export.TranscriptEnhancedGradeExcelRow;
import com.yb.dto.transcript.TranscriptGradeExcelRow;
import com.yb.dto.transcript.TranscriptSummaryExcelRow;
import com.yb.entity.ExamScoreEntity;
import com.yb.entity.ExamScoreExcelData;
import com.yb.entity.StudentEntity;
import java.io.ByteArrayOutputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 学生成绩单 Excel 导出（智能助手 / 邮件附件共用）
 */
@Service
public class StudentTranscriptExportService {

    @Autowired
    private ExamScoreService examScoreService;

    @Autowired
    private StudentService studentService;

    @Autowired
    private FileStorageService fileStorageService;

    @Autowired
    private StudentTranscriptPdfBuilder transcriptPdfBuilder;

    @Autowired
    private AiExportFileService exportFileService;

    /**
     * @return map: storagePath, fileName, downloadPath(/springboot/upload/xxx)
     */
    public Map<String, String> exportTranscriptExcel(String studentNo, String studentName) throws IOException {
        ResolvedStudent student = resolveStudent(studentNo, studentName);
        List<ExamScoreEntity> scores = listScores(student.studentNo);

        ClassStats classStats = computeClassStats(student.className, student.studentNo);

        byte[] bytes = buildWorkbookBytes(student, scores, classStats);

        String displayName = sanitizeFileName(student.studentName) + "_" + student.studentNo + "_成绩单.xlsx";
        String storageKey = "transcript_" + student.studentNo + "_" + System.currentTimeMillis() + ".xlsx";
        fileStorageService.saveBytes(storageKey, bytes);

        Map<String, String> result = new HashMap<>();
        result.put("storagePath", "upload/" + storageKey);
        result.put("fileName", displayName);
        result.put("storageKey", storageKey);
        result.put("downloadPath", "/springboot/upload/" + storageKey);
        result.put("downloadApiPath", exportFileService.buildDownloadApiPath(storageKey, displayName));
        result.put("studentNo", student.studentNo);
        result.put("studentName", student.studentName);
        result.put("format", "excel");
        return result;
    }

    /**
     * 增强版成绩单 Excel：含评审意见、资助类型建议、学业预警标识
     */
    public Map<String, String> exportTranscriptEnhancedExcel(String studentNo, String studentName) throws IOException {
        ResolvedStudent student = resolveStudent(studentNo, studentName);
        List<ExamScoreEntity> scores = listScores(student.studentNo);

        List<TranscriptEnhancedGradeExcelRow> rows = new ArrayList<>();
        List<Double> numericScores = new ArrayList<>();
        boolean anyBelow70 = false;
        int idx = 1;
        for (ExamScoreEntity e : scores) {
            Double num = parseScore(e.getScore());
            if (num != null) {
                numericScores.add(num);
                if (num < 70) {
                    anyBelow70 = true;
                }
            }
            TranscriptEnhancedGradeExcelRow row = new TranscriptEnhancedGradeExcelRow();
            row.setIndex(idx++);
            row.setSubject(StringUtils.defaultString(e.getSubject(), ""));
            row.setScore(num);
            row.setReviewOpinion(StringUtils.isNotBlank(e.getRemark()) ? e.getRemark() : "待评审");
            rows.add(row);
        }

        double avg = numericScores.isEmpty() ? 0
                : numericScores.stream().mapToDouble(Double::doubleValue).average().orElse(0);
        String aidSuggestion = suggestAidType(avg, anyBelow70);
        for (TranscriptEnhancedGradeExcelRow row : rows) {
            row.setAidTypeSuggestion(aidSuggestion);
            Double sc = row.getScore();
            row.setAcademicWarning(sc != null && sc < 70 ? "是" : "否");
        }

        byte[] bytes;
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            EasyExcel.write(out, TranscriptEnhancedGradeExcelRow.class).sheet("增强成绩单").doWrite(rows);
            bytes = out.toByteArray();
        }

        String displayName = sanitizeFileName(student.studentName) + "_" + student.studentNo + "_增强成绩单.xlsx";
        String storageKey = "transcript_" + student.studentNo + "_" + System.currentTimeMillis() + "_enhanced.xlsx";
        fileStorageService.saveBytes(storageKey, bytes);

        Map<String, String> result = new HashMap<>();
        result.put("storagePath", "upload/" + storageKey);
        result.put("fileName", displayName);
        result.put("storageKey", storageKey);
        result.put("downloadPath", "/springboot/upload/" + storageKey);
        result.put("downloadApiPath", exportFileService.buildDownloadApiPath(storageKey, displayName));
        result.put("studentNo", student.studentNo);
        result.put("studentName", student.studentName);
        result.put("format", "excel_enhanced");
        return result;
    }

    private static String suggestAidType(double avg, boolean anyBelow70) {
        if (anyBelow70) {
            return "需复核（存在学业预警）";
        }
        if (avg >= 85) {
            return "励志奖学金";
        }
        if (avg >= 70) {
            return "助学金";
        }
        return "需复核";
    }

    /**
     * 导出成绩单 PDF
     */
    public Map<String, String> exportTranscriptPdf(String studentNo, String studentName) throws IOException {
        ResolvedStudent student = resolveStudent(studentNo, studentName);
        List<ExamScoreEntity> scores = listScores(student.studentNo);
        ClassStats classStats = computeClassStats(student.className, student.studentNo);

        Double classAvg = null;
        Integer rank = null;
        Integer total = null;
        Double stdDev = null;
        if (classStats != null) {
            classAvg = classStats.classAverage;
            rank = classStats.rank;
            total = classStats.totalStudents;
            stdDev = classStats.stdDev;
        }

        byte[] bytes = transcriptPdfBuilder.build(
                student.studentNo,
                student.studentName,
                student.department,
                student.className,
                scores,
                classAvg,
                rank,
                total,
                stdDev);

        String displayName = sanitizeFileName(student.studentName) + "_" + student.studentNo + "_成绩单.pdf";
        String storageKey = "transcript_" + student.studentNo + "_" + System.currentTimeMillis() + ".pdf";
        fileStorageService.saveBytes(storageKey, bytes);

        Map<String, String> result = new HashMap<>();
        result.put("storagePath", "upload/" + storageKey);
        result.put("fileName", displayName);
        result.put("storageKey", storageKey);
        result.put("downloadPath", "/springboot/upload/" + storageKey);
        result.put("downloadApiPath", exportFileService.buildDownloadApiPath(storageKey, displayName));
        result.put("studentNo", student.studentNo);
        result.put("studentName", student.studentName);
        result.put("format", "pdf");
        return result;
    }

    /**
     * 成绩单专用下载（仅允许 transcript_ 前缀的 xlsx/pdf）
     */
    public byte[] readTranscriptFileBytes(String fileKey) throws IOException {
        return exportFileService.readExportBytes(fileKey);
    }

    public String buildTranscriptDownloadApiPath(String storageKey, String displayFileName) {
        return exportFileService.buildDownloadApiPath(storageKey, displayFileName);
    }

    private String normalizeTranscriptKey(String fileKey) {
        if (StringUtils.isBlank(fileKey)) {
            throw new IllegalArgumentException("缺少文件参数");
        }
        String key = fileStorageService.normalizeStorageKey(fileKey);
        String lower = key.toLowerCase();
        if (!key.startsWith("transcript_") || (!lower.endsWith(".xlsx") && !lower.endsWith(".pdf"))) {
            throw new IllegalArgumentException("非法的成绩单文件");
        }
        return key;
    }

    public static String transcriptContentType(String storageKey) {
        if (storageKey != null && storageKey.toLowerCase().endsWith(".pdf")) {
            return "application/pdf";
        }
        return "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";
    }

    public byte[] readExportBytes(String storagePath) throws IOException {
        String key = fileStorageService.normalizeStorageKey(storagePath);
        return fileStorageService.readBytesByStoredPath(key);
    }

    private ResolvedStudent resolveStudent(String studentNo, String studentName) {
        String no = studentNo != null ? studentNo.trim() : "";
        String name = studentName != null ? studentName.trim() : "";
        if (no.isEmpty() && name.isEmpty()) {
            throw new IllegalArgumentException("请提供学号或姓名");
        }

        if (!no.isEmpty()) {
            StudentEntity s = studentService.getOne(new QueryWrapper<StudentEntity>().eq("student_no", no).last("LIMIT 1"));
            if (s == null) {
                throw new IllegalArgumentException("未找到学号为 " + no + " 的学生");
            }
            return new ResolvedStudent(s.getStudentNo(), s.getStudentName(), s.getDepartment(), s.getClassName());
        }

        List<StudentEntity> list = studentService.list(new QueryWrapper<StudentEntity>().eq("student_name", name));
        if (list.isEmpty()) {
            throw new IllegalArgumentException("未找到姓名为「" + name + "」的学生");
        }
        if (list.size() > 1) {
            String nos = list.stream().map(StudentEntity::getStudentNo).collect(Collectors.joining("、"));
            throw new IllegalArgumentException("姓名「" + name + "」匹配多名学生：" + nos + "，请提供学号");
        }
        StudentEntity s = list.get(0);
        return new ResolvedStudent(s.getStudentNo(), s.getStudentName(), s.getDepartment(), s.getClassName());
    }

    private List<ExamScoreEntity> listScores(String studentNo) {
        List<ExamScoreEntity> scores = examScoreService.list(
                new QueryWrapper<ExamScoreEntity>().eq("student_no", studentNo).orderByAsc("id"));
        if (scores.isEmpty()) {
            throw new IllegalArgumentException("该学生暂无考试成绩记录");
        }
        return scores;
    }

    private byte[] buildWorkbookBytes(ResolvedStudent student, List<ExamScoreEntity> scores, ClassStats classStats)
            throws IOException {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

        List<TranscriptGradeExcelRow> gradeRows = new ArrayList<>();
        List<Double> numericScores = new ArrayList<>();
        int idx = 1;
        for (ExamScoreEntity e : scores) {
            TranscriptGradeExcelRow row = new TranscriptGradeExcelRow();
            row.setIndex(idx++);
            row.setSubject(StringUtils.defaultString(e.getSubject(), ""));
            row.setRemark(StringUtils.defaultString(e.getRemark(), ""));
            Double num = parseScore(e.getScore());
            row.setScore(num);
            if (num != null) {
                numericScores.add(num);
            }
            gradeRows.add(row);
        }

        double avg = numericScores.isEmpty() ? 0
                : numericScores.stream().mapToDouble(Double::doubleValue).average().orElse(0);
        double max = numericScores.isEmpty() ? 0
                : numericScores.stream().mapToDouble(Double::doubleValue).max().orElse(0);
        double min = numericScores.isEmpty() ? 0
                : numericScores.stream().mapToDouble(Double::doubleValue).min().orElse(0);

        List<TranscriptSummaryExcelRow> summaryRows = new ArrayList<>();
        summaryRows.add(new TranscriptSummaryExcelRow("学号", student.studentNo));
        summaryRows.add(new TranscriptSummaryExcelRow("姓名", student.studentName));
        summaryRows.add(new TranscriptSummaryExcelRow("院系", StringUtils.defaultString(student.department, "—")));
        summaryRows.add(new TranscriptSummaryExcelRow("班级", StringUtils.defaultString(student.className, "—")));
        summaryRows.add(new TranscriptSummaryExcelRow("科目数", String.valueOf(numericScores.size())));
        summaryRows.add(new TranscriptSummaryExcelRow("平均分", String.format("%.1f", avg)));
        summaryRows.add(new TranscriptSummaryExcelRow("最高分", String.format("%.1f", max)));
        summaryRows.add(new TranscriptSummaryExcelRow("最低分", String.format("%.1f", min)));
        if (classStats != null) {
            summaryRows.add(new TranscriptSummaryExcelRow("班级平均分", String.format("%.1f", classStats.classAverage)));
            summaryRows.add(new TranscriptSummaryExcelRow("班级排名", classStats.rank + "/" + classStats.totalStudents));
            summaryRows.add(new TranscriptSummaryExcelRow("班级成绩标准差", String.format("%.1f", classStats.stdDev)));
        }
        summaryRows.add(new TranscriptSummaryExcelRow("导出时间", sdf.format(new Date())));

        List<ExamScoreExcelData> rawRows = scores.stream().map(e -> {
            ExamScoreExcelData dto = new ExamScoreExcelData();
            dto.setStudentNo(e.getStudentNo());
            dto.setStudentName(e.getStudentName());
            dto.setDepartment(e.getDepartment());
            dto.setClassName(e.getClassName());
            dto.setSubject(e.getSubject());
            dto.setScore(e.getScore());
            dto.setRemark(e.getRemark());
            dto.setExamTime(e.getExamTime() != null ? sdf.format(e.getExamTime()) : "");
            return dto;
        }).collect(Collectors.toList());

        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            ExcelWriter writer = EasyExcel.write(out).build();
            WriteSheet sheet1 = EasyExcel.writerSheet(0, "成绩单").head(TranscriptGradeExcelRow.class).build();
            WriteSheet sheet2 = EasyExcel.writerSheet(1, "统计摘要").head(TranscriptSummaryExcelRow.class).build();
            WriteSheet sheet3 = EasyExcel.writerSheet(2, "原始数据").head(ExamScoreExcelData.class).build();
            writer.write(gradeRows, sheet1);
            writer.write(summaryRows, sheet2);
            writer.write(rawRows, sheet3);
            writer.finish();
            return out.toByteArray();
        }
    }

    private ClassStats computeClassStats(String className, String studentNo) {
        if (StringUtils.isBlank(className)) {
            return null;
        }
        List<ExamScoreEntity> classScores = examScoreService.list(
                new QueryWrapper<ExamScoreEntity>().eq("class_name", className.trim()));
        if (classScores.isEmpty()) {
            return null;
        }

        Map<String, List<Double>> byStudent = new LinkedHashMap<>();
        for (ExamScoreEntity s : classScores) {
            Double v = parseScore(s.getScore());
            if (v == null || StringUtils.isBlank(s.getStudentNo())) {
                continue;
            }
            byStudent.computeIfAbsent(s.getStudentNo().trim(), k -> new ArrayList<>()).add(v);
        }

        Map<String, Double> averages = new LinkedHashMap<>();
        for (Map.Entry<String, List<Double>> e : byStudent.entrySet()) {
            double avg = e.getValue().stream().mapToDouble(Double::doubleValue).average().orElse(0);
            averages.put(e.getKey(), avg);
        }
        if (averages.isEmpty()) {
            return null;
        }

        List<Map.Entry<String, Double>> sorted = averages.entrySet().stream()
                .sorted((a, b) -> Double.compare(b.getValue(), a.getValue()))
                .collect(Collectors.toList());

        int rank = 1;
        for (Map.Entry<String, Double> e : sorted) {
            if (e.getKey().equals(studentNo)) {
                break;
            }
            rank++;
        }

        double classAvg = averages.values().stream().mapToDouble(Double::doubleValue).average().orElse(0);
        double variance = averages.values().stream()
                .mapToDouble(v -> (v - classAvg) * (v - classAvg))
                .average().orElse(0);
        double stdDev = Math.sqrt(variance);

        ClassStats stats = new ClassStats();
        stats.classAverage = classAvg;
        stats.stdDev = stdDev;
        stats.rank = rank;
        stats.totalStudents = sorted.size();
        return stats;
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

    private static String sanitizeFileName(String name) {
        if (StringUtils.isBlank(name)) {
            return "学生";
        }
        return name.replaceAll("[\\\\/:*?\"<>|]", "_").trim();
    }

    private static class ResolvedStudent {
        final String studentNo;
        final String studentName;
        final String department;
        final String className;

        ResolvedStudent(String studentNo, String studentName, String department, String className) {
            this.studentNo = studentNo;
            this.studentName = studentName;
            this.department = department;
            this.className = className;
        }
    }

    private static class ClassStats {
        double classAverage;
        double stdDev;
        int rank;
        int totalStudents;
    }
}
