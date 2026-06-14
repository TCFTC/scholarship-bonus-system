package com.yb.controller;

import com.yb.annotation.IgnoreAuth;
import com.yb.entity.PolicyDocumentEntity;
import com.yb.service.*;
import com.yb.utils.R;
import com.yb.utils.SessionUtil;
import jakarta.servlet.http.HttpServletRequest;
import java.io.FileNotFoundException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.*;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@RestController
@RequestMapping("/ai")
public class AIChatController {

    private final AIChatService aiChatService;
    private final PolicyDocumentService policyDocumentService;
    private final RAGService ragService;
    private final StudentTranscriptExportService transcriptExportService;
    private final AiExportFileService exportFileService;
    private final StudentApplicationExportService applicationExportService;
    private final StudentDisciplinaryExportService disciplinaryExportService;
    private final ScholarshipProjectExportService projectExportService;
    private final ClassTopTranscriptExportService classTopExportService;
    private final AcademicWarningScanService academicWarningScanService;

    public AIChatController(AIChatService aiChatService, PolicyDocumentService policyDocumentService,
                            RAGService ragService, StudentTranscriptExportService transcriptExportService,
                            AiExportFileService exportFileService,
                            StudentApplicationExportService applicationExportService,
                            StudentDisciplinaryExportService disciplinaryExportService,
                            ScholarshipProjectExportService projectExportService,
                            ClassTopTranscriptExportService classTopExportService,
                            AcademicWarningScanService academicWarningScanService) {
        this.aiChatService = aiChatService;
        this.policyDocumentService = policyDocumentService;
        this.ragService = ragService;
        this.transcriptExportService = transcriptExportService;
        this.exportFileService = exportFileService;
        this.applicationExportService = applicationExportService;
        this.disciplinaryExportService = disciplinaryExportService;
        this.projectExportService = projectExportService;
        this.classTopExportService = classTopExportService;
        this.academicWarningScanService = academicWarningScanService;
    }

    // ==================== 聊天接口 ====================

    @IgnoreAuth
    @PostMapping("/chat/stream")
    public SseEmitter chatStream(@RequestBody Map<String, Object> body, HttpServletRequest request) {
        String message = body.get("message") != null ? body.get("message").toString() : "";
        Long userId = getUserId(request);
        String userRole = getUserRole(request);
        String sessionId = resolveSessionId(body, userId, userRole);

        return aiChatService.chatStream(sessionId, userId, userRole, message);
    }

    @IgnoreAuth
    @PostMapping("/chat")
    public R chat(@RequestBody Map<String, Object> body, HttpServletRequest request) {
        String message = body.get("message") != null ? body.get("message").toString() : "";
        Long userId = getUserId(request);
        String userRole = getUserRole(request);
        String sessionId = resolveSessionId(body, userId, userRole);

        Map<String, Object> result = aiChatService.chat(sessionId, userId, userRole, message);
        if (result.containsKey("error")) {
            return R.error(result.get("error").toString());
        }
        return R.ok().put("data", result);
    }

    @IgnoreAuth
    @PostMapping("/chat/clear")
    public R clearSession(@RequestBody Map<String, Object> body) {
        String sessionId = body.get("sessionId") != null ? body.get("sessionId").toString() : null;
        if (sessionId == null) {
            return R.error("缺少 sessionId");
        }
        aiChatService.clearSession(sessionId);
        return R.ok("会话已清除");
    }

    // ==================== 智能助手导出（需登录，辅导员/教务/管理员） ====================

