package com.yb.service;

import java.util.Map;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 智能助手导出类工具的统一执行器（一个功能对应一个 tool 名称）
 */
@Component
public class AIChatExportToolExecutor {

    @Autowired
    private StudentTranscriptExportService transcriptExportService;

    @Autowired
    private StudentApplicationExportService applicationExportService;

    @Autowired
    private StudentDisciplinaryExportService disciplinaryExportService;

    @Autowired
    private ScholarshipProjectExportService projectExportService;

    @Autowired
    private ClassTopTranscriptExportService classTopExportService;

    @Autowired
    private AcademicWarningScanService academicWarningScanService;

    public String execute(String functionName, Map<String, Object> args) {
        try {
            return switch (functionName) {
                case "export_student_application_info" -> exportApplication(args);
                case "export_student_disciplinary_records" -> exportDisciplinary(args);
                case "export_scholarship_projects" -> exportProjects(args);
                case "export_student_transcript_enhanced_excel" -> exportEnhancedTranscript(args);
                case "export_class_top_transcripts_excel" -> exportClassTop(args);
                case "send_class_top_transcripts_email" -> sendClassTopEmail(args);
                case "export_academic_warning_students_excel" -> exportAcademicWarning(args);
                default -> null;
            };
        } catch (IllegalArgumentException e) {
            return e.getMessage();
        } catch (Exception e) {
            return "操作失败: " + e.getMessage();
        }
    }

    private String exportApplication(Map<String, Object> args) throws Exception {
        Map<String, String> file = applicationExportService.export(argStr(args, "student_no"), argStr(args, "student_name"));
        return formatExportMessage("申请信息", file);
    }

    private String exportDisciplinary(Map<String, Object> args) throws Exception {
        Map<String, String> file = disciplinaryExportService.export(argStr(args, "student_no"), argStr(args, "student_name"));
        return formatExportMessage("违纪记录", file);
    }

    private String exportProjects(Map<String, Object> args) throws Exception {
        String category = argStr(args, "project_category");
        Map<String, String> file = projectExportService.export(StringUtils.isBlank(category) ? null : category);
        return "奖助学金项目 Excel 已生成。\n"
                + "记录数：" + file.get("recordCount") + "\n"
                + (file.get("projectCategory") != null ? "筛选类别：" + file.get("projectCategory") + "\n" : "")
                + "文件名：" + file.get("fileName") + "\n"
                + "下载地址：" + file.get("downloadApiPath");
    }

    private String exportEnhancedTranscript(Map<String, Object> args) throws Exception {
        Map<String, String> file = transcriptExportService.exportTranscriptEnhancedExcel(
                argStr(args, "student_no"), argStr(args, "student_name"));
        return formatExportMessage("增强版成绩单", file);
    }

    private String exportClassTop(Map<String, Object> args) throws Exception {
        String className = argStr(args, "class_name");
        int topN = parseTopN(args.get("top_n"));
        Map<String, String> file = classTopExportService.exportClassTop(className, topN);
        return "班级成绩前 " + topN + " 名汇总 Excel 已生成。\n"
                + "班级：" + file.get("className") + "\n"
                + "人数：" + file.get("studentCount") + "\n"
                + "文件名：" + file.get("fileName") + "\n"
                + "下载地址：" + file.get("downloadApiPath");
    }

    private String sendClassTopEmail(Map<String, Object> args) throws Exception {
        String className = argStr(args, "class_name");
        int topN = parseTopN(args.get("top_n"));
        return classTopExportService.sendClassTopTranscriptsEmail(className, topN);
    }

    private String exportAcademicWarning(Map<String, Object> args) throws Exception {
        Map<String, String> file = academicWarningScanService.exportExcel(
                argStr(args, "class_name"),
                argStr(args, "department"),
                parseThreshold(args.get("score_threshold")));
        return "学业预警名单 Excel 已生成。\n"
                + "范围：" + (file.get("className") != null ? "班级 " + file.get("className")
                : file.get("department") != null ? "院系 " + file.get("department") : "全库") + "\n"
                + "扫描学生数：" + file.get("scannedStudentCount") + "\n"
                + "预警学生数：" + file.get("warningStudentCount") + "\n"
                + "预警线：" + file.get("threshold") + " 分\n"
                + "明细行数：" + file.get("recordCount") + "\n"
                + "文件名：" + file.get("fileName") + "\n"
                + "下载地址：" + file.get("downloadApiPath");
    }

    private static Double parseThreshold(Object v) {
        if (v == null || v.toString().isBlank()) {
            return null;
        }
        try {
            return Double.parseDouble(v.toString().trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private String formatExportMessage(String label, Map<String, String> file) {
        return label + " Excel 已生成。\n"
                + "学生：" + file.get("studentName") + "（" + file.get("studentNo") + "）\n"
                + (file.get("recordCount") != null ? "记录数：" + file.get("recordCount") + "\n" : "")
                + "文件名：" + file.get("fileName") + "\n"
                + "下载地址：" + file.get("downloadApiPath");
    }

    public static String formatTranscriptExportMessage(String formatLabel, Map<String, String> file) {
        return "成绩单 " + formatLabel + " 已生成。\n"
                + "学生：" + file.get("studentName") + "（" + file.get("studentNo") + "）\n"
                + "文件名：" + file.get("fileName") + "\n"
                + "下载地址：" + file.get("downloadApiPath") + "\n"
                + "也可提供收件邮箱，我将把成绩单作为附件发送。";
    }

    private static String argStr(Map<String, Object> args, String key) {
        Object v = args.get(key);
        return v != null ? v.toString().trim() : "";
    }

    private static int parseTopN(Object v) {
        if (v == null) {
            return 10;
        }
        try {
            int n = Integer.parseInt(v.toString().trim());
            return n > 0 ? n : 10;
        } catch (NumberFormatException e) {
            return 10;
        }
    }
}
