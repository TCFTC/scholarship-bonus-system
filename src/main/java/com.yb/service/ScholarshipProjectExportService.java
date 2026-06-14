package com.yb.service;

import com.alibaba.excel.EasyExcel;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.yb.dto.export.ScholarshipProjectExcelRow;
import com.yb.entity.BusinessInfoEntity;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ScholarshipProjectExportService {

    @Autowired
    private BusinessInfoService businessInfoService;

    @Autowired
    private AiExportFileService exportFileService;

    /**
     * @param projectCategory 可选：奖学金项目 / 助学金项目 / 优秀干部 / 其他
     */
    public Map<String, String> export(String projectCategory) throws IOException {
        QueryWrapper<BusinessInfoEntity> wrapper = new QueryWrapper<BusinessInfoEntity>().orderByDesc("add_time");
        if (StringUtils.isNotBlank(projectCategory)) {
            wrapper.eq("project_category", projectCategory.trim());
        }
        List<BusinessInfoEntity> list = businessInfoService.list(wrapper);
        if (list.isEmpty()) {
            throw new IllegalArgumentException(StringUtils.isNotBlank(projectCategory)
                    ? "未找到类别为「" + projectCategory + "」的奖助学金项目"
                    : "系统中暂无奖助学金项目");
        }

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        List<ScholarshipProjectExcelRow> rows = new ArrayList<>();
        for (BusinessInfoEntity e : list) {
            ScholarshipProjectExcelRow row = new ScholarshipProjectExcelRow();
            row.setBusinessName(e.getBusinessName());
            row.setProjectCategory(e.getProjectCategory());
            row.setAmount(e.getAmount());
            row.setRequiredFile(StringUtils.defaultString(e.getRequiredFile(), ""));
            row.setStoreupCount(e.getStoreupCount());
            row.setDiscussCount(e.getDiscussCount());
            row.setAddTime(e.getAddTime() != null ? sdf.format(e.getAddTime()) : "");
            rows.add(row);
        }

        byte[] bytes;
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            EasyExcel.write(out, ScholarshipProjectExcelRow.class).sheet("奖助学金项目").doWrite(rows);
            bytes = out.toByteArray();
        }

        String categorySuffix = StringUtils.isNotBlank(projectCategory)
                ? "_" + AiExportFileService.sanitizeFileName(projectCategory) : "";
        String displayName = "奖助学金项目" + categorySuffix + ".xlsx";
        String storageKey = "project_" + System.currentTimeMillis() + ".xlsx";
        exportFileService.saveBytes(storageKey, bytes);

        Map<String, String> extra = new HashMap<>();
        extra.put("recordCount", String.valueOf(rows.size()));
        extra.put("exportType", "project");
        if (StringUtils.isNotBlank(projectCategory)) {
            extra.put("projectCategory", projectCategory.trim());
        }
        return exportFileService.saveAndPackage(storageKey, displayName, extra);
    }
}
