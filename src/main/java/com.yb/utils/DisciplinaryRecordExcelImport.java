package com.yb.utils;

import com.yb.entity.DisciplinaryRecordEntity;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.*;

/**
 * 违纪记录 Excel 导入：兼容系统模板、列表导出及 WPS/Excel 制作的单表头文件。
 */
public final class DisciplinaryRecordExcelImport {

    private static final Map<String, List<String>> HEADER_ALIASES = Map.of(
            "studentNo", List.of("学号", "student_no", "studentNo"),
            "studentName", List.of("学生姓名", "student_name", "studentName"),
            "department", List.of("院系", "department"),
            "className", List.of("班级", "class_name", "className"),
            "violationType", List.of("违纪类型", "violation_type", "violationType"),
            "violationDescription", List.of("违纪描述", "违纪说明", "violation_description", "violationDescription"),
            "violationDate", List.of("违纪日期", "违纪时间", "violation_date", "violationDate"),
            "status", List.of("状态", "status")
    );

    private static final Set<String> SUB_HEADER_MARKERS = Set.of("违纪说明", "违纪时间");

    private DisciplinaryRecordExcelImport() {
    }

    public static class ImportResult {
        public final List<DisciplinaryRecordEntity> entities = new ArrayList<>();
        public final List<String> errors = new ArrayList<>();
        public int failCount;
    }

    public static ImportResult parse(MultipartFile file) throws IOException {
        ImportResult result = new ImportResult();
        try (Workbook workbook = openWorkbook(file)) {
            Sheet sheet = workbook.getSheetAt(0);
            if (sheet == null) {
                result.errors.add("Excel 工作表为空");
                result.failCount = 1;
                return result;
            }

            int headerRowIndex = findHeaderRowIndex(sheet);
            if (headerRowIndex < 0) {
                result.errors.add("未识别到表头行，请确认第一行包含「学号」列");
                result.failCount = 1;
                return result;
            }

            Row headerRow = sheet.getRow(headerRowIndex);
            Map<String, Integer> columnIndex = mapHeaderColumns(headerRow);
            if (!columnIndex.containsKey("studentNo")) {
                result.errors.add("未识别到「学号」列，请下载系统导入模板或按模板填写表头");
                result.failCount = 1;
                return result;
            }

            int dataStartRow = headerRowIndex + 1;
            if (dataStartRow <= sheet.getLastRowNum() && isSubHeaderRow(sheet.getRow(dataStartRow), columnIndex)) {
                dataStartRow++;
            }

            FormulaEvaluator evaluator = workbook.getCreationHelper().createFormulaEvaluator();
            for (int rowIndex = dataStartRow; rowIndex <= sheet.getLastRowNum(); rowIndex++) {
                Row row = sheet.getRow(rowIndex);
                if (row == null || isBlankDataRow(row, columnIndex, evaluator)) {
                    continue;
                }
                int displayRow = rowIndex + 1;
                try {
                    String studentNo = readCell(row, columnIndex.get("studentNo"), evaluator);
                    if (StringUtils.isBlank(studentNo)) {
                        result.failCount++;
                        result.errors.add("第" + displayRow + "行：学号为空");
                        continue;
                    }

                    DisciplinaryRecordEntity entity = new DisciplinaryRecordEntity();
                    entity.setStudentNo(studentNo.trim());
                    entity.setStudentName(readOptional(row, columnIndex, "studentName", evaluator));
                    entity.setDepartment(readOptional(row, columnIndex, "department", evaluator));
                    entity.setClassName(readOptional(row, columnIndex, "className", evaluator));
                    entity.setViolationType(readOptional(row, columnIndex, "violationType", evaluator));
                    entity.setViolationDescription(readOptional(row, columnIndex, "violationDescription", evaluator));

                    String violationDateRaw = readOptional(row, columnIndex, "violationDate", evaluator);
                    if (StringUtils.isNotBlank(violationDateRaw)) {
                        entity.setViolationDate(ExcelDateUtil.parseToDate(violationDateRaw.trim()));
                    }

                    String status = readOptional(row, columnIndex, "status", evaluator);
                    entity.setStatus(StringUtils.isBlank(status) ? "有效" : status.trim());
                    result.entities.add(entity);
                } catch (Exception e) {
                    result.failCount++;
                    result.errors.add("第" + displayRow + "行：" + e.getMessage());
                }
            }
        }
        return result;
    }

    public static Workbook openWorkbook(MultipartFile file) throws IOException {
        try {
            return new XSSFWorkbook(file.getInputStream());
        } catch (Exception e) {
            return new HSSFWorkbook(file.getInputStream());
        }
    }

    private static int findHeaderRowIndex(Sheet sheet) {
        int last = Math.min(sheet.getLastRowNum(), 5);
        for (int i = 0; i <= last; i++) {
            Row row = sheet.getRow(i);
            if (row == null) {
                continue;
            }
            Map<String, Integer> cols = mapHeaderColumns(row);
            if (cols.containsKey("studentNo")) {
                return i;
            }
        }
        return -1;
    }

    private static Map<String, Integer> mapHeaderColumns(Row headerRow) {
        Map<String, Integer> columnIndex = new HashMap<>();
        if (headerRow == null) {
            return columnIndex;
        }
        short lastCell = headerRow.getLastCellNum();
        for (int i = 0; i < lastCell; i++) {
            Cell cell = headerRow.getCell(i);
            String header = ExcelImportUtil.readCellValue(cell, null).trim();
            if (header.isEmpty()) {
                continue;
            }
            for (Map.Entry<String, List<String>> entry : HEADER_ALIASES.entrySet()) {
                if (entry.getValue().contains(header)) {
                    columnIndex.putIfAbsent(entry.getKey(), i);
                    break;
                }
            }
        }
        return columnIndex;
    }

    private static boolean isSubHeaderRow(Row row, Map<String, Integer> columnIndex) {
        if (row == null) {
            return false;
        }
        String studentNo = readCell(row, columnIndex.get("studentNo"), null);
        if (StringUtils.isNotBlank(studentNo)) {
            return false;
        }
        for (int i = 0; i < row.getLastCellNum(); i++) {
            Cell cell = row.getCell(i);
            String val = ExcelImportUtil.readCellValue(cell, null).trim();
            if (SUB_HEADER_MARKERS.contains(val)) {
                return true;
            }
        }
        return false;
    }

    private static boolean isBlankDataRow(Row row, Map<String, Integer> columnIndex, FormulaEvaluator evaluator) {
        for (Integer colIdx : columnIndex.values()) {
            if (StringUtils.isNotBlank(readCell(row, colIdx, evaluator))) {
                return false;
            }
        }
        return true;
    }

    private static String readOptional(Row row, Map<String, Integer> columnIndex, String field,
            FormulaEvaluator evaluator) {
        Integer idx = columnIndex.get(field);
        if (idx == null) {
            return null;
        }
        String value = readCell(row, idx, evaluator);
        return StringUtils.isBlank(value) ? null : value.trim();
    }

    private static String readCell(Row row, Integer colIndex, FormulaEvaluator evaluator) {
        if (colIndex == null || row == null) {
            return "";
        }
        return ExcelImportUtil.readCellValue(row.getCell(colIndex), evaluator).trim();
    }
}
