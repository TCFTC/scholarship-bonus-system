package com.yb.service.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.yb.config.AIConfig;
import com.yb.entity.ChatMemoryEntity;
import com.yb.service.*;
import com.yb.utils.EmailUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Service("aiChatService")
public class AIChatServiceImpl implements AIChatService {

    private static final int MAX_MEMORY = 20;
    private static final String COLLECTION_NAME = "scholarship_policies";

    private final AIConfig aiConfig;
    private final ChatMemoryService chatMemoryService;
    private final RAGService ragService;
    private final ExamScoreService examScoreService;
    private final StudentService studentService;
    private final StudentTranscriptExportService transcriptExportService;
    private final AIChatExportToolExecutor exportToolExecutor;
    private final AcademicWarningScanService academicWarningScanService;
    private final EmailUtil emailUtil;

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final HttpClient httpClient = HttpClient.newHttpClient();
    private final ExecutorService executor = Executors.newCachedThreadPool();

    public AIChatServiceImpl(AIConfig aiConfig, ChatMemoryService chatMemoryService,
                             RAGService ragService, ExamScoreService examScoreService,
                             StudentService studentService,
                             StudentTranscriptExportService transcriptExportService,
                             AIChatExportToolExecutor exportToolExecutor,
                             AcademicWarningScanService academicWarningScanService,
                             EmailUtil emailUtil) {
        this.aiConfig = aiConfig;
        this.chatMemoryService = chatMemoryService;
        this.ragService = ragService;
        this.examScoreService = examScoreService;
        this.studentService = studentService;
        this.transcriptExportService = transcriptExportService;
        this.exportToolExecutor = exportToolExecutor;
        this.academicWarningScanService = academicWarningScanService;
        this.emailUtil = emailUtil;
    }

    @Override
    public SseEmitter chatStream(String sessionId, Long userId, String userRole, String message) {
        SseEmitter emitter = new SseEmitter(300_000L); // 5 min timeout

        executor.execute(() -> {
            try {
                // 1. Save user message
                chatMemoryService.saveMessage(sessionId, userId, userRole, "user", message);

                // 2. Build messages with history and RAG context
                List<Map<String, Object>> messages = buildMessages(sessionId, userId, userRole, message);

                // 3. Get tools (only for counselor/admin)
                List<Map<String, Object>> tools = buildTools(userRole);

                // 4. First call - non-streaming to check for tool calls
                Map<String, Object> firstResponse = callLLM(messages, tools, false);
                List<Map<String, Object>> toolCalls = extractToolCalls(firstResponse);

                if (!toolCalls.isEmpty()) {
                    // Execute tool calls
                    for (Map<String, Object> tc : toolCalls) {
                        String fnName = (String) ((Map<String, Object>) tc.get("function")).get("name");
                        String fnArgs = (String) ((Map<String, Object>) tc.get("function")).get("arguments");
                        String toolResult = executeToolCall(fnName, fnArgs);

                        messages.add(Map.of("role", "tool", "tool_call_id", tc.get("id"),
                                "content", toolResult));
                        chatMemoryService.saveToolCall(sessionId, userId, userRole, fnName, toolResult);
                    }

                    // Add assistant message with tool calls
                    Map<String, Object> assistantMsg = new HashMap<>();
                    assistantMsg.put("role", "assistant");
                    assistantMsg.put("content", firstResponse.get("content") != null ?
                            firstResponse.get("content").toString() : "");
                    assistantMsg.put("tool_calls", toolCalls);
                    messages.add(assistantMsg);

                    // Second call with streaming
                    streamResponse(messages, emitter, sessionId, userId, userRole);
                } else {
                    // No tool calls, stream the content from first response
                    String content = extractContent(firstResponse);
                    emitter.send(SseEmitter.event().name("message").data(content));
                    chatMemoryService.saveMessage(sessionId, userId, userRole, "assistant", content);
                    emitter.send(SseEmitter.event().name("done").data("[DONE]"));
                    emitter.complete();
                }
            } catch (Exception e) {
                try {
                    emitter.send(SseEmitter.event().name("error").data("AI服务异常: " + e.getMessage()));
                    emitter.complete();
                } catch (IOException ex) {
                    emitter.completeWithError(ex);
                }
            }
        });

        return emitter;
    }

