package com.yb.service;

import com.alibaba.excel.EasyExcel;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.yb.entity.ApplicationInfoEntity;
import com.yb.entity.ExamScoreEntity;
import com.yb.utils.EmailUtil;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ClassTopTranscriptExportService {

    @Autowired
    private ExamScoreService examScoreService;

    @Autowired
    private ApplicationInfoService applicationInfoService;

    @Autowired
    private StudentTranscriptExportService transcriptExportService;

    @Autowired
    private AiExportFileService exportFileService;

    @Autowired
    private EmailUtil emailUtil;

    public Map<String, String> exportClassTop(String className, int topN) throws IOException {
        if (StringUtils.isBlank(className)) {
            throw new IllegalArgumentException("请提供班级名称");
        }
        if (topN < 1) {
            topN = 10;
        }

        List<ExamScoreEntity> classScores = examScoreService.list(
                new QueryWrapper<ExamScoreEntity>().eq("class_name", className.trim()));
        if (classScores.isEmpty()) {
            throw new IllegalArgumentException("未找到班级「" + className + "」的考试成绩");
        }

        Map<String, List<Double>> scoresByStudent = new LinkedHashMap<>();
        Map<String, String> nameByStudent = new LinkedHashMap<>();
        Map<String, Map<String, Double>> subjectScoresByStudent = new LinkedHashMap<>();

        for (ExamScoreEntity s : classScores) {
            if (StringUtils.isBlank(s.getStudentNo())) {
                continue;
            }
            String no = s.getStudentNo().trim();
            nameByStudent.putIfAbsent(no, StringUtils.defaultString(s.getStudentName(), no));
            Double v = parseScore(s.getScore());
            if (v != null) {
                scoresByStudent.computeIfAbsent(no, k -> new ArrayList<>()).add(v);
                subjectScoresByStudent
                        .computeIfAbsent(no, k -> new LinkedHashMap<>())
                        .put(StringUtils.defaultString(s.getSubject(), "科目"), v);
            }
        }

        List<StudentRank> ranked = scoresByStudent.entrySet().stream()
                .map(e -> {
                    double avg = e.getValue().stream().mapToDouble(Double::doubleValue).average().orElse(0);
                    return new StudentRank(e.getKey(), nameByStudent.get(e.getKey()), avg, subjectScoresByStudent.get(e.getKey()));
                })
                .sorted(Comparator.comparingDouble(StudentRank::avg).reversed())
                .limit(topN)
                .collect(Collectors.toList());

        if (ranked.isEmpty()) {
            throw new IllegalArgumentException("班级「" + className + "」无有效成绩数据");
        }

        int totalStudents = scoresByStudent.size();
        int top10Threshold = Math.max(1, (int) Math.ceil(totalStudents * 0.1));

        Set<String> subjects = new LinkedHashSet<>();
        ranked.forEach(r -> subjects.addAll(r.subjectScores.keySet()));

        List<List<String>> head = new ArrayList<>();
        head.add(List.of("姓名"));
        head.add(List.of("学号"));
        for (String sub : subjects) {
            head.add(List.of(sub));
        }
        head.add(List.of("平均分"));
        head.add(List.of("排名"));
        head.add(List.of("前10%标识"));

        List<List<Object>> data = new ArrayList<>();
        int rank = 1;
        for (StudentRank r : ranked) {
            List<Object> row = new ArrayList<>();
            row.add(r.studentName);
            row.add(r.studentNo);
            for (String sub : subjects) {
                Double sc = r.subjectScores.get(sub);
                row.add(sc != null ? sc : "");
            }
            row.add(String.format("%.1f", r.avg));
            row.add(rank);
            row.add(rank <= top10Threshold ? "是" : "否");
            data.add(row);
            rank++;
        }

        byte[] bytes;
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            EasyExcel.write(out).head(head).sheet("班级成绩前" + topN + "名").doWrite(data);
            bytes = out.toByteArray();
        }

        String safeClass = AiExportFileService.sanitizeFileName(className);
        String displayName = safeClass + "_前" + topN + "名成绩汇总.xlsx";
        String storageKey = "class_top_" + System.currentTimeMillis() + ".xlsx";
        exportFileService.saveBytes(storageKey, bytes);

        Map<String, String> extra = new java.util.HashMap<>();
        extra.put("className", className.trim());
        extra.put("topN", String.valueOf(topN));
        extra.put("exportType", "class_top");
        extra.put("studentCount", String.valueOf(ranked.size()));
        return exportFileService.saveAndPackage(storageKey, displayName, extra);
    }

    /**
     * 向班级前 N 名学生群发成绩单 Excel（邮箱取自其最近一条申请记录）
     */
    public String sendClassTopTranscriptsEmail(String className, int topN) throws IOException {
        if (StringUtils.isBlank(className)) {
            throw new IllegalArgumentException("请提供班级名称");
        }
        if (topN < 1) {
            topN = 10;
        }

        List<ExamScoreEntity> classScores = examScoreService.list(
                new QueryWrapper<ExamScoreEntity>().eq("class_name", className.trim()));
        Map<String, List<Double>> scoresByStudent = new LinkedHashMap<>();
        for (ExamScoreEntity s : classScores) {
            if (StringUtils.isBlank(s.getStudentNo())) {
                continue;
            }
            Double v = parseScore(s.getScore());
            if (v != null) {
                scoresByStudent.computeIfAbsent(s.getStudentNo().trim(), k -> new ArrayList<>()).add(v);
            }
        }

        List<String> topStudentNos = scoresByStudent.entrySet().stream()
                .map(e -> Map.entry(e.getKey(),
                        e.getValue().stream().mapToDouble(Double::doubleValue).average().orElse(0)))
                .sorted((a, b) -> Double.compare(b.getValue(), a.getValue()))
                .limit(topN)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());

        if (topStudentNos.isEmpty()) {
            throw new IllegalArgumentException("班级「" + className + "」无有效成绩数据");
        }

        int success = 0;
        int skipped = 0;
        StringBuilder failed = new StringBuilder();
        for (String studentNo : topStudentNos) {
            String email = resolveStudentEmail(studentNo);
            if (StringUtils.isBlank(email)) {
                skipped++;
                failed.append(studentNo).append("(无邮箱); ");
                continue;
            }
            try {
                Map<String, String> file = transcriptExportService.exportTranscriptExcel(studentNo, null);
                byte[] bytes = transcriptExportService.readExportBytes(file.get("storagePath"));
                String subject = "【奖助学金管理系统】成绩单 - " + file.get("studentName");
                String body = "<p>您好，</p><p>附件为您的成绩单，请查收。</p>";
                if (emailUtil.sendEmailWithAttachment(email, subject, body, bytes, file.get("fileName"))) {
                    success++;
                } else {
                    failed.append(studentNo).append("(发送失败); ");
                }
            } catch (Exception e) {
                failed.append(studentNo).append("(").append(e.getMessage()).append("); ");
            }
        }

        return "班级「" + className + "」前 " + topN + " 名成绩单邮件：成功 " + success + " 封，跳过/失败 "
                + (topStudentNos.size() - success) + " 封。"
                + (failed.length() > 0 ? "\n详情：" + failed : "");
    }

    private String resolveStudentEmail(String studentNo) {
        ApplicationInfoEntity app = applicationInfoService.getOne(
                new QueryWrapper<ApplicationInfoEntity>()
                        .eq("student_no", studentNo)
                        .isNotNull("student_email")
                        .ne("student_email", "")
                        .orderByDesc("application_time")
                        .last("LIMIT 1"));
        if (app != null && StringUtils.isNotBlank(app.getStudentEmail())) {
            return app.getStudentEmail().trim();
        }
        return null;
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

    private record StudentRank(String studentNo, String studentName, double avg, Map<String, Double> subjectScores) {}
}
