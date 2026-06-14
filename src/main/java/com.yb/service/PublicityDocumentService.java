package com.yb.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.yb.entity.ApplicationInfoEntity;
import com.yb.entity.PublicityPeriodEntity;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 公示期公示文件生成（HTML，便于浏览器查看与下载）
 */
@Service
public class PublicityDocumentService {

    private static final int MAX_LIST_ROWS = 200;

    @Autowired
    private FileStorageService fileStorageService;

    @Autowired
    private ApplicationInfoService applicationInfoService;

    /**
     * 根据公示期信息生成 HTML 公示文件并返回存储路径与展示名
     */
    public Map<String, String> generateHtmlDocument(PublicityPeriodEntity period) throws IOException {
        if (period == null || period.getId() == null) {
            throw new IllegalArgumentException("公示期不存在");
        }
        SimpleDateFormat dt = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        String start = period.getStartTime() != null ? dt.format(period.getStartTime()) : "—";
        String end = period.getEndTime() != null ? dt.format(period.getEndTime()) : "—";

        QueryWrapper<ApplicationInfoEntity> ew = new QueryWrapper<>();
        ew.in("audit_status", "初审", "终审").orderByDesc("id").last("limit " + MAX_LIST_ROWS);
        List<ApplicationInfoEntity> apps = applicationInfoService.list(ew);
        if (apps.isEmpty()) {
            ew = new QueryWrapper<ApplicationInfoEntity>().orderByDesc("id").last("limit " + MAX_LIST_ROWS);
            apps = applicationInfoService.list(ew);
        }

        StringBuilder rows = new StringBuilder();
        int idx = 1;
        for (ApplicationInfoEntity app : apps) {
            rows.append("<tr><td>").append(idx++).append("</td>")
                    .append("<td>").append(esc(app.getStudentNo())).append("</td>")
                    .append("<td>").append(esc(app.getStudentName())).append("</td>")
                    .append("<td>").append(esc(app.getDepartment())).append("</td>")
                    .append("<td>").append(esc(app.getClassName())).append("</td>")
                    .append("<td>").append(esc(app.getBusinessName())).append("</td>")
                    .append("<td>").append(app.getTotalAmount() != null ? app.getTotalAmount() : "—").append("</td>")
                    .append("<td>").append(esc(app.getAuditStatus())).append("</td></tr>\n");
        }
        if (idx == 1) {
            rows.append("<tr><td colspan=\"8\" style=\"text-align:center;color:#666;\">暂无申请数据</td></tr>");
        }

        String html = "<!DOCTYPE html><html lang=\"zh-CN\"><head><meta charset=\"UTF-8\"/>"
                + "<meta name=\"viewport\" content=\"width=device-width,initial-scale=1\"/>"
                + "<title>" + esc(period.getTitle()) + "</title>"
                + "<style>"
                + "body{font-family:'Noto Sans SC','Microsoft YaHei',sans-serif;max-width:960px;margin:24px auto;padding:0 16px;color:#222;line-height:1.6;}"
                + "h1{text-align:center;font-size:22px;margin:24px 0 8px;}"
                + ".meta{text-align:center;color:#555;font-size:14px;margin-bottom:24px;}"
                + ".box{border:1px solid #ccc;padding:16px;margin:16px 0;background:#fafafa;}"
                + "table{width:100%;border-collapse:collapse;font-size:13px;margin-top:12px;}"
                + "th,td{border:1px solid #999;padding:8px;text-align:center;}"
                + "th{background:#e8eef5;}"
                + ".footer{margin-top:32px;font-size:12px;color:#888;text-align:right;}"
                + "</style></head><body>"
                + "<h1>" + esc(period.getTitle()) + "</h1>"
                + "<p class=\"meta\">业务类型：" + esc(period.getBusinessType()) + "　|　公示期："
                + start + " 至 " + end + "</p>"
                + "<div class=\"box\"><p><strong>公示说明</strong></p><p>"
                + esc(StringUtils.defaultIfBlank(period.getRemark(),
                "根据奖助学金评定工作安排，现将拟推荐名单予以公示。公示期内，全校师生可通过系统「公示与备案」栏目提交反馈意见。"))
                + "</p></div>"
                + "<h2 style=\"font-size:16px;\">拟推荐名单</h2>"
                + "<table><thead><tr><th>序号</th><th>学号</th><th>姓名</th><th>院系</th><th>班级</th>"
                + "<th>申请项目</th><th>金额(元)</th><th>审核状态</th></tr></thead><tbody>"
                + rows
                + "</tbody></table>"
                + "<p class=\"footer\">生成时间：" + dt.format(new java.util.Date())
                + "　|　奖助学金管理系统</p></body></html>";

        String storageName = "publicity_doc_" + period.getId() + "_" + System.currentTimeMillis() + ".html";
        fileStorageService.saveText(storageName, html);

        String displayName = sanitizeFileName(period.getTitle()) + "_公示文件.html";
        Map<String, String> result = new HashMap<>();
        result.put("publicityFile", "upload/" + storageName);
        result.put("publicityFileName", displayName);
        return result;
    }

    private static String esc(String s) {
        if (s == null) {
            return "";
        }
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;");
    }

    private static String sanitizeFileName(String title) {
        if (StringUtils.isBlank(title)) {
            return "公示";
        }
        return title.replaceAll("[\\\\/:*?\"<>|]", "_").trim();
    }
}