    @Override
    public Map<String, Object> chat(String sessionId, Long userId, String userRole, String message) {
        try {
            chatMemoryService.saveMessage(sessionId, userId, userRole, "user", message);

            List<Map<String, Object>> messages = buildMessages(sessionId, userId, userRole, message);
            List<Map<String, Object>> tools = buildTools(userRole);

            Map<String, Object> response = callLLM(messages, tools, false);

            // Handle tool calls
            List<Map<String, Object>> toolCalls = extractToolCalls(response);
            while (!toolCalls.isEmpty()) {
                for (Map<String, Object> tc : toolCalls) {
                    String fnName = (String) ((Map<String, Object>) tc.get("function")).get("name");
                    String fnArgs = (String) ((Map<String, Object>) tc.get("function")).get("arguments");
                    String toolResult = executeToolCall(fnName, fnArgs);
                    messages.add(Map.of("role", "tool", "tool_call_id", tc.get("id"),
                            "content", toolResult));
                    chatMemoryService.saveToolCall(sessionId, userId, userRole, fnName, toolResult);
                }

                Map<String, Object> assistantMsg = new HashMap<>();
                assistantMsg.put("role", "assistant");
                assistantMsg.put("content", response.get("content") != null ? response.get("content").toString() : "");
                assistantMsg.put("tool_calls", toolCalls);
                messages.add(assistantMsg);

                response = callLLM(messages, tools, false);
                toolCalls = extractToolCalls(response);
            }

            String content = extractContent(response);
            chatMemoryService.saveMessage(sessionId, userId, userRole, "assistant", content);

            Map<String, Object> result = new HashMap<>();
            result.put("content", content);
            result.put("sessionId", sessionId);
            return result;
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", "AI 服务异常: " + e.getMessage());
            return error;
        }
    }

    @Override
    public void clearSession(String sessionId) {
        chatMemoryService.deleteBySession(sessionId);
    }

    // ===== Private methods =====

    private List<Map<String, Object>> buildMessages(String sessionId, Long userId, String userRole, String message) {
        List<Map<String, Object>> messages = new ArrayList<>();

        // System prompt
        String systemPrompt = buildSystemPrompt(userRole, message);
        messages.add(Map.of("role", "system", "content", systemPrompt));

        // Load history
        List<ChatMemoryEntity> history = chatMemoryService.getRecentBySession(sessionId, MAX_MEMORY);
        for (ChatMemoryEntity mem : history) {
            if (!"tool".equals(mem.getRole())) {
                messages.add(Map.of("role", mem.getRole(), "content",
                        mem.getContent() != null ? mem.getContent() : ""));
            }
        }

        // Current user message (already saved to DB, just add to messages)
        // Note: The user message was saved to DB before calling this, so history already includes it
        // But if history is too long, it might be truncated. Ensure current message is in.

        return messages;
    }

