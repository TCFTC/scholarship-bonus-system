package com.yb.utils;

import com.yb.service.CommonService;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Excel 通用导入：单元格按 Excel 显示值原样读取，不做日期/数字额外转换。
 */
public final class ExcelImportUtil {

    private static final DataFormatter CELL_FORMATTER = new DataFormatter();

    private ExcelImportUtil() {
    }

    public static R importExcel(CommonService commonService, String tableName, MultipartFile file)
            throws IOException {
        Workbook workbook;
        try {
            workbook = new XSSFWorkbook(file.getInputStream());
        } catch (Exception e) {
            workbook = new HSSFWorkbook(file.getInputStream());
        }
        try {
            Sheet sheet = workbook.getSheetAt(0);
            Row headerRow = sheet.getRow(0);
            if (headerRow == null) {
                return R.error("文件为空");
            }

            Map<String, Object> params = new HashMap<>();
            params.put("table", toTableName(tableName));
            List<Map<String, Object>> columns = commonService.getTableColumns(params);

            List<String> colNames = new ArrayList<>();
            for (int i = 0; i < headerRow.getPhysicalNumberOfCells(); i++) {
                Cell headerCell = headerRow.getCell(i);
                String headerVal = headerCell == null ? "" : readCellValue(headerCell, null).trim();
                String matched = matchColumnName(headerVal, columns);
                colNames.add(matched != null ? matched : "");
            }

            List<Integer> validIndexes = new ArrayList<>();
            List<String> validColNames = new ArrayList<>();
            for (int i = 0; i < colNames.size(); i++) {
                if (!colNames.get(i).isEmpty()) {
                    validIndexes.add(i);
                    validColNames.add(colNames.get(i));
                }
            }
            if (validColNames.isEmpty()) {
                return R.error("未识别到有效表头，请使用系统导出的 Excel 或下载导入模板");
            }

            FormulaEvaluator evaluator = workbook.getCreationHelper().createFormulaEvaluator();
            List<List<String>> valuesList = new ArrayList<>();
            for (int r = 1; r <= sheet.getLastRowNum(); r++) {
                Row row = sheet.getRow(r);
                if (row == null) {
                    continue;
                }
                List<String> vals = new ArrayList<>();
                boolean hasData = false;
                for (int idx : validIndexes) {
                    Cell cell = row.getCell(idx);
                    String val = readCellValue(cell, evaluator).trim();
                    vals.add(val);
                    if (!val.isEmpty()) {
                        hasData = true;
                    }
                }
                if (hasData) {
                    valuesList.add(vals);
                }
            }

            Map<String, Object> insertParams = new HashMap<>();
            insertParams.put("table", toTableName(tableName));
            insertParams.put("columns", validColNames);
            insertParams.put("valuesList", valuesList);
            commonService.batchInsert(insertParams);
            return R.ok("成功导入 " + valuesList.size() + " 条数据");
        } finally {
            workbook.close();
        }
    }

    /**
     * 读取单元格在 Excel 中的显示文本，日期/数字不做二次处理。
     */
    public static String readCellValue(Cell cell, FormulaEvaluator evaluator) {
        if (cell == null) {
            return "";
        }
        if (evaluator != null) {
            return CELL_FORMATTER.formatCellValue(cell, evaluator);
        }
        return CELL_FORMATTER.formatCellValue(cell);
    }

    static String matchColumnName(String headerVal, List<Map<String, Object>> columns) {
        if (headerVal == null || headerVal.isEmpty()) {
            return null;
        }
        for (Map<String, Object> col : columns) {
            if (headerMatches(headerVal, col)) {
                return col.get("COLUMN_NAME").toString();
            }
        }
        return null;
    }

    private static boolean headerMatches(String headerVal, Map<String, Object> col) {
        String name = col.get("COLUMN_NAME").toString();
        String comment = col.get("COLUMN_COMMENT") != null
                ? col.get("COLUMN_COMMENT").toString().trim() : "";
        if (headerVal.equals(name) || headerVal.equals(comment)) {
            return true;
        }
        if (headerVal.equals(snakeToCamel(name))) {
            return true;
        }
        if ("violation_date".equals(name) && ("违纪日期".equals(headerVal) || "违纪时间".equals(headerVal))) {
            return true;
        }
        if ("violation_description".equals(name) && ("违纪描述".equals(headerVal) || "违纪说明".equals(headerVal))) {
            return true;
        }
        return false;
    }

    private static String toTableName(String camelCase) {
        return camelCase.replaceAll("([a-z])([A-Z])", "$1_$2").toLowerCase();
    }

    private static String snakeToCamel(String snake) {
        if (snake == null || snake.isEmpty()) {
            return snake;
        }
        StringBuilder sb = new StringBuilder();
        boolean upper = false;
        for (char ch : snake.toCharArray()) {
            if (ch == '_') {
                upper = true;
                continue;
            }
            sb.append(upper ? Character.toUpperCase(ch) : ch);
            upper = false;
        }
        return sb.toString();
    }
}
