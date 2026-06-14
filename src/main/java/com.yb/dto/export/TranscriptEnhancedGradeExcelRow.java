package com.yb.dto.export;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class TranscriptEnhancedGradeExcelRow {

    @ExcelProperty("序号")
    private Integer index;

    @ExcelProperty("科目")
    private String subject;

    @ExcelProperty("成绩")
    private Double score;

    @ExcelProperty("评审意见")
    private String reviewOpinion;

    @ExcelProperty("资助类型建议")
    private String aidTypeSuggestion;

    @ExcelProperty("学业预警标识")
    private String academicWarning;
}
