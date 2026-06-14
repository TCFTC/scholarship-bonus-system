package com.yb.controller;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.*;

import jakarta.servlet.http.HttpServletRequest;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.yb.annotation.IgnoreAuth;
import com.yb.annotation.SysLog;
import com.yb.entity.CertificateMaterialEntity;
import com.yb.service.CertificateMaterialService;
import com.yb.service.FileStorageService;
import com.yb.utils.*;

@RestController
@RequestMapping("/certificateMaterial")
public class CertificateMaterialController extends BaseController<CertificateMaterialEntity, CertificateMaterialService> {

    @Autowired
    private CertificateMaterialService certificateMaterialService;

    @Autowired
    private FileStorageService fileStorageService;

    @Value("${bailian.api-key}")
    private String apiKey;

    @Value("${bailian.model:qwen-plus}")
    private String model;

    @Value("${bailian.url}")
    private String apiUrl;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    protected String getTableName() {
        return "certificate_material";
    }

    @Override
    @RequestMapping("/page")
    public R page(@RequestParam Map<String, Object> params, CertificateMaterialEntity entity,
            HttpServletRequest request) {
        QueryWrapper<CertificateMaterialEntity> ew = new QueryWrapper<>();
        PageUtils page = certificateMaterialService.queryPage(params,
                MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, entity), params), params));
        Map<String, String> deSens = new HashMap<>();
        DeSensUtil.desensitize(page, deSens);
        return R.ok().put("data", page);
    }

    @IgnoreAuth
    @RequestMapping("/list")
    public R list(@RequestParam Map<String, Object> params, CertificateMaterialEntity entity,
            HttpServletRequest request) {
        QueryWrapper<CertificateMaterialEntity> ew = new QueryWrapper<>();
        PageUtils page = certificateMaterialService.queryPage(params,
                MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, entity), params), params));
        Map<String, String> deSens = new HashMap<>();
        DeSensUtil.desensitize(page, deSens);
        return R.ok().put("data", page);
    }

    @RequestMapping("/lists")
    public R lists(CertificateMaterialEntity entity) {
        QueryWrapper<CertificateMaterialEntity> ew = new QueryWrapper<>();
        ew.allEq(MPUtil.allEQMapPre(entity, "certificate_material"));
        return R.ok().put("data", certificateMaterialService.selectListView(ew));
    }

    @RequestMapping("/query")
    public R query(CertificateMaterialEntity entity) {
        QueryWrapper<CertificateMaterialEntity> ew = new QueryWrapper<>();
        ew.allEq(MPUtil.allEQMapPre(entity, "certificate_material"));
        return R.ok().put("data", certificateMaterialService.selectView(ew));
    }

    @Override
    @RequestMapping("/add")
    @SysLog("前台新增数据")
    public R add(@RequestBody CertificateMaterialEntity entity, HttpServletRequest request) {
        if (entity.getAddTime() == null) {
            entity.setAddTime(new Date());
        }
        baseService.save(entity);

        // 如果有上传图片，自动触发AI审核
        if (entity.getImagePath() != null && !entity.getImagePath().isEmpty()) {
            try {
                String absolutePath = fileStorageService.resolveLocalPath(entity.getImagePath());
                doAiReview(entity, absolutePath);
                baseService.updateById(entity);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        return R.ok().put("data", entity);
    }
    @RequestMapping("/uploadAndReview")
    @SysLog("上传证明材料并AI审核")
    public R uploadAndReview(@RequestParam("file") MultipartFile file,
                             @RequestParam Map<String, Object> params,
                             HttpServletRequest request) {
        try {
            if (file.isEmpty()) {
                return R.error("上传文件不能为空");
            }

            String originalFilename = file.getOriginalFilename();
            if (originalFilename == null || !originalFilename.contains(".")) {
                return R.error("文件名不合法");
            }
            originalFilename = URLDecoder.decode(originalFilename, "UTF-8");
            String fileExt = originalFilename.substring(originalFilename.lastIndexOf(".") + 1);

            String fileName = System.currentTimeMillis() + "_" + new Random().nextInt(1000) + "." + fileExt;
            fileStorageService.save(file, fileName);

            // 创建记录
            CertificateMaterialEntity entity = new CertificateMaterialEntity();
            entity.setStudentNo(params.get("studentNo") != null ? params.get("studentNo").toString() : "");
            entity.setStudentName(params.get("studentName") != null ? params.get("studentName").toString() : "");
            entity.setDepartment(params.get("department") != null ? params.get("department").toString() : "");
            entity.setClassName(params.get("className") != null ? params.get("className").toString() : "");
            entity.setCertificateType(params.get("certificateType") != null ? params.get("certificateType").toString() : "");
            entity.setImagePath(fileName);
            entity.setReviewStatus("待审核");
            entity.setAddTime(new Date());
            certificateMaterialService.save(entity);

            // 执行AI审核
            doAiReview(entity, fileStorageService.resolveLocalPath(fileName));

            certificateMaterialService.updateById(entity);

            return R.ok("上传并审核完成").put("data", entity);
        } catch (Exception e) {
            e.printStackTrace();
            return R.error("上传审核失败: " + e.getMessage());
        }
    }

    /**
     * 对已有记录执行AI审核
     */
    @RequestMapping("/review/{id}")
    @SysLog("AI审核证明材料")
    public R review(@PathVariable Long id) {
        try {
            CertificateMaterialEntity entity = certificateMaterialService.getById(id);
            if (entity == null) {
                return R.error("记录不存在");
            }

            String absoluteImagePath = fileStorageService.resolveLocalPath(entity.getImagePath());
            doAiReview(entity, absoluteImagePath);
            certificateMaterialService.updateById(entity);

            return R.ok("AI审核完成").put("data", entity);
        } catch (Exception e) {
            e.printStackTrace();
            return R.error("AI审核失败: " + e.getMessage());
        }
    }

    /**
     * 批量AI审核
     */
    @RequestMapping("/batchReview")
    @SysLog("批量AI审核")
    public R batchReview(@RequestBody Long[] ids) {
        int success = 0, fail = 0;
        for (Long id : ids) {
            try {
                CertificateMaterialEntity entity = certificateMaterialService.getById(id);
                if (entity == null) continue;

                String absoluteImagePath = fileStorageService.resolveLocalPath(entity.getImagePath());
                doAiReview(entity, absoluteImagePath);
                certificateMaterialService.updateById(entity);
                success++;
            } catch (Exception e) {
                fail++;
            }
        }
        Map<String, Object> result = new HashMap<>();
        result.put("total", ids.length);
        result.put("success", success);
        result.put("fail", fail);
        return R.ok("批量审核完成: 成功" + success + "条, 失败" + fail + "条").put("data", result);
    }

    /**
     * 执行AI审核核心逻辑 — OCR + AI内容核验
     */
    private void doAiReview(CertificateMaterialEntity entity, String absoluteImagePath) {
        // Step 1: OCR文字识别
        try {
            String ocrText = BaiduUtil.generalString(absoluteImagePath, true);
            if (ocrText != null && !ocrText.isEmpty()) {
                entity.setOcrText(ocrText);
                entity.setOcrStatus("成功");
            } else {
                entity.setOcrText("");
                entity.setOcrStatus("失败");
                entity.setReviewStatus("审核失败");
                entity.setReviewResult("不通过");
                entity.setReviewDetail("{\"error\":\"OCR识别失败，无法提取文字内容\"}");
                entity.setReviewTime(new Date());
                return;
            }
        } catch (Exception e) {
            entity.setOcrStatus("失败");
            entity.setReviewStatus("审核失败");
            entity.setReviewResult("不通过");
            entity.setReviewDetail("{\"error\":\"OCR异常: " + e.getMessage() + "\"}");
            entity.setReviewTime(new Date());
            return;
        }

        // Step 2: AI内容核验
        try {
            String aiResponse = callBailianAI(entity);
            Map<String, Object> reviewResult = parseAIResponse(aiResponse);

            entity.setMissingMaterial(reviewResult.get("missingMaterial") != null ?
                    reviewResult.get("missingMaterial").toString() : "正常");
            entity.setFraudRisk(reviewResult.get("fraudRisk") != null ?
                    reviewResult.get("fraudRisk").toString() : "正常");
            entity.setFormatError(reviewResult.get("formatError") != null ?
                    reviewResult.get("formatError").toString() : "正常");
            entity.setConsistencyCheck(reviewResult.get("consistencyCheck") != null ?
                    reviewResult.get("consistencyCheck").toString() : "正常");
            entity.setAuthenticityCheck(reviewResult.get("authenticityCheck") != null ?
                    reviewResult.get("authenticityCheck").toString() : "正常");
            entity.setReviewResult(reviewResult.get("overallResult") != null ?
                    reviewResult.get("overallResult").toString() : "存疑");
            entity.setReviewDetail(objectMapper.writeValueAsString(reviewResult));
            entity.setReviewStatus("已审核");
        } catch (Exception e) {
            entity.setReviewStatus("审核失败");
            entity.setReviewResult("存疑");
            entity.setReviewDetail("{\"error\":\"AI分析异常: " + e.getMessage() + "\"}");
        }
        entity.setReviewTime(new Date());
    }

    /**
     * 调用阿里云百炼AI进行内容核验
     */
    private String callBailianAI(CertificateMaterialEntity entity) throws Exception {
        List<Map<String, String>> messages = new ArrayList<>();

        Map<String, String> systemMsg = new HashMap<>();
        systemMsg.put("role", "system");
        systemMsg.put("content",
            "你是奖助学金管理系统的证明材料智能审核专家。你的任务是对OCR提取的证明材料文本进行五大维度审核：\n" +
            "1. 材料缺失：检查材料是否缺少关键信息（如无公章、无签名、无日期、无编号、无签发单位等）\n" +
            "2. 信息造假：检查是否有明显伪造痕迹（信息矛盾、印章可疑、内容不符合常识等）\n" +
            "3. 格式错误：检查材料格式是否规范（格式是否符合该类型证明的基本要求）\n" +
            "4. 信息一致性：检查材料内信息是否与已知学生信息一致\n" +
            "5. 证件真伪：综合判断证件真实性\n\n" +
            "证件类型标准：\n" +
            "- 贫困证明：应含民政部门公章、学生姓名、身份证号、家庭收入情况、签发日期\n" +
            "- 低保：应含低保证编号、签发部门、有效期、户主信息、家庭成员\n" +
            "- 村委证明：应含村委会公章、学生姓名、家庭情况说明、村委负责人签名、日期\n" +
            "- 获奖证书：应含奖项名称、颁发单位公章、获奖人姓名、获奖日期\n\n" +
            "请严格返回以下JSON格式，不要包含任何其他文字或markdown标记：\n" +
            "{\"missingMaterial\":\"正常或缺失\",\"missingDetail\":\"具体缺失项\",\"fraudRisk\":\"正常或可疑\",\"fraudDetail\":\"可疑点描述\",\"formatError\":\"正常或异常\",\"formatDetail\":\"格式问题\",\"consistencyCheck\":\"正常或不一致\",\"consistencyDetail\":\"不一致内容\",\"authenticityCheck\":\"正常或存疑\",\"authenticityDetail\":\"真伪分析\",\"overallResult\":\"通过或存疑或不通过\",\"summary\":\"总体评价\"}"
        );
        messages.add(systemMsg);

        Map<String, String> userMsg = new HashMap<>();
        userMsg.put("role", "user");
        userMsg.put("content",
            "请审核以下证明材料：\n\n" +
            "证件类型：" + entity.getCertificateType() + "\n\n" +
            "已知学生信息：\n" +
            "- 姓名：" + (entity.getStudentName() != null ? entity.getStudentName() : "未知") + "\n" +
            "- 学号：" + (entity.getStudentNo() != null ? entity.getStudentNo() : "未知") + "\n" +
            "- 院系：" + (entity.getDepartment() != null ? entity.getDepartment() : "未知") + "\n" +
            "- 班级：" + (entity.getClassName() != null ? entity.getClassName() : "未知") + "\n\n" +
            "OCR提取的文本内容：\n" + entity.getOcrText()
        );
        messages.add(userMsg);

        Map<String, Object> reqBody = new HashMap<>();
        reqBody.put("model", model);
        reqBody.put("messages", messages);
        reqBody.put("temperature", 0.3);
        reqBody.put("max_tokens", 2000);

        HttpURLConnection conn = (HttpURLConnection) new URI(apiUrl).toURL().openConnection();
        conn.setRequestMethod("POST");
        conn.setRequestProperty("Authorization", "Bearer " + apiKey);
        conn.setRequestProperty("Content-Type", "application/json");
        conn.setDoOutput(true);
        conn.setConnectTimeout(30000);
        conn.setReadTimeout(30000);

        try (OutputStream os = conn.getOutputStream()) {
            os.write(objectMapper.writeValueAsBytes(reqBody));
        }

        String response = new String(conn.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        Map<String, Object> respMap = objectMapper.readValue(response, Map.class);

        List<Map<String, Object>> choices = (List<Map<String, Object>>) respMap.get("choices");
        if (choices != null && !choices.isEmpty()) {
            Map<String, Object> message = (Map<String, Object>) choices.get(0).get("message");
            return message.get("content") != null ? message.get("content").toString() : "";
        }
        throw new RuntimeException("AI未返回有效响应");
    }

    /**
     * 解析AI返回的JSON，支持非标准格式的容错处理
     */
    private Map<String, Object> parseAIResponse(String aiResponse) {
        Map<String, Object> defaultResult = new HashMap<>();
        defaultResult.put("missingMaterial", "正常");
        defaultResult.put("fraudRisk", "正常");
        defaultResult.put("formatError", "正常");
        defaultResult.put("consistencyCheck", "正常");
        defaultResult.put("authenticityCheck", "正常");
        defaultResult.put("overallResult", "存疑");
        defaultResult.put("summary", "AI返回解析失败");

        if (aiResponse == null || aiResponse.trim().isEmpty()) {
            return defaultResult;
        }

        try {
            // 尝试直接解析
            String jsonStr = aiResponse.trim();
            // 移除可能的markdown代码块标记
            if (jsonStr.startsWith("```json")) {
                jsonStr = jsonStr.substring(7);
            }
            if (jsonStr.startsWith("```")) {
                jsonStr = jsonStr.substring(3);
            }
            if (jsonStr.endsWith("```")) {
                jsonStr = jsonStr.substring(0, jsonStr.length() - 3);
            }
            jsonStr = jsonStr.trim();

            // 尝试提取JSON对象
            int start = jsonStr.indexOf('{');
            int end = jsonStr.lastIndexOf('}');
            if (start >= 0 && end > start) {
                jsonStr = jsonStr.substring(start, end + 1);
            }

            return objectMapper.readValue(jsonStr, Map.class);
        } catch (Exception e) {
            defaultResult.put("summary", "AI返回解析失败: " + e.getMessage());
            defaultResult.put("rawResponse", aiResponse);
            return defaultResult;
        }
    }

}
