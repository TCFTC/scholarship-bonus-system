package com.yb.utils;

import org.apache.commons.lang3.StringUtils;
import org.apache.poi.ss.usermodel.DateUtil;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.TimeZone;

/**
 * Excel 日期解析，统一输出 yyyy-MM-dd 对应的 Date（当天 00:00:00，GMT+8）。
 */
public final class ExcelDateUtil {

    private static final String OUTPUT_PATTERN = "yyyy-MM-dd";
    private static final String[] INPUT_PATTERNS = {
            "yyyy-MM-dd",
            "yyyy/MM/dd",
            "yyyy/M/d",
            "yyyy.MM.dd",
            "yyyy.M.d",
            "yyyy年M月d日",
            "yyyy-MM-dd HH:mm:ss",
            "yyyy/MM/dd HH:mm:ss"
    };

    private ExcelDateUtil() {
    }

    public static Date parseToDate(String raw) {
        if (StringUtils.isBlank(raw)) {
            return null;
        }
        String value = raw.trim();
        if (isExcelSerial(value)) {
            return truncateToDate(DateUtil.getJavaDate(Double.parseDouble(value)));
        }
        for (String pattern : INPUT_PATTERNS) {
            try {
                SimpleDateFormat parser = newSimpleDateFormat(pattern);
                return truncateToDate(parser.parse(value));
            } catch (ParseException ignored) {
            }
        }
        throw new IllegalArgumentException("日期格式不正确，请使用 yyyy-MM-dd，当前值：" + value);
    }

    public static String formatYyyyMmDd(Date date) {
        if (date == null) {
            return "";
        }
        return newSimpleDateFormat(OUTPUT_PATTERN).format(date);
    }

    private static boolean isExcelSerial(String value) {
        if (!value.matches("\\d+(\\.\\d+)?")) {
            return false;
        }
        double serial = Double.parseDouble(value);
        return serial >= 1 && serial <= 100000;
    }

    private static Date truncateToDate(Date date) {
        try {
            SimpleDateFormat formatter = newSimpleDateFormat(OUTPUT_PATTERN);
            return formatter.parse(formatter.format(date));
        } catch (ParseException e) {
            throw new IllegalArgumentException("日期解析失败", e);
        }
    }

    private static SimpleDateFormat newSimpleDateFormat(String pattern) {
        SimpleDateFormat sdf = new SimpleDateFormat(pattern);
        sdf.setLenient(false);
        sdf.setTimeZone(TimeZone.getTimeZone("GMT+8"));
        return sdf;
    }
}
