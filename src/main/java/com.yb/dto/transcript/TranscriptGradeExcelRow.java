package com.yb.dto.transcript;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class TranscriptGradeExcelRow {

    @ExcelProperty("序号")
    private Integer index;

    @ExcelProperty("科目")
    private String subject;

    @ExcelProperty("成绩")
    private Double score;

    @ExcelProperty("备注")
    private String remark;
}