    private String buildSystemPrompt(String userRole, String message) {
        StringBuilder sb = new StringBuilder();

        if ("student".equals(userRole)) {
            sb.append("你是校园奖助学金管理系统的智能流程答疑助手。你只能回答关于奖学金、助学金的申报流程、申请条件、所需材料、评审标准、发放时间等流程类问题。\n\n");
            sb.append("你不能查询任何学生的成绩信息，不能透露其他学生的个人信息。如果学生询问成绩相关问题，请礼貌告知需要联系辅导员查询。\n\n");
            sb.append("请用友好、耐心的语气回答，回答简洁明了。\n\n");
        } else if ("counselor".equals(userRole) || "academic_affairs".equals(userRole) || "users".equals(userRole)) {
            sb.append("你是奖助学金管理系统的智能辅助助手。你可以帮助教师和管理员：\n");
            sb.append("1. 查询学生成绩、班级排名\n");
            sb.append("2. 导出学生成绩单（Excel/PDF/增强版含评审意见与资助建议）\n");
            sb.append("3. 导出学生申请信息、违纪记录\n");
            sb.append("4. 导出奖助学金项目列表\n");
            sb.append("5. 批量扫描学业预警学生（单科低于70分，支持全库/按班级/按院系）\n");
            sb.append("6. 导出班级成绩前N名汇总、群发成绩单邮件\n");
            sb.append("7. 成绩单邮件发送、流程答疑与评审辅助\n\n");
            sb.append("用户要筛查学业预警、不及格、低于70分的学生时，必须调用 scan_academic_warning_students；");
            sb.append("不要声称无法批量扫描。class_name、department 均留空即扫描全库。\n");
            sb.append("每个导出/发送操作必须调用对应名称的工具，不得虚构结果。\n");
            sb.append("工具返回的「下载地址」请原样告知用户，便于点击下载。\n");
            sb.append("学业预警扫描→scan_academic_warning_students；导出预警名单→export_academic_warning_students_excel。\n");
            sb.append("请结合对话历史理解用户的指代（如「他」「刚才那个学生」「上面提到的」），必要时主动调用工具查询。\n\n");
        }

        // Add RAG context
        String ragContext = ragService.searchContext(message);
        if (!ragContext.isEmpty()) {
            sb.append("【参考政策文档】\n");
            sb.append(ragContext);
            sb.append("\n\n");
            sb.append("请结合以上政策文档回答用户问题，如果文档与问题不相关则忽略。\n");
        }

        return sb.toString();
    }

