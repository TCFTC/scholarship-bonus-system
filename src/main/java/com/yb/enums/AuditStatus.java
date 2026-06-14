package com.yb.enums;

import com.fasterxml.jackson.annotation.JsonValue;

/**
 * 审核状态枚举
 * code: 1=未审批 2=初审 3=终审 4=结束
 */
public enum AuditStatus {

    未审批(1, "未审批"),
    初审(2, "初审"),
    终审(3, "终审"),
    结束(4, "结束");

    private final int code;
    private final String label;

    AuditStatus(int code, String label) {
        this.code = code;
        this.label = label;
    }

    @JsonValue
    public String getLabel() {
        return label;
    }

    public int getCode() {
        return code;
    }

    /** @deprecated 使用 getLabel() */
    @Deprecated
    public String getValue() {
        return label;
    }

    /**
     * 从字符串解析，兼容历史值 待审核/pending → 未审批，同时支持数字码 "1"/"2"/"3"/"4"
     */
    public static AuditStatus fromString(String s) {
        if (s == null || s.isEmpty()) return null;
        switch (s) {
            case "待审核": case "pending": case "1": return 未审批;
            case "未审批": return 未审批;
            case "2": case "初审": return 初审;
            case "3": case "终审": return 终审;
            case "4": case "结束": return 结束;
            default: return null;
        }
    }

    /** 根据code码获取枚举 */
    public static AuditStatus fromCode(int code) {
        switch (code) {
            case 1: return 未审批;
            case 2: return 初审;
            case 3: return 终审;
            case 4: return 结束;
            default: return null;
        }
    }

    /** 辅导员：未审批 → 初审 */
    public AuditStatus nextForCounselor() {
        return this == 未审批 ? 初审 : null;
    }

    /** 教务：初审 → 终审, 终审 → 结束 */
    public AuditStatus nextForAcademic() {
        if (this == 初审) return 终审;
        if (this == 终审) return 结束;
        return null;
    }

    /** 管理员：可推进任意一步 */
    public AuditStatus nextForAdmin() {
        if (this == 未审批) return 初审;
        if (this == 初审)   return 终审;
        if (this == 终审)   return 结束;
        return null;
    }
}
