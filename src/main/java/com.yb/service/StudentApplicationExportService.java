package com.yb.service;

import com.alibaba.excel.EasyExcel;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.yb.dto.export.ApplicationInfoExcelRow;
import com.yb.entity.ApplicationInfoEntity;
import com.yb.enums.AuditStatus;
import com.yb.service.AiStudentResolver.ResolvedStudent;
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
public class StudentApplicationExportService {

    @Autowired
    private ApplicationInfoService applicationInfoService;

    @Autowired
    private AiStudentResolver studentResolver;

    @Autowired
    private AiExportFileService exportFileService;

    public Map<String, String> export(String studentNo, String studentName) throws IOException {
        ResolvedStudent student = studentResolver.resolve(studentNo, studentName);
        List<ApplicationInfoEntity> list = applicationInfoService.list(
                new QueryWrapper<ApplicationInfoEntity>()
                        .eq("student_no", student.studentNo())
                        .orderByDesc("application_time"));

        if (list.isEmpty()) {
            throw new IllegalArgumentException("该学生暂无奖助学金申请记录");
        }

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        List<ApplicationInfoExcelRow> rows = new ArrayList<>();
        for (ApplicationInfoEntity e : list) {
            ApplicationInfoExcelRow row = new ApplicationInfoExcelRow();
            row.setBusinessName(e.getBusinessName());
            row.setApplicationCategory(e.getApplicationCategory());
            row.setTotalAmount(e.getTotalAmount());
            row.setStudentNo(e.getStudentNo());
            row.setStudentName(e.getStudentName());
            row.setDepartment(e.getDepartment());
            row.setClassName(e.getClassName());
            row.setApplicationTime(e.getApplicationTime() != null ? sdf.format(e.getApplicationTime()) : "");
            row.setAuditStatus(formatAuditStatus(e.getAuditStatus()));
            row.setAuditReply(StringUtils.defaultString(e.getAuditReply(), ""));
            row.setStudentEmail(StringUtils.defaultString(e.getStudentEmail(), ""));
            rows.add(row);
        }

        byte[] bytes;
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            EasyExcel.write(out, ApplicationInfoExcelRow.class).sheet("申请信息").doWrite(rows);
            bytes = out.toByteArray();
        }

        String displayName = AiExportFileService.sanitizeFileName(student.studentName())
                + "_" + student.studentNo() + "_申请信息.xlsx";
        String storageKey = "application_" + student.studentNo() + "_" + System.currentTimeMillis() + ".xlsx";
        exportFileService.saveBytes(storageKey, bytes);

        Map<String, String> extra = new HashMap<>();
        extra.put("studentNo", student.studentNo());
        extra.put("studentName", student.studentName());
        extra.put("recordCount", String.valueOf(rows.size()));
        extra.put("exportType", "application");
        return exportFileService.saveAndPackage(storageKey, displayName, extra);
    }

    private static String formatAuditStatus(String raw) {
        if (StringUtils.isBlank(raw)) {
            return "—";
        }
        AuditStatus status = AuditStatus.fromString(raw.trim());
        return status != null ? status.getLabel() : raw;
    }
}