    private List<Map<String, Object>> buildTools(String userRole) {
        List<Map<String, Object>> tools = new ArrayList<>();

        if ("counselor".equals(userRole) || "academic_affairs".equals(userRole) || "users".equals(userRole)) {
            Map<String, Object> queryStudent = new HashMap<>();
            queryStudent.put("type", "function");
            Map<String, Object> fn1 = new HashMap<>();
            fn1.put("name", "query_student_scores");
            fn1.put("description", "查询指定学生的各科考试成绩和平均分。可按学号或姓名查询，至少提供其一。");
            Map<String, Object> params1 = new HashMap<>();
            params1.put("type", "object");
            Map<String, Object> props1 = new HashMap<>();
            props1.put("student_no", Map.of("type", "string", "description", "学号，例如202201150101"));
            props1.put("student_name", Map.of("type", "string", "description", "学生姓名，例如云致远"));
            params1.put("properties", props1);
            fn1.put("parameters", params1);
            queryStudent.put("function", fn1);
            tools.add(queryStudent);

            Map<String, Object> queryClass = new HashMap<>();
            queryClass.put("type", "function");
            Map<String, Object> fn2 = new HashMap<>();
            fn2.put("name", "query_class_ranking");
            fn2.put("description", "查询指定班级所有学生的考试平均分排名");
            Map<String, Object> params2 = new HashMap<>();
            params2.put("type", "object");
            Map<String, Object> props2 = new HashMap<>();
            props2.put("class_name", Map.of("type", "string", "description", "班级名称，例如2022级软件工程一班"));
            params2.put("properties", props2);
            params2.put("required", List.of("class_name"));
            fn2.put("parameters", params2);
            queryClass.put("function", fn2);
            tools.add(queryClass);

            tools.add(buildTool("export_student_transcript_excel",
                    "导出指定学生的成绩单为 Excel 文件，生成真实可下载文件。可按学号或姓名定位学生。",
                    Map.of(
                            "student_no", Map.of("type", "string", "description", "学号"),
                            "student_name", Map.of("type", "string", "description", "学生姓名"))));

            tools.add(buildTool("export_student_transcript_pdf",
                    "导出指定学生的成绩单为 PDF 文件，生成真实可下载文件。可按学号或姓名定位学生。",
                    Map.of(
                            "student_no", Map.of("type", "string", "description", "学号"),
                            "student_name", Map.of("type", "string", "description", "学生姓名"))));

            tools.add(buildTool("send_student_transcript_email",
                    "将指定学生的成绩单 Excel 作为附件发送到邮箱。会先导出再发送。",
                    Map.of(
                            "student_no", Map.of("type", "string", "description", "学号"),
                            "student_name", Map.of("type", "string", "description", "学生姓名"),
                            "email", Map.of("type", "string", "description", "收件邮箱地址")),
                    List.of("email")));

            tools.add(buildTool("send_student_transcript_pdf_email",
                    "将指定学生的成绩单 PDF 作为附件发送到邮箱。会先导出 PDF 再发送。",
                    Map.of(
                            "student_no", Map.of("type", "string", "description", "学号"),
                            "student_name", Map.of("type", "string", "description", "学生姓名"),
                            "email", Map.of("type", "string", "description", "收件邮箱地址")),
                    List.of("email")));

            tools.add(buildTool("export_student_application_info",
                    "导出指定学生的奖助学金申请信息为 Excel。可按学号或姓名定位学生。",
                    Map.of(
                            "student_no", Map.of("type", "string", "description", "学号"),
                            "student_name", Map.of("type", "string", "description", "学生姓名"))));

            tools.add(buildTool("export_student_disciplinary_records",
                    "导出指定学生的违纪记录为 Excel。可按学号或姓名定位学生。",
                    Map.of(
                            "student_no", Map.of("type", "string", "description", "学号"),
                            "student_name", Map.of("type", "string", "description", "学生姓名"))));

            tools.add(buildTool("export_scholarship_projects",
                    "导出系统中奖助学金项目列表为 Excel。可按项目类别筛选。",
                    Map.of(
                            "project_category", Map.of("type", "string",
                                    "description", "可选：奖学金项目/助学金项目/优秀干部/其他，留空导出全部"))));

            tools.add(buildTool("export_student_transcript_enhanced_excel",
                    "导出增强版成绩单 Excel，含评审意见、资助类型建议（励志/助学金）、学业预警（单科低于70分）。",
                    Map.of(
                            "student_no", Map.of("type", "string", "description", "学号"),
                            "student_name", Map.of("type", "string", "description", "学生姓名"))));

            tools.add(buildTool("export_class_top_transcripts_excel",
                    "导出指定班级考试成绩前 N 名汇总表（姓名、学号、各科成绩、平均分、排名、前10%标识）。",
                    Map.of(
                            "class_name", Map.of("type", "string", "description", "班级名称，如2022级软件工程一班"),
                            "top_n", Map.of("type", "integer", "description", "前N名，默认10")),
                    List.of("class_name")));

            tools.add(buildTool("send_class_top_transcripts_email",
                    "向班级成绩前 N 名学生群发成绩单 Excel 邮件（邮箱取自其申请记录）。",
                    Map.of(
                            "class_name", Map.of("type", "string", "description", "班级名称"),
                            "top_n", Map.of("type", "integer", "description", "前N名，默认10")),
                    List.of("class_name")));

            tools.add(buildTool("scan_academic_warning_students",
                    "批量扫描学业预警学生：存在任一科目成绩低于预警线（默认70分）。"
                            + "class_name、department 均不填则扫描全库所有学生；可只填班级或院系缩小范围。",
                    Map.of(
                            "class_name", Map.of("type", "string", "description", "可选，班级名称"),
                            "department", Map.of("type", "string", "description", "可选，院系名称"),
                            "score_threshold", Map.of("type", "number", "description", "预警分数线，默认70"))));

            tools.add(buildTool("export_academic_warning_students_excel",
                    "导出学业预警学生名单 Excel（含预警科目与成绩）。范围规则同 scan_academic_warning_students。",
                    Map.of(
                            "class_name", Map.of("type", "string", "description", "可选，班级名称"),
                            "department", Map.of("type", "string", "description", "可选，院系名称"),
                            "score_threshold", Map.of("type", "number", "description", "预警分数线，默认70"))));
        }

        return tools;
    }

    private Map<String, Object> buildTool(String name, String description, Map<String, Object> properties) {
        return buildTool(name, description, properties, List.of());
    }

