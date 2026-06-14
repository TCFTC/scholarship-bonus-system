package com.yb.dto.transcript;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class TranscriptSummaryExcelRow {

    @ExcelProperty("统计项")
    private String label;

    @ExcelProperty("数值")
    private String value;

    public TranscriptSummaryExcelRow(String label, String value) {
        this.label = label;
        this.value = value;
    }
}
