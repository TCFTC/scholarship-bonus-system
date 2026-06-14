package com.yb.service;

import com.alibaba.excel.EasyExcel;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.yb.entity.DisciplinaryRecordEntity;
import com.yb.entity.DisciplinaryRecordExcelData;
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
public class StudentDisciplinaryExportService {

    @Autowired
    private DisciplinaryRecordService disciplinaryRecordService;

    @Autowired
    private AiStudentResolver studentResolver;

    @Autowired
    private AiExportFileService exportFileService;

    public Map<String, String> export(String studentNo, String studentName) throws IOException {
        ResolvedStudent student = studentResolver.resolve(studentNo, studentName);
        List<DisciplinaryRecordEntity> list = disciplinaryRecordService.list(
                new QueryWrapper<DisciplinaryRecordEntity>()
                        .eq("student_no", student.studentNo())
                        .orderByDesc("violation_date"));

        if (list.isEmpty()) {
            throw new IllegalArgumentException("该学生暂无违纪记录");
        }

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        List<DisciplinaryRecordExcelData> rows = new ArrayList<>();
        for (DisciplinaryRecordEntity e : list) {
            DisciplinaryRecordExcelData row = new DisciplinaryRecordExcelData();
            row.setStudentNo(e.getStudentNo());
            row.setStudentName(e.getStudentName());
            row.setDepartment(e.getDepartment());
            row.setClassName(e.getClassName());
            row.setViolationType(e.getViolationType());
            row.setViolationDescription(e.getViolationDescription());
            row.setViolationDate(e.getViolationDate() != null ? sdf.format(e.getViolationDate()) : "");
            row.setStatus(StringUtils.defaultString(e.getStatus(), ""));
            rows.add(row);
        }

        byte[] bytes;
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            EasyExcel.write(out, DisciplinaryRecordExcelData.class).sheet("违纪记录").doWrite(rows);
            bytes = out.toByteArray();
        }

        String displayName = AiExportFileService.sanitizeFileName(student.studentName())
                + "_" + student.studentNo() + "_违纪记录.xlsx";
        String storageKey = "disciplinary_" + student.studentNo() + "_" + System.currentTimeMillis() + ".xlsx";
        exportFileService.saveBytes(storageKey, bytes);

        Map<String, String> extra = new HashMap<>();
        extra.put("studentNo", student.studentNo());
        extra.put("studentName", student.studentName());
        extra.put("recordCount", String.valueOf(rows.size()));
        extra.put("exportType", "disciplinary");
        return exportFileService.saveAndPackage(storageKey, displayName, extra);
    }
}