    private Map<String, Object> buildTool(String name, String description,
            Map<String, Object> properties, List<String> required) {
        Map<String, Object> tool = new HashMap<>();
        tool.put("type", "function");
        Map<String, Object> fn = new HashMap<>();
        fn.put("name", name);
        fn.put("description", description);
        Map<String, Object> params = new HashMap<>();
        params.put("type", "object");
        params.put("properties", properties);
        if (!required.isEmpty()) {
            params.put("required", required);
        }
        fn.put("parameters", params);
        tool.put("function", fn);
        return tool;
    }

    private String executeToolCall(String functionName, String arguments) {
        try {
            Map<String, Object> args = objectMapper.readValue(arguments, new TypeReference<>() {});

            if ("query_student_scores".equals(functionName)) {
                return queryStudentScores(
                        args.get("student_no") != null ? args.get("student_no").toString() : null,
                        args.get("student_name") != null ? args.get("student_name").toString() : null);
            } else if ("query_class_ranking".equals(functionName)) {
                return queryClassRanking((String) args.get("class_name"));
            } else if ("export_student_transcript_excel".equals(functionName)) {
                return exportStudentTranscriptExcel(
                        argStr(args, "student_no"),
                        argStr(args, "student_name"));
            } else if ("export_student_transcript_pdf".equals(functionName)) {
                return exportStudentTranscriptPdf(
                        argStr(args, "student_no"),
                        argStr(args, "student_name"));
            } else if ("send_student_transcript_email".equals(functionName)) {
                return sendStudentTranscriptEmail(
                        argStr(args, "student_no"),
                        argStr(args, "student_name"),
                        argStr(args, "email"));
            } else if ("send_student_transcript_pdf_email".equals(functionName)) {
                return sendStudentTranscriptPdfEmail(
                        argStr(args, "student_no"),
                        argStr(args, "student_name"),
                        argStr(args, "email"));
            } else if ("scan_academic_warning_students".equals(functionName)) {
                return scanAcademicWarningStudents(args);
            }
            String exportResult = exportToolExecutor.execute(functionName, args);
            if (exportResult != null) {
                return exportResult;
            }
            return "未知工具: " + functionName;
        } catch (Exception e) {
            return "工具执行出错: " + e.getMessage();
        }
    }

    private String queryStudentScores(String studentNo, String studentName) {
        try {
            String no = studentNo != null ? studentNo.trim() : "";
            String name = studentName != null ? studentName.trim() : "";

            if (no.isEmpty() && name.isEmpty()) {
                return "请提供学号或姓名后再查询";
            }

            var wrapper = new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<com.yb.entity.ExamScoreEntity>();
            if (!no.isEmpty()) {
                wrapper.eq("student_no", no);
            } else {
                wrapper.eq("student_name", name);
            }
            var scores = examScoreService.list(wrapper);

            if (scores.isEmpty()) {
                if (!no.isEmpty()) {
                    return "未找到学号" + no + "的考试成绩记录";
                }
                return "未找到姓名「" + name + "」的考试成绩记录，请确认姓名或补充学号";
            }

            // 按姓名查询时若匹配多名学生，提示补充学号
            if (no.isEmpty()) {
                List<String> matchedNos = scores.stream()
                        .map(com.yb.entity.ExamScoreEntity::getStudentNo)
                        .filter(n -> n != null && !n.isEmpty())
                        .distinct()
                        .toList();
                if (matchedNos.size() > 1) {
                    return "姓名「" + name + "」匹配到多名学生：" + String.join("、", matchedNos)
                            + "，请提供学号后再查询";
                }
                no = matchedNos.get(0);
            }

            return formatStudentScores(no, scores);
        } catch (Exception e) {
            return "查询失败: " + e.getMessage();
        }
    }