    @GetMapping("/export/download")
    public ResponseEntity<byte[]> downloadExport(@RequestParam String file,
            @RequestParam(required = false) String name,
            HttpServletRequest request) {
        if (!canManageTranscript(request)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        try {
            byte[] bytes = exportFileService.readExportBytes(file);
            String key = file.contains("/") ? file.substring(file.lastIndexOf('/') + 1) : file;
            String downloadName = (name != null && !name.isBlank()) ? name.trim() : key;
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.parseMediaType(AiExportFileService.contentType(key)));
            String encoded = URLEncoder.encode(downloadName, StandardCharsets.UTF_8).replace("+", "%20");
            headers.add(HttpHeaders.CONTENT_DISPOSITION,
                    "attachment; filename=\"" + downloadName.replace("\"", "") + "\"; filename*=UTF-8''" + encoded);
            return new ResponseEntity<>(bytes, headers, HttpStatus.OK);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        } catch (FileNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/export/application")
    public R exportApplication(@RequestParam(required = false) String studentNo,
            @RequestParam(required = false) String studentName, HttpServletRequest request) {
        if (!canManageTranscript(request)) {
            return R.error(403, "无权限");
        }
        try {
            return R.ok().put("data", applicationExportService.export(studentNo, studentName));
        } catch (IllegalArgumentException e) {
            return R.error(e.getMessage());
        } catch (Exception e) {
            return R.error("导出失败：" + e.getMessage());
        }
    }

    @GetMapping("/export/disciplinary")
    public R exportDisciplinary(@RequestParam(required = false) String studentNo,
            @RequestParam(required = false) String studentName, HttpServletRequest request) {
        if (!canManageTranscript(request)) {
            return R.error(403, "无权限");
        }
        try {
            return R.ok().put("data", disciplinaryExportService.export(studentNo, studentName));
        } catch (IllegalArgumentException e) {
            return R.error(e.getMessage());
        } catch (Exception e) {
            return R.error("导出失败：" + e.getMessage());
        }
    }

    @GetMapping("/export/projects")
    public R exportProjects(@RequestParam(required = false) String projectCategory,
            HttpServletRequest request) {
        if (!canManageTranscript(request)) {
            return R.error(403, "无权限");
        }
        try {
            return R.ok().put("data", projectExportService.export(projectCategory));
        } catch (IllegalArgumentException e) {
            return R.error(e.getMessage());
        } catch (Exception e) {
            return R.error("导出失败：" + e.getMessage());
        }
    }

    @GetMapping("/export/class-top")
    public R exportClassTop(@RequestParam String className,
            @RequestParam(required = false, defaultValue = "10") int topN,
            HttpServletRequest request) {
        if (!canManageTranscript(request)) {
            return R.error(403, "无权限");
        }
        try {
            return R.ok().put("data", classTopExportService.exportClassTop(className, topN));
        } catch (IllegalArgumentException e) {
            return R.error(e.getMessage());
        } catch (Exception e) {
            return R.error("导出失败：" + e.getMessage());
        }
    }

    @GetMapping("/scan/academic-warning")
    public R scanAcademicWarning(@RequestParam(required = false) String className,
            @RequestParam(required = false) String department,
            @RequestParam(required = false) Double scoreThreshold,
            HttpServletRequest request) {
        if (!canManageTranscript(request)) {
            return R.error(403, "无权限");
        }
        try {
            AcademicWarningScanService.ScanResult result = academicWarningScanService.scan(
                    className, department, scoreThreshold);
            return R.ok()
                    .put("report", academicWarningScanService.formatScanReport(result, 100))
                    .put("data", result);
        } catch (IllegalArgumentException e) {
            return R.error(e.getMessage());
        } catch (Exception e) {
            return R.error("扫描失败：" + e.getMessage());
        }
    }

    @GetMapping("/export/academic-warning")
    public R exportAcademicWarning(@RequestParam(required = false) String className,
            @RequestParam(required = false) String department,
            @RequestParam(required = false) Double scoreThreshold,
            HttpServletRequest request) {
        if (!canManageTranscript(request)) {
            return R.error(403, "无权限");
        }
        try {
            return R.ok().put("data", academicWarningScanService.exportExcel(className, department, scoreThreshold));
        } catch (IllegalArgumentException e) {
            return R.error(e.getMessage());
        } catch (Exception e) {
            return R.error("导出失败：" + e.getMessage());
        }
    }

    // ==================== 成绩单下载（需登录，辅导员/教务/管理员） ====================

    /**
     * 导出成绩单并返回下载信息（独立接口，不经过对话）
     */
    @GetMapping("/transcript/export")
    public R exportTranscript(@RequestParam(required = false) String studentNo,
            @RequestParam(required = false) String studentName,
            HttpServletRequest request) {
        if (!canManageTranscript(request)) {
            return R.error(403, "无权限导出成绩单");
        }
        try {
            Map<String, String> file = transcriptExportService.exportTranscriptExcel(studentNo, studentName);
            return R.ok().put("data", file);
        } catch (IllegalArgumentException e) {
            return R.error(e.getMessage());
        } catch (Exception e) {
            return R.error("导出失败：" + e.getMessage());
        }
    }

    /**
     * 导出成绩单 PDF 并返回下载信息
     */
    @GetMapping("/transcript/export/pdf")
    public R exportTranscriptPdf(@RequestParam(required = false) String studentNo,
            @RequestParam(required = false) String studentName,
            HttpServletRequest request) {
        if (!canManageTranscript(request)) {
            return R.error(403, "无权限导出成绩单");
        }
        try {
            Map<String, String> file = transcriptExportService.exportTranscriptPdf(studentNo, studentName);
            return R.ok().put("data", file);
        } catch (IllegalArgumentException e) {
            return R.error(e.getMessage());
        } catch (Exception e) {
            return R.error("PDF 导出失败：" + e.getMessage());
        }
    }

    /**
     * 下载已生成的成绩单文件（Excel / PDF，正确中文文件名）
     */
    @GetMapping("/transcript/download")
    public ResponseEntity<byte[]> downloadTranscript(@RequestParam String file,
            @RequestParam(required = false) String name,
            HttpServletRequest request) {
        if (!canManageTranscript(request)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        try {
            byte[] bytes = transcriptExportService.readTranscriptFileBytes(file);
            String key = file.contains("/") ? file.substring(file.lastIndexOf('/') + 1) : file;
            String downloadName = (name != null && !name.isBlank()) ? name.trim() : key;
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.parseMediaType(
                    StudentTranscriptExportService.transcriptContentType(key)));
            String encoded = URLEncoder.encode(downloadName, StandardCharsets.UTF_8).replace("+", "%20");
            headers.add(HttpHeaders.CONTENT_DISPOSITION,
                    "attachment; filename=\"" + downloadName.replace("\"", "") + "\"; filename*=UTF-8''" + encoded);
            return new ResponseEntity<>(bytes, headers, HttpStatus.OK);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        } catch (FileNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    // ==================== 政策文档管理 ====================

    @IgnoreAuth
    @GetMapping("/policies")
    public R listPolicies(@RequestParam(required = false) String category) {
        List<PolicyDocumentEntity> list;
        if (category != null && !category.isEmpty()) {
            list = policyDocumentService.getByCategory(category);
        } else {
            list = policyDocumentService.getActiveDocuments();
        }
        return R.ok().put("data", list);
    }

    @PostMapping("/policies")
    public R savePolicy(@RequestBody PolicyDocumentEntity policy) {
        policy.setChunkCount(0);
        policy.setStatus("active");
        policyDocumentService.save(policy);
        return R.ok("政策保存成功");
    }

    @PutMapping("/policies")
    public R updatePolicy(@RequestBody PolicyDocumentEntity policy) {
        policyDocumentService.updateById(policy);
        return R.ok("政策更新成功");
    }

    @DeleteMapping("/policies/{id}")
    public R deletePolicy(@PathVariable Long id) {
        PolicyDocumentEntity policy = policyDocumentService.getById(id);
        if (policy != null) {
            policy.setStatus("archived");
            policyDocumentService.updateById(policy);
        }
        return R.ok("政策已归档");
    }

    @PostMapping("/policies/sync")
    public R syncPolicies() {
        try {
            ragService.syncAllPolicies();
            return R.ok("政策已同步到向量数据库");
        } catch (Exception e) {
            return R.error("同步失败: " + e.getMessage());
        }
    }

    // ==================== FAQ 接口（保留兼容） ====================

    @IgnoreAuth
    @GetMapping("/faq")
    public R faq() {
        List<Map<String, String>> faqs = new ArrayList<>();

        addFaq(faqs, "奖学金申请需要什么条件？",
                "一般需要：1) 在校全日制学生；2) 学习成绩优良，排名前10%；3) 无违纪记录；4) 综合素质突出。具体条件因奖学金类型而异。");
        addFaq(faqs, "助学金如何申请？",
                "流程：1) 登录系统填写申请信息；2) 上传贫困证明材料；3) 提交申请等待辅导员初审；4) 辅导员审核通过后由教务处终审；5) 终审通过后公示并发放。");
        addFaq(faqs, "申请需要准备哪些材料？",
                "通常需要：1) 身份证或学生证复印件；2) 贫困证明（民政部门出具，申请助学金必需）；3) 成绩单（教务处打印）；4) 个人申请书；5) 获奖证书复印件（申请奖学金）。");
        addFaq(faqs, "挂科了还能申请奖助学金吗？",
                "助学金：挂科不影响申请资格。奖学金：一般要求成绩排名前10%且无不及格科目。具体以各奖学金评审标准为准。");
        addFaq(faqs, "奖学金什么时候发放？",
                "终审通过且公示无异议后，一般15个工作日内发放到学生登记的银行卡中。可在「奖金发放」页面查看发放进度。");
        addFaq(faqs, "如何查看申请进度？",
                "登录系统后，在「申请信息」页面可以查看所有申请的当前审核状态。状态包括：待审核、初审中、终审中、已通过、已驳回。");
        addFaq(faqs, "申请被驳回怎么办？",
                "查看审核回复中的驳回原因，根据反馈补充或修改材料后可重新提交申请。如对结果有异议，可通过「异议申诉」渠道反馈。");

        return R.ok().put("data", faqs);
    }

    private void addFaq(List<Map<String, String>> list, String q, String a) {
        Map<String, String> faq = new HashMap<>();
        faq.put("question", q);
        faq.put("answer", a);
        list.add(faq);
    }

    // ==================== Helper ====================

    /**
     * 优先使用前端 sessionId；未传时按登录用户生成稳定会话，保证多轮记忆。
     */
    private String resolveSessionId(Map<String, Object> body, Long userId, String userRole) {
        Object sid = body.get("sessionId");
        if (sid != null && !sid.toString().isBlank()) {
            return sid.toString();
        }
        if (userId != null && userId > 0) {
            return "user-" + userRole + "-" + userId;
        }
        return UUID.randomUUID().toString();
    }

    private Long getUserId(HttpServletRequest request) {
        try {
            Object uid = request.getSession().getAttribute("userId");
            if (uid != null) return Long.valueOf(uid.toString());
        } catch (Exception ignored) {}
        return 0L; // 未登录用户
    }

    /**
     * 使用 tableName（counselor/academic_affairs/users/student）作为 AI 权限标识。
     * session 中的 role 为中文展示名（辅导员/教务/管理员/学生），与工具权限判断不一致。
     */
    private String getUserRole(HttpServletRequest request) {
        String tableName = SessionUtil.getTableName(request);
        if (tableName != null && !tableName.isBlank()) {
            return tableName;
        }
        try {
            Object role = request.getSession().getAttribute("role");
            if (role != null) {
                return mapDisplayRoleToTableName(role.toString());
            }
        } catch (Exception ignored) {}
        return "student";
    }

    private String mapDisplayRoleToTableName(String displayRole) {
        return switch (displayRole) {
            case "辅导员" -> "counselor";
            case "教务" -> "academic_affairs";
            case "管理员" -> "users";
            case "学生" -> "student";
            default -> displayRole;
        };
    }

    private boolean canManageTranscript(HttpServletRequest request) {
        String role = getUserRole(request);
        return "counselor".equals(role) || "academic_affairs".equals(role) || "users".equals(role);
    }
}
