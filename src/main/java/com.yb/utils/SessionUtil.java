package com.yb.utils;

import jakarta.servlet.http.HttpServletRequest;

public final class SessionUtil {

    private SessionUtil() {
    }

    public static String getTableName(HttpServletRequest request) {
        Object attr = request.getSession().getAttribute("tableName");
        return attr != null ? attr.toString() : "";
    }

    public static String getUsername(HttpServletRequest request) {
        Object attr = request.getSession().getAttribute("username");
        return attr != null ? attr.toString() : "";
    }
}