    private String formatStudentScores(String studentNo, List<com.yb.entity.ExamScoreEntity> scores) {
            StringBuilder result = new StringBuilder();
            result.append("学号").append(studentNo);

            String studentName = scores.get(0).getStudentName();
            result.append("（").append(studentName).append("）的考试成绩：\n");

            double total = 0;
            int count = 0;
            for (var s : scores) {
                String scoreStr = s.getScore();
                if (scoreStr != null && !scoreStr.isEmpty()) {
                    try {
                        double score = Double.parseDouble(scoreStr);
                        total += score;
                        count++;
                        result.append("- ").append(s.getSubject()).append(": ").append(score).append("分\n");
                    } catch (NumberFormatException ignored) {
                        result.append("- ").append(s.getSubject()).append(": ").append(scoreStr).append("\n");
                    }
                }
            }

            if (count > 0) {
                double avg = total / count;
                result.append("\n平均分: ").append(String.format("%.1f", avg)).append("分（共").append(count).append("科）");

                double max = scores.stream()
                        .filter(s -> s.getScore() != null && !s.getScore().isEmpty())
                        .mapToDouble(s -> {
                            try { return Double.parseDouble(s.getScore()); }
                            catch (NumberFormatException e) { return 0; }
                        }).max().orElse(0);
                result.append("\n最高分: ").append(String.format("%.1f", max)).append("分");
            }

            return result.toString();
    }

    private static String argStr(Map<String, Object> args, String key) {
        Object v = args.get(key);
        return v != null ? v.toString().trim() : "";
    }

    private String scanAcademicWarningStudents(Map<String, Object> args) {
        try {
            String className = argStr(args, "class_name");
            String department = argStr(args, "department");
            Double threshold = parseScoreThreshold(args.get("score_threshold"));
            AcademicWarningScanService.ScanResult result = academicWarningScanService.scan(
                    StringUtils.isBlank(className) ? null : className,
                    StringUtils.isBlank(department) ? null : department,
                    threshold);
            return academicWarningScanService.formatScanReport(result, 50);
        } catch (IllegalArgumentException e) {
            return e.getMessage();
        } catch (Exception e) {
            return "扫描失败: " + e.getMessage();
        }
    }

    private static Double parseScoreThreshold(Object v) {
        if (v == null || v.toString().isBlank()) {
            return null;
        }
        try {
            return Double.parseDouble(v.toString().trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private String exportStudentTranscriptExcel(String studentNo, String studentName) {
        try {
            Map<String, String> file = transcriptExportService.exportTranscriptExcel(studentNo, studentName);
            return AIChatExportToolExecutor.formatTranscriptExportMessage("Excel", file);
        } catch (IllegalArgumentException e) {
            return e.getMessage();
        } catch (Exception e) {
            return "导出失败: " + e.getMessage();
        }
    }

    private String exportStudentTranscriptPdf(String studentNo, String studentName) {
        try {
            Map<String, String> file = transcriptExportService.exportTranscriptPdf(studentNo, studentName);
            return AIChatExportToolExecutor.formatTranscriptExportMessage("PDF", file);
        } catch (IllegalArgumentException e) {
            return e.getMessage();
        } catch (Exception e) {
            return "PDF 导出失败: " + e.getMessage();
        }
    }

    private String sendStudentTranscriptEmail(String studentNo, String studentName, String email) {
        if (email == null || email.isBlank()) {
            return "请提供收件邮箱地址";
        }
        if (!email.matches("^[\\w.+-]+@[\\w.-]+\\.[a-zA-Z]{2,}$")) {
            return "邮箱格式不正确: " + email;
        }
        try {
            Map<String, String> file = transcriptExportService.exportTranscriptExcel(studentNo, studentName);
            byte[] bytes = transcriptExportService.readExportBytes(file.get("storagePath"));
            String subject = "【奖助学金管理系统】成绩单 - " + file.get("studentName");
            String body = "<p>您好，</p><p>附件为学号 <b>" + file.get("studentNo") + "</b> "
                    + file.get("studentName") + " 的成绩单 Excel，请查收。</p>"
                    + "<p>本邮件由智能助手自动发送。</p>";
            boolean ok = emailUtil.sendEmailWithAttachment(email, subject, body, bytes, file.get("fileName"));
            if (ok) {
                return "成绩单已发送至邮箱 " + email + "。\n"
                        + "学生：" + file.get("studentName") + "（" + file.get("studentNo") + "）\n"
                        + "附件：" + file.get("fileName") + "\n"
                        + "下载地址：" + file.get("downloadApiPath");
            }
            String err = emailUtil.getLastError();
            return "邮件发送失败。" + (err != null ? "原因：" + err : "")
                    + "\n成绩单 Excel 已在系统中生成，请检查邮件配置后重试。";
        } catch (IllegalArgumentException e) {
            return e.getMessage();
        } catch (Exception e) {
            return "发送失败: " + e.getMessage();
        }
    }

    private String sendStudentTranscriptPdfEmail(String studentNo, String studentName, String email) {
        if (email == null || email.isBlank()) {
            return "请提供收件邮箱地址";
        }
        if (!email.matches("^[\\w.+-]+@[\\w.-]+\\.[a-zA-Z]{2,}$")) {
            return "邮箱格式不正确: " + email;
        }
        try {
            Map<String, String> file = transcriptExportService.exportTranscriptPdf(studentNo, studentName);
            byte[] bytes = transcriptExportService.readExportBytes(file.get("storagePath"));
            String subject = "【奖助学金管理系统】成绩单(PDF) - " + file.get("studentName");
            String body = "<p>您好，</p><p>附件为学号 <b>" + file.get("studentNo") + "</b> "
                    + file.get("studentName") + " 的成绩单 PDF，请查收。</p>"
                    + "<p>本邮件由智能助手自动发送。</p>";
            boolean ok = emailUtil.sendEmailWithAttachment(email, subject, body, bytes, file.get("fileName"));
            if (ok) {
                return "成绩单 PDF 已发送至邮箱 " + email + "。\n"
                        + "学生：" + file.get("studentName") + "（" + file.get("studentNo") + "）\n"
                        + "附件：" + file.get("fileName") + "\n"
                        + "下载地址：" + file.get("downloadApiPath");
            }
            String err = emailUtil.getLastError();
            return "邮件发送失败。" + (err != null ? "原因：" + err : "")
                    + "\n成绩单 PDF 已在系统中生成，请检查邮件配置后重试。";
        } catch (IllegalArgumentException e) {
            return e.getMessage();
        } catch (Exception e) {
            return "发送失败: " + e.getMessage();
        }
    }

    private String queryClassRanking(String className) {
        try {
            var wrapper = new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<com.yb.entity.ExamScoreEntity>();
            wrapper.eq("class_name", className);
            var scores = examScoreService.list(wrapper);

            if (scores.isEmpty()) {
                return "未找到班级" + className + "的考试成绩记录";
            }

            // Group by student
            Map<String, List<Double>> studentScores = new LinkedHashMap<>();
            Map<String, String> studentNames = new HashMap<>();
            for (var s : scores) {
                String no = s.getStudentNo();
                studentNames.putIfAbsent(no, s.getStudentName());
                if (s.getScore() != null && !s.getScore().isEmpty()) {
                    try {
                        studentScores.computeIfAbsent(no, k -> new ArrayList<>()).add(Double.parseDouble(s.getScore()));
                    } catch (NumberFormatException ignored) {}
                }
            }

            // Calculate averages and sort
            List<Map.Entry<String, List<Double>>> sorted = studentScores.entrySet().stream()
                    .sorted((a, b) -> {
                        double avgA = a.getValue().stream().mapToDouble(Double::doubleValue).average().orElse(0);
                        double avgB = b.getValue().stream().mapToDouble(Double::doubleValue).average().orElse(0);
                        return Double.compare(avgB, avgA);
                    })
                    .toList();

            StringBuilder result = new StringBuilder();
            result.append("班级").append(className).append("成绩排名（按平均分）：\n");

            int rank = 1;
            for (var entry : sorted) {
                String no = entry.getKey();
                String name = studentNames.getOrDefault(no, no);
                double avg = entry.getValue().stream().mapToDouble(Double::doubleValue).average().orElse(0);
                result.append(rank).append(". ").append(name).append("(").append(no)
                        .append(") 平均").append(String.format("%.1f", avg)).append("分\n");
                rank++;
            }

            return result.toString();
        } catch (Exception e) {
            return "查询失败: " + e.getMessage();
        }
    }

    private Map<String, Object> callLLM(List<Map<String, Object>> messages, List<Map<String, Object>> tools, boolean stream) {
        try {
            Map<String, Object> body = new HashMap<>();
            body.put("model", aiConfig.getModel());
            body.put("messages", messages);
            body.put("temperature", 0.7);
            body.put("max_tokens", 2000);
            if (stream) {
                body.put("stream", true);
            }
            if (!tools.isEmpty()) {
                body.put("tools", tools);
                body.put("tool_choice", "auto");
            }

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(aiConfig.getUrl()))
                    .header("Authorization", "Bearer " + aiConfig.getApiKey())
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(objectMapper.writeValueAsString(body)))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            Map<String, Object> respMap = objectMapper.readValue(response.body(), new TypeReference<>() {});

            Object error = respMap.get("error");
            if (error instanceof Map<?, ?> errorMap) {
                Object message = errorMap.get("message");
                return Map.of("content", "AI 服务异常: " + (message != null ? message : errorMap));
            }

            List<Map<String, Object>> choices = (List<Map<String, Object>>) respMap.get("choices");
            if (choices != null && !choices.isEmpty()) {
                return (Map<String, Object>) choices.get(0).get("message");
            }

            return Map.of("content", "AI 未返回有效响应: HTTP " + response.statusCode());
        } catch (Exception e) {
            return Map.of("content", "AI 服务异常: " + e.getMessage());
        }
    }

    private void streamResponse(List<Map<String, Object>> messages, SseEmitter emitter,
                                 String sessionId, Long userId, String userRole) {
        try {
            Map<String, Object> body = new HashMap<>();
            body.put("model", aiConfig.getModel());
            body.put("messages", messages);
            body.put("temperature", 0.7);
            body.put("max_tokens", 2000);
            body.put("stream", true);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(aiConfig.getUrl()))
                    .header("Authorization", "Bearer " + aiConfig.getApiKey())
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(objectMapper.writeValueAsString(body)))
                    .build();

            HttpResponse<java.util.stream.Stream<String>> response =
                    httpClient.send(request, HttpResponse.BodyHandlers.ofLines());

            StringBuilder fullContent = new StringBuilder();
            response.body().forEach(line -> {
                try {
                    if (line.startsWith("data: ") && !line.equals("data: [DONE]")) {
                        String json = line.substring(6);
                        Map<String, Object> chunk = objectMapper.readValue(json, new TypeReference<>() {});
                        List<Map<String, Object>> choices = (List<Map<String, Object>>) chunk.get("choices");
                        if (choices != null && !choices.isEmpty()) {
                            Map<String, Object> delta = (Map<String, Object>) choices.get(0).get("delta");
                            if (delta != null && delta.get("content") != null) {
                                String content = delta.get("content").toString();
                                fullContent.append(content);
                                emitter.send(SseEmitter.event().name("message").data(content));
                            }
                        }
                    }
                } catch (Exception ignored) {}
            });

            // Save full response
            chatMemoryService.saveMessage(sessionId, userId, userRole, "assistant", fullContent.toString());
            emitter.send(SseEmitter.event().name("done").data("[DONE]"));
            emitter.complete();
        } catch (Exception e) {
            try {
                emitter.send(SseEmitter.event().name("error").data("流式响应异常: " + e.getMessage()));
                emitter.complete();
            } catch (IOException ex) {
                emitter.completeWithError(ex);
            }
        }
    }

    private List<Map<String, Object>> extractToolCalls(Map<String, Object> message) {
        Object tc = message.get("tool_calls");
        if (tc instanceof List) {
            return (List<Map<String, Object>>) tc;
        }
        return List.of();
    }

    private String extractContent(Map<String, Object> message) {
        Object content = message.get("content");
        if (content instanceof String && !((String) content).isEmpty()) {
            return (String) content;
        }
        return "";
    }
}
